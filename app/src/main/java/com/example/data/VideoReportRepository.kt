package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.data.model.PlayerReport
import com.example.data.model.PlayerReportStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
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

    /** Validates video duration (<= 15s) & file size (<= 5.5 MB) and extracts a tiny JPEG cover thumbnail on IO. */
    suspend fun inspectSelectedVideo(context: Context, uri: Uri): Result<PreparedVideoReport> =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                val cr = context.contentResolver
                val mimeType = cr.getType(uri)?.take(40).orEmpty().ifBlank { "video/mp4" }
                val fileSize = cr.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
                if (fileSize <= 0L) {
                    // Fallback: read bounded stream to determine size if provider doesn't report length
                    val counted = cr.openInputStream(uri)?.use { input ->
                        val buf = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val r = input.read(buf)
                            if (r < 0) break
                            total += r
                            if (total > MAX_VIDEO_BYTES + 1L) break
                        }
                        total
                    } ?: 0L
                    if (counted <= 0L) return@withContext Result.failure(IllegalArgumentException("ভিডিও ফাইলটি পড়া যায়নি।"))
                    if (counted > MAX_VIDEO_BYTES) {
                        return@withContext Result.failure(
                            IllegalArgumentException("ভিডিও সাইজ সর্বোচ্চ ৫.৫ MB হতে পারবে। অনুগ্রহ করে 480p/720p-তে ছোট ক্লিপ সিলেক্ট করুন।")
                        )
                    }
                } else if (fileSize > MAX_VIDEO_BYTES) {
                    val mb = String.format("%.1f", fileSize / (1024f * 1024f))
                    return@withContext Result.failure(
                        IllegalArgumentException("ভিডিওটি অনেক বড় (${mb} MB)। সর্বোচ্চ ৫.৫ MB এবং ১৫ সেকেন্ডের ভিডিও দিন।")
                    )
                }

                retriever.setDataSource(context, uri)
                val durationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                if (durationMs < 500L) {
                    return@withContext Result.failure(IllegalArgumentException("সঠিক ভিডিও ক্লিপ নির্বাচন করুন (কমপক্ষে ১ সেকেন্ড)।"))
                }
                if (durationMs > MAX_DURATION_MS) {
                    val sec = String.format("%.1f", durationMs / 1000f)
                    return@withContext Result.failure(
                        IllegalArgumentException("ভিডিওটি ${sec} সেকেন্ডের। সর্বোচ্চ ১৫ সেকেন্ডের ভিডিও রিপোর্ট করা যাবে।")
                    )
                }

                val rawFrame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                val thumbPair = rawFrame?.let { bmp ->
                    val scaled = scaleBitmapDown(bmp, 320)
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
                    val b64 = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    if (scaled !== bmp) bmp.recycle()
                    b64.take(115_000) to scaled
                }

                val finalSize = if (fileSize > 0L) fileSize else {
                    cr.openInputStream(uri)?.use { it.readBytes().size.toLong() } ?: 0L
                }
                Result.success(
                    PreparedVideoReport(
                        uri = uri,
                        durationMs = durationMs,
                        fileSizeBytes = finalSize,
                        mimeType = mimeType,
                        thumbnailBase64 = thumbPair?.first.orEmpty(),
                        thumbnailBitmap = thumbPair?.second,
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "inspectSelectedVideo failed", e)
                Result.failure(IllegalArgumentException("ভিডিও যাচাই করা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}"))
            } finally {
                runCatching { retriever.release() }
            }
        }

    /** Uploads report metadata + bounded base64 video chunks atomically in batches (off main thread). */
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

            val bytes = context.contentResolver.openInputStream(prepared.uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalArgumentException("ভিডিও ডাটা পড়া যায়নি।"))
            if (bytes.isEmpty() || bytes.size.toLong() > MAX_VIDEO_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("ভিডিও সাইজ ৫.৫ MB-এর মধ্যে হতে হবে।"))
            }

            // Split raw bytes cleanly into <= 480 KB raw slices -> ~640 KB Base64 (< 700 KB rule limit)
            val rawSlices = mutableListOf<String>()
            var offset = 0
            while (offset < bytes.size) {
                val end = (offset + RAW_CHUNK_BYTES).coerceAtMost(bytes.size)
                val b64 = Base64.encodeToString(bytes, offset, end - offset, Base64.NO_WRAP)
                rawSlices.add(b64)
                offset = end
            }
            if (rawSlices.size > MAX_CHUNKS) {
                return@withContext Result.failure(IllegalArgumentException("ভিডিওটি খুব বড়। ছোট রেজোলিউশনে রেকর্ড করে দিন।"))
            }

            val reportId = "vr_${System.currentTimeMillis()}_${(100..999).random()}"
            val reportRef = db.collection("playerReports").document(reportId)
            val expiresAt = System.currentTimeMillis() + REPORT_TTL_MS

            // Atomically write report metadata + chunk 0 first so Firestore rule existsAfter() passes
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
                    "fileSizeBytes" to bytes.size.toLong(),
                    "chunkCount" to rawSlices.size,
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
                mapOf("chunkIndex" to 0, "data" to rawSlices[0]),
            )
            initBatch.commit().await()
            onProgress(1f / rawSlices.size.toFloat())

            // Upload remaining chunks sequentially so memory stays flat & smooth
            for (idx in 1 until rawSlices.size) {
                reportRef.collection("chunks").document(idx.toString())
                    .set(mapOf("chunkIndex" to idx, "data" to rawSlices[idx]))
                    .await()
                onProgress((idx + 1).toFloat() / rawSlices.size.toFloat())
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
        const val MAX_DURATION_MS = 15_800L // 15s + tiny codec rounding buffer
        const val MAX_VIDEO_BYTES = 5_500_000L // ~5.5 MB max clip
        private const val RAW_CHUNK_BYTES = 460_000 // ~615 KB Base64 (< 700 KB rule cap)
        private const val MAX_CHUNKS = 12

        fun clearTempVideoCache(context: Context) {
            runCatching {
                File(context.cacheDir, "video_reports").listFiles()?.forEach { it.delete() }
            }
        }
    }
}
