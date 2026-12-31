const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_real_1";
const BOB_UID = "bob_real_2";
const ADMIN_UID = "admin_owner_1";
const ADMIN_EMAIL = "rifaddahned@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
}

function spoofAdminDb() {
  return testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
}

function freshProfile(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Player One",
    gamerTag: "PlayerOneFF",
    playerUid: "#48210",
    phone: "",
    freeFireUid: "",
    referralCode: "BA48210",
    balance: 0,
    winningBalance: 0,
    matchesPlayed: 0,
    matchesWon: 0,
    totalEarnings: 0,
    notifyShop: false,
    notificationsEnabled: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Players start at zero balance and cannot self-credit money or fake admin role", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoof = spoofAdminDb();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));

  // Player cannot inflate their own balance
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unverified spoofed admin email cannot approve or read other users
  await assertFails(spoof.collection("users").doc(ALICE_UID).get());
  await assertFails(
    spoof.collection("users").doc(ALICE_UID).update({
      balance: 500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // New profile cannot start with non-zero balance
  await assertFails(
    alice.collection("users").doc(BOB_UID).set({ ...freshProfile(BOB_UID), balance: 500, createdAt: ts, updatedAt: ts })
  );
});

test("Deposit & Withdrawal requests must start PENDING; only verified Admin can approve & confirm amount", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = adminDb();
  const ts = new Date(Date.now() - 2000);

  // TrxID-only PENDING request (amount == 0) allowed for manual admin confirmation
  const reqPayload = {
    userId: ALICE_UID,
    playerTag: "PlayerOneFF",
    txType: "DEPOSIT",
    amount: 0,
    provider: "bKash",
    reference: "TXN9988AB",
    accountNumber: "TRX-ONLY",
    note: "TrxID submitted · awaiting verification",
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  };

  const aliceDepBatch = alice.batch();
  aliceDepBatch.set(alice.collection("usedTrxIds").doc("TXN9988AB"), {
    userId: ALICE_UID,
    amount: 0,
    provider: "bKash",
    trxId: "TXN9988AB",
    createdAt: ts,
  });
  aliceDepBatch.set(alice.collection("walletRequests").doc("req_1"), reqPayload);
  await assertSucceeds(aliceDepBatch.commit());

  // Duplicate reuse of the same TrxID MUST FAIL
  await assertFails(
    bob.collection("usedTrxIds").doc("TXN9988AB").set({
      userId: BOB_UID,
      amount: 100,
      provider: "bKash",
      trxId: "TXN9988AB",
      createdAt: ts,
    })
  );

  // Player cannot create pre-approved deposit without Admin-logged incomingPayments
  await assertFails(
    alice.collection("walletRequests").doc("req_cheat").set({ ...reqPayload, reference: "CHEAT9988", amount: 300, status: "COMPLETED" })
  );
  // Player cannot approve own request
  await assertFails(
    alice.collection("walletRequests").doc("req_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Other player cannot read Alice's request
  await assertFails(bob.collection("walletRequests").doc("req_1").get());
  // Owner filtered query works; unfiltered fails
  await assertSucceeds(alice.collection("walletRequests").where("userId", "==", ALICE_UID).get());
  await assertFails(alice.collection("walletRequests").get());

  // Verified Admin can confirm exact amount and approve
  await assertSucceeds(admin.collection("walletRequests").get());
  await assertSucceeds(
    admin.collection("walletRequests").doc("req_1").update({
      status: "COMPLETED",
      amount: 350,
      note: "Verified & Approved ৳350 by Admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Strict Anti-Hack Policy: clients can NEVER auto-credit balance or tamper incomingPayments even with a logged TrxID", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(bob.collection("users").doc(BOB_UID).set(freshProfile(BOB_UID)));

  // Admin logs real received bKash payment ৳450 for TrxID BKD84H7P2Q
  const realTrx = "BKD84H7P2Q";
  await assertSucceeds(
    admin.collection("incomingPayments").doc(realTrx).set({
      trxId: realTrx,
      provider: "bKash",
      amount: 450,
      claimed: false,
      claimedBy: "",
      createdAt: ts,
    })
  );

  // Players CANNOT read/tamper incomingPayments or list usedTrxIds
  await assertFails(alice.collection("incomingPayments").doc(realTrx).get());
  await assertFails(alice.collection("usedTrxIds").get());

  // Player CANNOT auto-credit balance even with a matching TrxID (Admin approval is mandatory)
  const autoCreditBatch = alice.batch();
  autoCreditBatch.set(alice.collection("usedTrxIds").doc(realTrx), {
    userId: ALICE_UID,
    amount: 450,
    provider: "bKash",
    trxId: realTrx,
    createdAt: ts,
  });
  autoCreditBatch.set(alice.collection("walletRequests").doc("verified_dep_1"), {
    userId: ALICE_UID,
    playerTag: "PlayerOneFF",
    txType: "DEPOSIT",
    amount: 450,
    provider: "bKash",
    reference: realTrx,
    accountNumber: "TRX-VERIFY",
    note: "Attempt auto credit",
    status: "COMPLETED",
    createdAt: ts,
    updatedAt: ts,
  });
  autoCreditBatch.update(alice.collection("users").doc(ALICE_UID), {
    balance: 450,
    lastTrxRef: realTrx,
    updatedAt: ts,
  });
  await assertFails(autoCreditBatch.commit());

  // Player CAN only submit a PENDING deposit request batched with a usedTrxIds lock; money stays 0 until Admin approves
  const validPendingBatch = alice.batch();
  validPendingBatch.set(alice.collection("usedTrxIds").doc(realTrx), {
    userId: ALICE_UID,
    amount: 450,
    provider: "bKash",
    trxId: realTrx,
    createdAt: ts,
  });
  validPendingBatch.set(alice.collection("walletRequests").doc("pending_dep_1"), {
    userId: ALICE_UID,
    playerTag: "PlayerOneFF",
    txType: "DEPOSIT",
    amount: 450,
    provider: "bKash",
    reference: realTrx,
    accountNumber: "INV-123",
    note: "Send Money submitted · awaiting Admin payment verification",
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(validPendingBatch.commit());
  // Locked TrxID cannot be updated, deleted, or reused by Bob
  await assertFails(alice.collection("usedTrxIds").doc(realTrx).update({ amount: 9999 }));
  await assertFails(alice.collection("usedTrxIds").doc(realTrx).delete());
  await assertFails(
    bob.collection("walletRequests").doc("dup_dep_1").set({
      userId: BOB_UID,
      playerTag: "BobFF",
      txType: "DEPOSIT",
      amount: 450,
      provider: "bKash",
      reference: realTrx,
      accountNumber: "INV-999",
      note: "Duplicate attempt",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin can send distinct DEPOSIT_ADDED, WINNING_REWARD, and WITHDRAW_COMPLETED targeted notifications
  await assertSucceeds(
    admin.collection("notifications").doc("notif_dep_1").set({
      title: "ডিপোজিট সফল হয়েছে · +৳450",
      message: "আপনার ৳450 ডিপোজিট ব্যালেন্সে যোগ হয়েছে।",
      type: "DEPOSIT_ADDED",
      visibility: "TARGETED",
      targetUserIds: [ALICE_UID],
      createdAt: ts,
    })
  );
  await assertSucceeds(
    admin.collection("notifications").doc("notif_win_1").set({
      title: "ম্যাচ উইনিং যোগ হয়েছে · +৳280",
      message: "ম্যাচ #77701 থেকে ৳280 উইনিং ব্যালেন্সে যোগ হয়েছে।",
      type: "WINNING_REWARD",
      matchCode: "77701",
      visibility: "TARGETED",
      targetUserIds: [ALICE_UID],
      createdAt: ts,
    })
  );
  await assertSucceeds(
    admin.collection("notifications").doc("notif_wd_1").set({
      title: "উইথড্র সম্পন্ন হয়েছে · ৳500",
      message: "আপনার ৳500 উইথড্র টাকা পাঠানো হয়েছে।",
      type: "WITHDRAW_COMPLETED",
      visibility: "TARGETED",
      targetUserIds: [ALICE_UID],
      createdAt: ts,
    })
  );
  await assertSucceeds(
    admin.collection("notifications").doc("notif_ref_1").set({
      title: "ম্যাচ রিফান্ড যোগ হয়েছে · +৳50",
      message: "ম্যাচ #77701 বাতিল হওয়ায় ৳50 আপনার ওয়ালেটে রিফান্ড করা হয়েছে।",
      type: "REFUND",
      matchCode: "77701",
      visibility: "TARGETED",
      targetUserIds: [ALICE_UID],
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("notifications").doc("notif_win_1").get());
  await assertFails(bob.collection("notifications").doc("notif_ref_1").get());
});

test("Zero-sum Winning Balance -> Deposit Balance transfer succeeds while balance inflation fails", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      balance: 50,
      winningBalance: 300,
      updatedAt: ts,
    })
  );

  // Valid 1:1 transfer of ৳150 (50+300 == 200+150)
  const transferBatch = alice.batch();
  transferBatch.update(alice.collection("users").doc(ALICE_UID), {
    balance: 200,
    winningBalance: 150,
    updatedAt: ts,
  });
  transferBatch.set(alice.collection("walletRequests").doc("xfer_1"), {
    userId: ALICE_UID,
    playerTag: "PlayerOneFF",
    txType: "TRANSFER",
    amount: 150,
    provider: "Wallet",
    reference: "WIN-TO-DEP",
    accountNumber: "",
    note: "Transferred ৳150 from Winning to Deposit Balance",
    status: "COMPLETED",
    createdAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(transferBatch.commit());

  // Non-zero-sum inflation attempt MUST FAIL
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 500,
      winningBalance: 100,
      updatedAt: ts,
    })
  );
});

test("Multi-slot Duo (2 slots) & Squad (4 slots) join atomically deducts combined balance+winning and updates team roster", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      balance: 30,
      winningBalance: 70,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    admin.collection("tournaments").doc("m_duo_1").set({
      matchCode: "44551",
      modeId: "cs_headshot",
      title: "C'S HEADSHOT || ম্যাচ ফুল না হলে 1v1 হবে",
      scheduleLabel: "Dec 27, 2026, 6:00 PM BD",
      mapName: "Bermuda",
      matchType: "Duo",
      platform: "Android",
      totalPrize: 160,
      perKill: 0,
      entryFee: 50,
      joinedCount: 0,
      maxSlots: 4,
      roomId: "",
      roomPassword: "",
      status: "OPEN",
      visibility: "PUBLIC",
      startAtMillis: Date.now() + 1800000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Join Duo (2 slots * ৳50 = ৳100: ৳30 from balance + ৳70 from winningBalance)
  const duoBatch = alice.batch();
  duoBatch.set(alice.collection("users").doc(ALICE_UID).collection("registrations").doc("reg_m_duo_1"), {
    userId: ALICE_UID,
    matchId: "44551",
    modeId: "cs_headshot",
    matchTitle: "C'S HEADSHOT || ম্যাচ ফুল না হলে 1v1 হবে",
    mapName: "Bermuda",
    matchType: "Duo",
    entryFee: 100,
    totalPrize: 160,
    perKill: 0,
    inGameName: "LeaderFF + PartnerFF",
    inGameUid: "",
    slotNumber: 1,
    slotCount: 2,
    scheduleLabel: "Dec 27, 2026, 6:00 PM BD",
    roomId: "",
    roomPassword: "",
    status: "UPCOMING",
    startAtMillis: Date.now() + 1800000,
    createdAt: ts,
    updatedAt: ts,
  });
  duoBatch.set(alice.collection("tournaments").doc("m_duo_1").collection("participants").doc(ALICE_UID), {
    userId: ALICE_UID,
    gamerTag: "LeaderFF + PartnerFF",
    slotNumber: 1,
    slotCount: 2,
    teamNames: ["LeaderFF", "PartnerFF"],
    visibility: "PUBLIC",
    createdAt: ts,
  });
  duoBatch.update(alice.collection("tournaments").doc("m_duo_1"), {
    joinedCount: 2,
    updatedAt: ts,
  });
  duoBatch.update(alice.collection("users").doc(ALICE_UID), {
    balance: 0,
    winningBalance: 0,
    matchesPlayed: 1,
    updatedAt: ts,
  });
  await assertSucceeds(duoBatch.commit());
});

test("Admin notifications can be created by Admin and listed publicly by signed-in players", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(
    alice.collection("notifications").doc("notif_fake").set({
      title: "Fake Room",
      message: "Scam",
      type: "ANNOUNCEMENT",
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    admin.collection("notifications").doc("notif_1").set({
      title: "Room Published #53281",
      message: "Room ID & Password are now live!",
      type: "ROOM_ALERT",
      matchCode: "53281",
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );

  await assertSucceeds(alice.collection("notifications").where("visibility", "==", "PUBLIC").get());
  await assertFails(alice.collection("notifications").get());
});

test("Targeted Room ID notifications are visible ONLY to joined players; non-joined players cannot list participants or targeted alerts", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(bob.collection("users").doc(BOB_UID).set(freshProfile(BOB_UID)));

  await assertSucceeds(
    admin.collection("tournaments").doc("m_targeted_1").set({
      matchCode: "77889",
      modeId: "br_solo",
      title: "BR SOLO MATCH",
      scheduleLabel: "Tonight 9 PM",
      mapName: "Bermuda",
      matchType: "Solo",
      platform: "Android",
      totalPrize: 520,
      perKill: 10,
      entryFee: 12,
      joinedCount: 1,
      maxSlots: 48,
      roomId: "99887766",
      roomPassword: "123",
      status: "OPEN",
      visibility: "PUBLIC",
      startAtMillis: Date.now() + 300000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin.collection("tournaments").doc("m_targeted_1").collection("participants").doc(ALICE_UID).set({
      userId: ALICE_UID,
      gamerTag: "AliceFF",
      slotNumber: 1,
      slotCount: 1,
      teamNames: ["AliceFF"],
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );

  // Alice (joined) can list participants; Bob (not joined) CANNOT list participants
  await assertSucceeds(alice.collection("tournaments").doc("m_targeted_1").collection("participants").get());
  await assertFails(bob.collection("tournaments").doc("m_targeted_1").collection("participants").get());

  // Targeted Room ID alert for ALICE_UID only
  await assertSucceeds(
    admin.collection("notifications").doc("room_alert_1").set({
      title: "Room ID Live #77889",
      message: "Room ID: 99887766 · Pass: 123",
      type: "ROOM_ALERT",
      matchCode: "77889",
      visibility: "TARGETED",
      targetUserIds: [ALICE_UID],
      createdAt: ts,
    })
  );

  // Alice can query her targeted notifications; Bob cannot query Alice's targeted notifications
  await assertSucceeds(
    alice.collection("notifications")
      .where("visibility", "==", "TARGETED")
      .where("targetUserIds", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(bob.collection("notifications").doc("room_alert_1").get());
  await assertFails(
    bob.collection("notifications")
      .where("visibility", "==", "TARGETED")
      .where("targetUserIds", "array-contains", ALICE_UID)
      .get()
  );
});

test("Banned users are blocked from wallet requests and withdrawals enforce min 100 and max config limit", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      winningBalance: 2500,
      updatedAt: ts,
    })
  );

  // Below min 100 fails
  await assertFails(
    alice.collection("walletRequests").doc("wd_low").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      txType: "WITHDRAWAL",
      amount: 50,
      provider: "bKash",
      reference: "WD-001",
      accountNumber: "01711111111",
      note: "Withdraw",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Above default 2000 fails
  await assertFails(
    alice.collection("walletRequests").doc("wd_high").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      txType: "WITHDRAWAL",
      amount: 2500,
      provider: "bKash",
      reference: "WD-002",
      accountNumber: "01711111111",
      note: "Withdraw",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Within 100..2000 succeeds
  await assertSucceeds(
    alice.collection("walletRequests").doc("wd_ok").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      txType: "WITHDRAWAL",
      amount: 500,
      provider: "bKash",
      reference: "WD-003",
      accountNumber: "01711111111",
      note: "Withdraw",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin bans Alice -> subsequent request is blocked
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      banned: true,
      banReason: "Teaming",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("walletRequests").doc("wd_banned").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      txType: "WITHDRAWAL",
      amount: 200,
      provider: "bKash",
      reference: "WD-004",
      accountNumber: "01711111111",
      note: "Withdraw",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Deposit money CANNOT transfer to Winning balance, deposits under 50 auto-claim fail, and Admin can delete tournaments & save video URLs", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(
    admin.collection("users").doc(ALICE_UID).update({
      balance: 200,
      winningBalance: 0,
      updatedAt: ts,
    })
  );

  // Deposit -> Winning transfer MUST FAIL (balance decreases, winningBalance increases)
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      balance: 100,
      winningBalance: 100,
      updatedAt: ts,
    })
  );

  // Deposit incomingPayment under ৳50 MUST FAIL
  await assertFails(
    admin.collection("incomingPayments").doc("LOW40TRX").set({
      trxId: "LOW40TRX",
      provider: "bKash",
      amount: 40,
      claimed: false,
      claimedBy: "",
      createdAt: ts,
    })
  );

  // Admin can save depositGuideVideoUrl & matchGuideVideoUrl in config/payments
  await assertSucceeds(
    admin.collection("config").doc("payments").set({
      bkashNumber: "01700000000",
      bkashEnabled: true,
      bkashType: "Personal",
      nagadNumber: "01800000000",
      nagadEnabled: true,
      nagadType: "Personal",
      rocketNumber: "01900000000",
      rocketEnabled: true,
      rocketType: "Personal",
      announcement: "Live",
      autoDepositEnabled: true,
      autoDepositMaxLimit: 5000,
      withdrawMaxLimit: 2000,
      telegramSupportUrl: "https://t.me/battlearena",
      depositGuideVideoUrl: "https://youtube.com/watch?v=deposit",
      matchGuideVideoUrl: "https://youtube.com/watch?v=match",
      updatedAt: ts,
    })
  );

  // Admin can create and delete a tournament + participant
  await assertSucceeds(
    admin.collection("tournaments").doc("m_del_1").set({
      matchCode: "90001",
      modeId: "efootball_1v1",
      title: "eFootball 1v1 Friendly",
      scheduleLabel: "Tonight 10 PM BD",
      mapName: "eFootball Arena",
      matchType: "1v1",
      platform: "Android",
      totalPrize: 180,
      perKill: 0,
      entryFee: 100,
      joinedCount: 0,
      maxSlots: 2,
      roomId: "",
      roomPassword: "",
      status: "OPEN",
      visibility: "PUBLIC",
      startAtMillis: Date.now() + 3600000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(alice.collection("tournaments").doc("m_del_1").delete());
  await assertSucceeds(admin.collection("tournaments").doc("m_del_1").delete());
});

test("Admin can save permanent modePresets, publish Top-3/Top-5 rankPrizes tournaments, and record per-player participant payouts", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  // Player cannot write modePresets
  await assertFails(
    alice.collection("modePresets").doc("br_solo").set({
      modeId: "br_solo",
      entryFee: 25,
      perKill: 10,
      maxSlots: 48,
      mapName: "Bermuda",
      matchType: "Solo",
      rankCount: 3,
      rankPrizes: [250, 150, 100],
      updatedAt: ts,
    })
  );

  // Admin can write & read modePresets
  await assertSucceeds(
    admin.collection("modePresets").doc("br_solo").set({
      modeId: "br_solo",
      entryFee: 25,
      perKill: 10,
      maxSlots: 48,
      mapName: "Bermuda",
      matchType: "Solo",
      rankCount: 3,
      rankPrizes: [250, 150, 100],
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("modePresets").get());

  // Admin publishes BR match with Top-3 rankCount & rankPrizes
  await assertSucceeds(
    admin.collection("tournaments").doc("m_br_top3").set({
      matchCode: "77701",
      modeId: "br_solo",
      title: "Bermuda Top 3 Clash",
      scheduleLabel: "Tonight 9 PM BD",
      mapName: "Bermuda",
      matchType: "Solo",
      platform: "Android",
      totalPrize: 500,
      perKill: 10,
      entryFee: 25,
      joinedCount: 0,
      maxSlots: 48,
      roomId: "",
      roomPassword: "",
      status: "OPEN",
      visibility: "PUBLIC",
      startAtMillis: Date.now() + 3600000,
      rankCount: 3,
      rankPrizes: [250, 150, 100],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Participant joins, then ONLY Admin can mark settled/paidAmount on participant doc
  await assertSucceeds(
    alice.collection("tournaments").doc("m_br_top3").collection("participants").doc(ALICE_UID).set({
      userId: ALICE_UID,
      gamerTag: "AlicePro",
      slotNumber: 1,
      slotCount: 1,
      teamNames: ["AlicePro"],
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );
  await assertFails(
    alice.collection("tournaments").doc("m_br_top3").collection("participants").doc(ALICE_UID).update({
      settled: true,
      paidAmount: 280,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    admin.collection("tournaments").doc("m_br_top3").collection("participants").doc(ALICE_UID).update({
      settled: true,
      paidAmount: 280,
      paidKills: 3,
      paidRank: 1,
      memberResults: [
        { name: "AlicePro", kills: 2, rank: 1, reward: 220 },
        { name: "AliceDuoMate", kills: 1, rank: 1, reward: 60 },
      ],
      updatedAt: ts,
    })
  );

  // Non-joined user Bob CANNOT list participants while OPEN, but CAN view full scoreboard once COMPLETED
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("tournaments").doc("m_br_top3").collection("participants").get());
  await assertSucceeds(
    admin.collection("tournaments").doc("m_br_top3").update({
      status: "COMPLETED",
      winnerTag: "AlicePro",
      winnerPrize: 280,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(bob.collection("tournaments").doc("m_br_top3").collection("participants").get());
});

test("Primary Owner can appoint Moderators with operational Admin powers while blocking self-promotion and Owner tampering", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(admin.collection("users").doc(ADMIN_UID).set({
    ...freshProfile(ADMIN_UID),
    email: ADMIN_EMAIL,
    createdAt: ts,
    updatedAt: ts,
  }));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(bob.collection("users").doc(BOB_UID).set(freshProfile(BOB_UID)));

  // Players CANNOT self-promote or list moderators
  await assertFails(
    alice.collection("moderators").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      gamerTag: "AliceMod",
      active: true,
      addedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(alice.collection("moderators").get());

  // Non-moderator Alice can safely check her own non-existent /moderators/{uid} doc (returns exists=false without permission error)
  await assertSucceeds(alice.collection("moderators").doc(ALICE_UID).get());
  await assertFails(alice.collection("moderators").doc(BOB_UID).get());

  // Primary Owner appoints Alice as Moderator
  await assertSucceeds(
    admin.collection("moderators").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      gamerTag: "AliceMod",
      active: true,
      addedBy: ADMIN_EMAIL,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Moderator Alice CAN publish matches, update room/pass, and adjust Bob's balance
  await assertSucceeds(
    alice.collection("tournaments").doc("m_mod_1").set({
      matchCode: "66112",
      modeId: "br_solo",
      title: "Mod Hosted Match",
      scheduleLabel: "Tonight 8 PM BD",
      mapName: "Bermuda",
      matchType: "Solo",
      platform: "Android",
      totalPrize: 400,
      perKill: 10,
      entryFee: 20,
      joinedCount: 0,
      maxSlots: 48,
      roomId: "112233",
      roomPassword: "99",
      status: "OPEN",
      visibility: "PUBLIC",
      startAtMillis: Date.now() + 3600000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(BOB_UID).update({
      balance: 250,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Moderator Alice CANNOT appoint another moderator, list moderators, or ban/edit Primary Owner
  await assertFails(
    alice.collection("moderators").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@example.com",
      gamerTag: "BobMod",
      active: true,
      addedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(alice.collection("moderators").get());
  await assertFails(
    alice.collection("users").doc(ADMIN_UID).update({
      banned: true,
      banReason: "Hijack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Primary Owner can remove Moderator -> operational powers revoked immediately
  await assertSucceeds(admin.collection("moderators").doc(ALICE_UID).delete());
  await assertFails(
    alice.collection("users").doc(BOB_UID).update({
      balance: 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

