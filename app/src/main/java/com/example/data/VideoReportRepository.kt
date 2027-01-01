package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.data.model.PlayerReport
import com.example.data.model.PlayerReportStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class PreparedVideoReport(
    val uri: Uri,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val mimeType: String,
    val thumbnailBase64: String,
    val thumbnailBitmap: Bitmap?,
    val wasAutoTrimmed: Boolean = false,
    val originalDurationMs: Long = durationMs,
)

class VideoReportRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("অনুগ্রহ করে আগে গুগল দিয়ে সাইন ইন করুন।")

    /** Lightweight stream of current player's own reports (metadata only; zero chunk downloads). */
    fun observeMyReports(userId: String): Flow<List<PlayerReport>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = db.collection("playerReports")
            .whereEqualTo("reporterUid", userId)
            .limit(30)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val now = System.currentTimeMillis()
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(PlayerReport::class.java) }
                    .filter { it.expiresAtMillis <= 0L || it.expiresAtMillis >= now }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /** Lightweight stream of all active reports for Admin (metadata only; videos load on demand). */
    fun observeAllReportsForAdmin(): Flow<List<PlayerReport>> = callbackFlow {
        val listener = db.collection("playerReports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(err)
                    return@addSnapshotListener
                }
                val now = System.currentTimeMillis()
                val items = snap?.documents.orEmpty()
                    .mapNotNull { it.toObject(PlayerReport::class.java) }
                    .filter { it.expiresAtMillis <= 0L || it.expiresAtMillis >= now }
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Validates selected video: if duration > 15s, automatically trims to the first 15 seconds
     * via MediaExtractor + MediaMuxer before checking the 20 MB upload ceiling.
     */
    suspend fun inspectSelectedVideo(context: Context, uri: Uri): Result<PreparedVideoReport> =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            var trimmedRetriever: MediaMetadataRetriever? = null
            try {
                val cr = context.contentResolver
                val mimeType = cr.getType(uri)?.take(40).orEmpty().ifBlank { "video/mp4" }

                retriever.setDataSource(context, uri)
                val rawDurationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                if (rawDurationMs < 500L) {
                    return@withContext Result.failure(IllegalArgumentException("সঠিক ভিডিও ক্লিপ নির্বাচন করুন (কমপক্ষে ১ সেকেন্ড)।"))
                }

                val rawLengthHint = cr.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
                if (rawLengthHint > MAX_SOURCE_INPUT_BYTES) {
                    return@withContext Result.failure(
                        IllegalArgumentException("সোর্স ভিডিও ফাইলটি অত্যন্ত বড়। অনুগ্রহ করে ৫০০ MB-এর নিচের ভিডিও নির্বাচন করুন।"),
                    )
                }

                val needsTrim = rawDurationMs > TRIM_THRESHOLD_MS
                val targetUri: Uri
                val finalDurationMs: Long
                val finalSize: Long
                val finalMimeType: String
                val rotationHint = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull()

                if (needsTrim) {
                    val trimmedFile = trimVideoToFirst15Seconds(
                        context = context,
                        sourceUri = uri,
                        rotationHint = rotationHint,
                    )
                    finalSize = trimmedFile.length()
                    if (finalSize <= 0L) {
                        runCatching { trimmedFile.delete() }
                        return@withContext Result.failure(
                            IllegalArgumentException("ভিডিওটি ১৫ সেকেন্ডে অটো-কাট করা যায়নি। অনুগ্রহ করে MP4 ক্লিপ নির্বাচন করুন।"),
                        )
                    }
                    if (finalSize > MAX_VIDEO_BYTES) {
                        val mb = String.format("%.1f", finalSize / (1024f * 1024f))
                        runCatching { trimmedFile.delete() }
                        return@withContext Result.failure(
                            IllegalArgumentException("১৫ সেকেন্ডে কাটার পরেও ভিডিওটি ${mb} MB। সর্বোচ্চ ২০ MB পর্যন্ত পাঠানো যাবে (720p/1080p ক্লিপ দিন)।"),
                        )
                    }
                    val postTrimRetriever = MediaMetadataRetriever().also { trimmedRetriever = it }
                    postTrimRetriever.setDataSource(trimmedFile.absolutePath)
                    val measuredTrimMs = postTrimRetriever
                        .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull()
                        ?.coerceIn(500L, MAX_DURATION_MS)
                        ?: TRIM_THRESHOLD_MS
                    targetUri = Uri.fromFile(trimmedFile)
                    finalDurationMs = measuredTrimMs
                    finalMimeType = "video/mp4"
                } else {
                    val measuredSize = measureStreamSize(cr, uri, MAX_VIDEO_BYTES + 1L)
                    if (measuredSize <= 0L) {
                        return@withContext Result.failure(IllegalArgumentException("ভিডিও ফাইলটি পড়া যায়নি।"))
                    }
                    if (measuredSize > MAX_VIDEO_BYTES) {
                        val mb = String.format("%.1f", measuredSize / (1024f * 1024f))
                        return@withContext Result.failure(
                            IllegalArgumentException("ভিডিওটি অনেক বড় (${mb} MB)। সর্বোচ্চ ২০ MB এবং ১৫ সেকেন্ডের ভিডিও দিন।"),
                        )
                    }
                    targetUri = uri
                    finalDurationMs = rawDurationMs
                    finalSize = measuredSize
                    finalMimeType = mimeType
                }

                val thumbSource = trimmedRetriever ?: retriever
                val rawFrame = thumbSource.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                val thumbPair = rawFrame?.let { bmp ->
                    val scaled = scaleBitmapDown(bmp, 320)
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
                    val b64 = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    if (scaled !== bmp) bmp.recycle()
                    b64.take(115_000) to scaled
                }

                Result.success(
                    PreparedVideoReport(
                        uri = targetUri,
                        durationMs = finalDurationMs,
                        fileSizeBytes = finalSize,
                        mimeType = finalMimeType,
                        thumbnailBase64 = thumbPair?.first.orEmpty(),
                        thumbnailBitmap = thumbPair?.second,
                        wasAutoTrimmed = needsTrim,
                        originalDurationMs = rawDurationMs,
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "inspectSelectedVideo failed", e)
                Result.failure(IllegalArgumentException("ভিডিও যাচাই করা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}"))
            } finally {
                runCatching { trimmedRetriever?.release() }
                runCatching { retriever.release() }
            }
        }

    /** Uploads report metadata + streamed base64 chunks up to 20 MB without holding full file in RAM. */
    suspend fun submitVideoReport(
        context: Context,
        prepared: PreparedVideoReport,
        reporterTag: String,
        reportedTag: String,
        matchOrDealCode: String,
        reasonCategory: String,
        description: String,
        onProgress: (Float) -> Unit = {},
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val cleanReported = reportedTag.trim().take(40)
            require(cleanReported.isNotEmpty()) { "অভিযুক্ত প্লেয়ারের নাম লিখুন।" }
            require(prepared.durationMs in 500L..MAX_DURATION_MS) { "ভিডিওটি সর্বোচ্চ ১৫ সেকেন্ড হতে পারবে।" }

            val cr = context.contentResolver
            val exactBytes = measureStreamSize(cr, prepared.uri, MAX_VIDEO_BYTES + 1L)
            if (exactBytes <= 0L) {
                return@withContext Result.failure(IllegalArgumentException("ভিডিও ডাটা পড়া যায়নি।"))
            }
            if (exactBytes > MAX_VIDEO_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("ভিডিও সাইজ ২০ MB-এর মধ্যে হতে হবে।"))
            }

            val chunkCount = ((exactBytes + RAW_CHUNK_BYTES - 1L) / RAW_CHUNK_BYTES).toInt()
            if (chunkCount !in 1..MAX_CHUNKS) {
                return@withContext Result.failure(IllegalArgumentException("ভিডিওটি খুব বড়। অনুগ্রহ করে ২০ MB-এর নিচের ক্লিপ দিন।"))
            }

            val reportId = "vr_${System.currentTimeMillis()}_${(100..999).random()}"
            val reportRef = db.collection("playerReports").document(reportId)
            val expiresAt = System.currentTimeMillis() + REPORT_TTL_MS

            val rawInput = cr.openInputStream(prepared.uri)
                ?: return@withContext Result.failure(IllegalArgumentException("ভিডিও ডাটা পড়া যায়নি।"))

            BufferedInputStream(rawInput, 64 * 1024).use { buffered ->
                val chunkBuf = ByteArray(RAW_CHUNK_BYTES)
                var uploadedChunks = 0
                while (uploadedChunks < chunkCount) {
                    val readCount = readUpTo(buffered, chunkBuf)
                    if (readCount <= 0) break
                    val b64 = Base64.encodeToString(chunkBuf, 0, readCount, Base64.NO_WRAP)
                    if (uploadedChunks == 0) {
                        val initBatch = db.batch()
                        initBatch.set(
                            reportRef,
                            mapOf(
                                "reporterUid" to uid,
                                "reporterTag" to reporterTag.trim().ifBlank { "PLAYER" }.take(40),
                                "reportedTag" to cleanReported,
                                "matchOrDealCode" to matchOrDealCode.trim().take(32),
                                "reasonCategory" to reasonCategory.trim().ifBlank { "অন্যান্য" }.take(40),
                                "description" to description.trim().take(400),
                                "durationMs" to prepared.durationMs,
                                "fileSizeBytes" to exactBytes,
                                "chunkCount" to chunkCount,
                                "mimeType" to prepared.mimeType.take(40),
                                "thumbnailBase64" to prepared.thumbnailBase64.take(115_000),
                                "status" to PlayerReportStatus.OPEN.name,
                                "adminNote" to "",
                                "expiresAtMillis" to expiresAt,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        initBatch.set(
                            reportRef.collection("chunks").document("0"),
                            mapOf("chunkIndex" to 0, "data" to b64),
                        )
                        initBatch.commit().await()
                    } else {
                        reportRef.collection("chunks").document(uploadedChunks.toString())
                            .set(mapOf("chunkIndex" to uploadedChunks, "data" to b64))
                            .await()
                    }
                    uploadedChunks++
                    onProgress(uploadedChunks.toFloat() / chunkCount.toFloat())
                }
            }

            if (prepared.wasAutoTrimmed && prepared.uri.scheme == "file") {
                prepared.uri.path?.let { path -> runCatching { File(path).delete() } }
            }

            Result.success(reportId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "submitVideoReport failed", e)
            Result.failure(e)
        }
    }

    /** Lazy-loads video chunks ONLY when Admin taps Play, writing a temporary MP4 in cacheDir. */
    suspend fun downloadVideoToTempFile(context: Context, report: PlayerReport): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val reportDir = File(context.cacheDir, "video_reports").apply { mkdirs() }
                val targetFile = File(reportDir, "${report.id}.mp4")
                if (targetFile.exists() && targetFile.length() > 0L) {
                    return@withContext Result.success(targetFile)
                }

                val snap = db.collection("playerReports")
                    .document(report.id)
                    .collection("chunks")
                    .orderBy("chunkIndex", Query.Direction.ASCENDING)
                    .get()
                    .await()
                if (snap.isEmpty) {
                    return@withContext Result.failure(IllegalStateException("ভিডিও ডাটা পাওয়া যায়নি (সময় শেষ হয়ে মুছে গেছে)।"))
                }

                FileOutputStream(targetFile).use { fos ->
                    for (doc in snap.documents) {
                        val b64 = doc.getString("data").orEmpty()
                        if (b64.isNotEmpty()) {
                            fos.write(Base64.decode(b64, Base64.NO_WRAP))
                        }
                    }
                    fos.flush()
                }
                Result.success(targetFile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "downloadVideoToTempFile failed", e)
                Result.failure(e)
            }
        }

    suspend fun updateReportStatus(
        reportId: String,
        newStatus: PlayerReportStatus,
        adminNote: String,
    ): Result<Unit> = try {
        requireUserId()
        db.collection("playerReports").document(reportId)
            .update(
                mapOf(
                    "status" to newStatus.name,
                    "adminNote" to adminNote.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "updateReportStatus failed", e)
        Result.failure(e)
    }

    suspend fun deleteReportWithChunks(reportId: String): Result<Unit> = try {
        requireUserId()
        val reportRef = db.collection("playerReports").document(reportId)
        val chunks = reportRef.collection("chunks").get().await()
        val batch = db.batch()
        for (doc in chunks.documents) {
            batch.delete(doc.reference)
        }
        batch.delete(reportRef)
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "deleteReportWithChunks failed", e)
        Result.failure(e)
    }

    /** Auto-deletes reports (and all video chunks) older than 24 hours. */
    suspend fun purgeExpiredReports(): Result<Int> = try {
        requireUserId()
        val now = System.currentTimeMillis()
        val snap = db.collection("playerReports")
            .whereLessThan("expiresAtMillis", now)
            .limit(20)
            .get()
            .await()
        var deletedCount = 0
        for (doc in snap.documents) {
            val chunks = doc.reference.collection("chunks").get().await()
            val batch = db.batch()
            for (chunk in chunks.documents) {
                batch.delete(chunk.reference)
            }
            batch.delete(doc.reference)
            batch.commit().await()
            deletedCount++
        }
        Result.success(deletedCount)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "purgeExpiredReports failed", e)
        Result.failure(e)
    }

    private fun trimVideoToFirst15Seconds(
        context: Context,
        sourceUri: Uri,
        rotationHint: Int?,
    ): File {
        val trimDir = File(context.cacheDir, "video_reports_trimmed").apply { mkdirs() }
        trimDir.listFiles()?.forEach { it.delete() }
        val outFile = File(trimDir, "trim_${System.currentTimeMillis()}.mp4")

        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        try {
            extractor.setDataSource(context, sourceUri, null)
            val createdMuxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = createdMuxer
            if (rotationHint != null && (rotationHint == 0 || rotationHint == 90 || rotationHint == 180 || rotationHint == 270)) {
                createdMuxer.setOrientationHint(rotationHint)
            }

            val trackIndexMap = mutableMapOf<Int, Int>()
            var hasVideoTrack = false
            var maxBufferSize = 1024 * 1024

            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    val addedTrack = runCatching { createdMuxer.addTrack(format) }.getOrNull()
                    if (addedTrack != null) {
                        extractor.selectTrack(i)
                        trackIndexMap[i] = addedTrack
                        if (mime.startsWith("video/")) hasVideoTrack = true
                        if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                            val req = format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                            if (req > maxBufferSize) maxBufferSize = req
                        }
                    }
                }
            }

            if (trackIndexMap.isEmpty() || !hasVideoTrack) {
                throw IllegalArgumentException("ভিডিও ট্র্যাক সাপোর্টেড নয়।")
            }

            createdMuxer.start()
            muxerStarted = true
            extractor.seekTo(0L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            val dstBuf = ByteBuffer.allocate(maxBufferSize.coerceAtMost(4 * 1024 * 1024))
            val bufferInfo = MediaCodec.BufferInfo()
            var remainingTracks = trackIndexMap.size

            while (remainingTracks > 0) {
                val sampleSize = extractor.readSampleData(dstBuf, 0)
                if (sampleSize < 0) break

                val sourceTrack = extractor.sampleTrackIndex
                val muxTrack = trackIndexMap[sourceTrack]
                val sampleTimeUs = extractor.sampleTime

                if (muxTrack == null) {
                    extractor.advance()
                    continue
                }

                if (sampleTimeUs > TRIM_TARGET_US) {
                    extractor.unselectTrack(sourceTrack)
                    trackIndexMap.remove(sourceTrack)
                    remainingTracks--
                    extractor.advance()
                    continue
                }

                if (sampleTimeUs >= 0L) {
                    bufferInfo.offset = 0
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = sampleTimeUs
                    bufferInfo.flags = extractor.sampleFlags
                    createdMuxer.writeSampleData(muxTrack, dstBuf, bufferInfo)
                }
                extractor.advance()
            }

            return outFile
        } finally {
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun measureStreamSize(
        cr: android.content.ContentResolver,
        uri: Uri,
        hardLimitBytes: Long,
    ): Long {
        if (uri.scheme == "file") {
            uri.path?.let { path ->
                val len = File(path).length()
                if (len > 0L) return len
            }
        }
        return cr.openInputStream(uri)?.use { input ->
            val buf = ByteArray(32 * 1024)
            var total = 0L
            while (true) {
                val r = input.read(buf)
                if (r < 0) break
                total += r
                if (total > hardLimitBytes) break
            }
            total
        } ?: 0L
    }

    private fun readUpTo(input: BufferedInputStream, target: ByteArray): Int {
        var total = 0
        while (total < target.size) {
            val r = input.read(target, total, target.size - total)
            if (r < 0) break
            total += r
        }
        return total
    }

    private fun scaleBitmapDown(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            src,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    companion object {
        private const val TAG = "VideoReportRepo"
        const val REPORT_TTL_MS = 24L * 60L * 60L * 1000L
        const val TRIM_THRESHOLD_MS = 15_000L
        const val TRIM_TARGET_US = 15_000_000L
        const val MAX_DURATION_MS = 15_800L // 15s + tiny codec rounding buffer
        const val MAX_VIDEO_BYTES = 20_971_520L // 20 MB max clip
        private const val MAX_SOURCE_INPUT_BYTES = 500L * 1024L * 1024L // 500 MB pre-trim safety cap
        private const val RAW_CHUNK_BYTES = 480_000 // ~640 KB Base64 (< 700 KB rule cap)
        private const val MAX_CHUNKS = 45 // Up to 21.6 MB (> 20 MB)

        fun clearTempVideoCache(context: Context) {
            runCatching {
                File(context.cacheDir, "video_reports").listFiles()?.forEach { it.delete() }
                File(context.cacheDir, "video_reports_trimmed").listFiles()?.forEach { it.delete() }
            }
        }
    }
}
