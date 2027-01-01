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
  autoCreditBatch.set(alice.collection("usedTrxIds").doc(`${realTrx}_450`), {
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

  // Player CAN only submit a PENDING deposit request batched with a composite usedTrxIds (TrxID_Amount) lock
  const validPendingBatch = alice.batch();
  validPendingBatch.set(alice.collection("usedTrxIds").doc(`${realTrx}_450`), {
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
  // Locked composite key cannot be updated, deleted, or reused by Bob for SAME amount
  await assertFails(alice.collection("usedTrxIds").doc(`${realTrx}_450`).update({ amount: 9999 }));
  await assertFails(alice.collection("usedTrxIds").doc(`${realTrx}_450`).delete());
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
  // Same TrxID with DIFFERENT amount IS permitted by confirmed TrxID+Amount rule
  const diffAmtBatch = bob.batch();
  diffAmtBatch.set(bob.collection("usedTrxIds").doc(`${realTrx}_600`), {
    userId: BOB_UID,
    amount: 600,
    provider: "bKash",
    trxId: realTrx,
    createdAt: ts,
  });
  diffAmtBatch.set(bob.collection("walletRequests").doc("diff_amt_dep_1"), {
    userId: BOB_UID,
    playerTag: "BobFF",
    txType: "DEPOSIT",
    amount: 600,
    provider: "bKash",
    reference: realTrx,
    accountNumber: "INV-1000",
    note: "Different amount same TrxID",
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(diffAmtBatch.commit());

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

test("Private 1v1 Challenge Arena: username lookup, invite -> isolated room, locked player cancel/delete, admin settle & cleanup", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext("charlie_uid", { email: "charlie@example.com" }).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(bob.collection("users").doc(BOB_UID).set(freshProfile(BOB_UID)));
  await assertSucceeds(admin.collection("users").doc(ALICE_UID).update({ balance: 60, winningBalance: 40, updatedAt: ts }));
  await assertSucceeds(admin.collection("users").doc(BOB_UID).update({ balance: 100, winningBalance: 20, updatedAt: ts }));

  // Public username lookup table (Game ID Name only; prevents spoofing another user's doc)
  await assertSucceeds(
    alice.collection("playerUsernames").doc("u_alice_hash_1").set({
      tagDocId: "u_alice_hash_1",
      normalizedTag: "playeroneff",
      gamerTag: "PlayerOneFF",
      userId: ALICE_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("playerUsernames").doc("u_bob_hash_2").set({
      tagDocId: "u_bob_hash_2",
      normalizedTag: "bobff",
      gamerTag: "BobFF",
      userId: BOB_UID,
      updatedAt: ts,
    })
  );
  await assertFails(
    alice.collection("playerUsernames").doc("u_spoof_bob").set({
      tagDocId: "u_spoof_bob",
      normalizedTag: "bobff",
      gamerTag: "BobFF",
      userId: BOB_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("playerUsernames").where("normalizedTag", "==", "bobff").get());

  // Normal player can send TEXT chat; CANNOT post DEAL_CARD or spoof OWNER
  await assertSucceeds(
    alice.collection("matchDealMessages").doc("msg_txt_1").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      senderRole: "PLAYER",
      messageType: "TEXT",
      message: "Anyone up for 1v1 CS?",
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );
  await assertFails(
    alice.collection("matchDealMessages").doc("msg_card_blocked").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      senderRole: "PLAYER",
      messageType: "DEAL_CARD",
      message: "Spam deal card",
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );
  await assertFails(
    alice.collection("matchDealMessages").doc("msg_spoof_1").set({
      userId: ALICE_UID,
      playerTag: "FakeOwner",
      senderRole: "OWNER",
      messageType: "TEXT",
      message: "I am owner",
      visibility: "PUBLIC",
      createdAt: ts,
    })
  );

  // Players can NO LONGER create public OPEN match deals
  const dealId1 = "md_1735689000111_101";
  const baseDealPayload = {
    dealCode: "MD-101",
    creatorUid: ALICE_UID,
    creatorTag: "PlayerOneFF",
    opponentUid: BOB_UID,
    opponentTag: "BobFF",
    targetOpponentTag: "BobFF",
    gameCategory: "FREE_FIRE",
    modeLabel: "1v1 CS",
    mapName: "Bermuda",
    entryFee: 50,
    totalPot: 100,
    adminWinningPrize: 0,
    creatorPaidFromDeposit: 0,
    creatorPaidFromWinning: 0,
    opponentPaidFromDeposit: 0,
    opponentPaidFromWinning: 0,
    termsVersion: 1,
    creatorApprovedVersion: 0,
    opponentApprovedVersion: 0,
    lastEditedByUid: ALICE_UID,
    noRefundAccepted: false,
    rulesNote: "Headshot only",
    scheduleLabel: "Tonight 9 PM",
    roomId: "",
    roomPassword: "",
    winnerUid: "",
    winnerTag: "",
    status: "PENDING_INVITE",
    visibility: "PRIVATE",
    createdAt: ts,
    updatedAt: ts,
  };
  await assertFails(
    alice.collection("matchDeals").doc("md_old_open").set({
      ...baseDealPayload,
      opponentUid: "",
      opponentTag: "",
      status: "OPEN",
      visibility: "PUBLIC",
    })
  );

  // Alice sends Private 1v1 challenge by username (PENDING_INVITE) + targeted invite notification to Bob
  const challengeBatch = alice.batch();
  challengeBatch.set(alice.collection("matchDeals").doc(dealId1), baseDealPayload);
  challengeBatch.set(alice.collection("notifications").doc("notif_invite_bob"), {
    title: "নতুন ১v১ চ্যালেঞ্জ ইনভাইট · #MD-101",
    message: "PlayerOneFF আপনাকে 1v1 CS চ্যালেঞ্জ করেছে!",
    type: "CHALLENGE_INVITE",
    matchCode: dealId1,
    visibility: "TARGETED",
    targetUserIds: [BOB_UID],
    createdAt: ts,
  });
  await assertSucceeds(challengeBatch.commit());

  // Privacy isolation: Alice & Bob CAN read/query their deals; Charlie CANNOT read or list!
  await assertSucceeds(alice.collection("matchDeals").where("creatorUid", "==", ALICE_UID).get());
  await assertSucceeds(bob.collection("matchDeals").where("opponentUid", "==", BOB_UID).get());
  await assertFails(charlie.collection("matchDeals").doc(dealId1).get());
  await assertFails(charlie.collection("matchDeals").get());

  // Charlie CANNOT hijack/accept Bob's invite
  await assertFails(
    charlie.collection("matchDeals").doc(dealId1).update({
      opponentTag: "Charlie",
      status: "NEGOTIATING",
      updatedAt: new Date(Date.now() - 1600),
    })
  );

  // Bob accepts PENDING_INVITE -> opens isolated Private 1v1 Room (NEGOTIATING)
  await assertSucceeds(
    bob.collection("matchDeals").doc(dealId1).update({
      opponentTag: "BobFF",
      status: "NEGOTIATING",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Isolated Private Chat inside matchDeals/{dealId}/messages: participants allowed, Charlie DENIED!
  await assertSucceeds(
    alice.collection("matchDeals").doc(dealId1).collection("messages").doc("pm_1").set({
      userId: ALICE_UID,
      playerTag: "PlayerOneFF",
      senderRole: "PLAYER",
      message: "Let's play ৳60 no grenade!",
      createdAt: ts,
    })
  );
  await assertFails(
    charlie.collection("matchDeals").doc(dealId1).collection("messages").doc("pm_spy").set({
      userId: "charlie_uid",
      playerTag: "Charlie",
      senderRole: "PLAYER",
      message: "Intruding!",
      createdAt: ts,
    })
  );
  await assertFails(charlie.collection("matchDeals").doc(dealId1).collection("messages").get());

  // Once accepted into Private Room, players CANNOT cancel or delete the match!
  await assertFails(
    alice.collection("matchDeals").doc(dealId1).update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1400),
    })
  );
  await assertFails(alice.collection("matchDeals").doc(dealId1).delete());
  await assertFails(bob.collection("matchDeals").doc(dealId1).delete());

  // Bob customizes entry fee to ৳60 -> termsVersion bumps to 2 & approvals reset
  await assertSucceeds(
    bob.collection("matchDeals").doc(dealId1).update({
      entryFee: 60,
      totalPot: 120,
      rulesNote: "No grenade, 7 rounds",
      termsVersion: 2,
      creatorApprovedVersion: 0,
      opponentApprovedVersion: 0,
      lastEditedByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Alice approves version 2 first (no balance deducted yet)
  await assertSucceeds(
    alice.collection("matchDeals").doc(dealId1).update({
      creatorApprovedVersion: 2,
      noRefundAccepted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob approves version 2 second -> atomic dual escrow debit (৳60 each) + ADMIN_REVIEW + Admin alert notification
  const finalizeBatch = bob.batch();
  finalizeBatch.update(bob.collection("matchDeals").doc(dealId1), {
    opponentApprovedVersion: 2,
    noRefundAccepted: true,
    creatorPaidFromDeposit: 60,
    creatorPaidFromWinning: 0,
    opponentPaidFromDeposit: 60,
    opponentPaidFromWinning: 0,
    status: "ADMIN_REVIEW",
    updatedAt: new Date(Date.now() - 800),
  });
  finalizeBatch.update(bob.collection("users").doc(ALICE_UID), {
    balance: 0,
    winningBalance: 40,
    lastTrxRef: dealId1,
    updatedAt: new Date(Date.now() - 800),
  });
  finalizeBatch.update(bob.collection("users").doc(BOB_UID), {
    balance: 40,
    winningBalance: 20,
    lastTrxRef: dealId1,
    updatedAt: new Date(Date.now() - 800),
  });
  finalizeBatch.set(bob.collection("walletRequests").doc("wr_dual_a"), {
    userId: ALICE_UID,
    playerTag: "PlayerOneFF",
    txType: "ENTRY_FEE",
    amount: 60,
    provider: "Match Deal",
    reference: dealId1,
    accountNumber: "MD-101",
    note: "Deal #MD-101 Auto-Join",
    status: "COMPLETED",
    createdAt: new Date(Date.now() - 800),
    updatedAt: new Date(Date.now() - 800),
  });
  finalizeBatch.set(bob.collection("walletRequests").doc("wr_dual_b"), {
    userId: BOB_UID,
    playerTag: "BobFF",
    txType: "ENTRY_FEE",
    amount: 60,
    provider: "Match Deal",
    reference: dealId1,
    accountNumber: "MD-101",
    note: "Deal #MD-101 Auto-Join",
    status: "COMPLETED",
    createdAt: new Date(Date.now() - 800),
    updatedAt: new Date(Date.now() - 800),
  });
  finalizeBatch.set(bob.collection("notifications").doc("notif_deal_admin_1"), {
    title: "নতুন ম্যাচ ডিল অ্যাপ্রুভাল · #MD-101",
    message: "PlayerOneFF vs BobFF (৳60) কনফার্ম হয়েছে!",
    type: "DEAL_APPROVAL_REQUEST",
    matchCode: dealId1,
    visibility: "TARGETED",
    targetUserIds: [],
    createdAt: new Date(Date.now() - 800),
  });
  await assertSucceeds(finalizeBatch.commit());

  // Admin approves, keeps public parent roomId/roomPassword EMPTY, writes private roomAccess/credentials
  const approveBatch = admin.batch();
  approveBatch.update(admin.collection("matchDeals").doc(dealId1), {
    adminWinningPrize: 100,
    roomId: "",
    roomPassword: "",
    scheduleLabel: "Tonight 9:30 PM",
    status: "SCHEDULED",
    updatedAt: new Date(Date.now() - 500),
  });
  approveBatch.set(
    admin.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials"),
    {
      roomId: "998811",
      roomPassword: "22",
      scheduleLabel: "Tonight 9:30 PM",
      updatedAt: new Date(Date.now() - 500),
    }
  );
  await assertSucceeds(approveBatch.commit());

  // Joined players (Alice & Bob) and Admin CAN read credentials; outsider (Charlie) MUST BE DENIED!
  await assertSucceeds(alice.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials").get());
  await assertSucceeds(bob.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials").get());
  await assertSucceeds(admin.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials").get());
  await assertFails(charlie.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials").get());
  await assertFails(charlie.collection("matchDeals").doc(dealId1).collection("roomAccess").get());
  await assertFails(alice.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials").update({
    roomId: "hack",
    roomPassword: "00",
    scheduleLabel: "Now",
    updatedAt: new Date(),
  }));

  const settleBatch = admin.batch();
  settleBatch.delete(admin.collection("matchDeals").doc(dealId1).collection("messages").doc("pm_1"));
  settleBatch.delete(admin.collection("matchDeals").doc(dealId1).collection("roomAccess").doc("credentials"));
  settleBatch.update(admin.collection("users").doc(BOB_UID), {
    winningBalance: 120,
    matchesWon: 1,
    matchesPlayed: 1,
    totalEarnings: 100,
    updatedAt: new Date(Date.now() - 200),
  });
  settleBatch.delete(admin.collection("matchDeals").doc(dealId1));
  await assertSucceeds(settleBatch.commit());
});

test("Video Player Reports: <=15s up to 20 MB (45 chunks) succeeds; >16s or >21 MB fails; non-owner blocked; Admin reads & purges", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const reportId = "vr_1735689000999_101";

  // >16s video MUST fail
  await assertFails(
    alice.collection("playerReports").doc("vr_too_long").set({
      reporterUid: ALICE_UID,
      reporterTag: "PlayerOneFF",
      reportedTag: "CheaterFF",
      matchOrDealCode: "MD-101",
      reasonCategory: "হ্যাক / চিটিং",
      description: "Auto headshot",
      durationMs: 22000,
      fileSizeBytes: 500000,
      chunkCount: 1,
      mimeType: "video/mp4",
      thumbnailBase64: "data:image/jpeg;base64,AAAA",
      status: "OPEN",
      adminNote: "",
      expiresAtMillis: Date.now() + 86400000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // >21 MB or >45 chunks MUST fail
  await assertFails(
    alice.collection("playerReports").doc("vr_too_big").set({
      reporterUid: ALICE_UID,
      reporterTag: "PlayerOneFF",
      reportedTag: "CheaterFF",
      matchOrDealCode: "MD-101",
      reasonCategory: "হ্যাক / চিটিং",
      description: "Oversize clip",
      durationMs: 14000,
      fileSizeBytes: 25000000,
      chunkCount: 52,
      mimeType: "video/mp4",
      thumbnailBase64: "data:image/jpeg;base64,AAAA",
      status: "OPEN",
      adminNote: "",
      expiresAtMillis: Date.now() + 86400000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid <=15s 20 MB (42 chunks) video report batched with chunk 0 & chunk 41 succeeds
  const reportBatch = alice.batch();
  reportBatch.set(alice.collection("playerReports").doc(reportId), {
    reporterUid: ALICE_UID,
    reporterTag: "PlayerOneFF",
    reportedTag: "CheaterFF",
    matchOrDealCode: "MD-101",
    reasonCategory: "হ্যাক / চিটিং",
    description: "Auto headshot proof (20 MB HD)",
    durationMs: 15000,
    fileSizeBytes: 20000000,
    chunkCount: 42,
    mimeType: "video/mp4",
    thumbnailBase64: "data:image/jpeg;base64,AAAA",
    status: "OPEN",
    adminNote: "",
    expiresAtMillis: Date.now() + 86400000,
    createdAt: ts,
    updatedAt: ts,
  });
  reportBatch.set(alice.collection("playerReports").doc(reportId).collection("chunks").doc("0"), {
    chunkIndex: 0,
    data: "AAAA",
  });
  reportBatch.set(alice.collection("playerReports").doc(reportId).collection("chunks").doc("41"), {
    chunkIndex: 41,
    data: "BBBB",
  });
  await assertSucceeds(reportBatch.commit());

  // Bob cannot read Alice's report or chunk
  await assertFails(bob.collection("playerReports").doc(reportId).get());
  await assertFails(bob.collection("playerReports").doc(reportId).collection("chunks").doc("0").get());

  // Admin can read, update status, and purge chunks + report
  await assertSucceeds(admin.collection("playerReports").doc(reportId).get());
  await assertSucceeds(admin.collection("playerReports").doc(reportId).collection("chunks").get());
  await assertSucceeds(
    admin.collection("playerReports").doc(reportId).update({
      status: "ACTION_TAKEN",
      adminNote: "Player banned after video review",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(admin.collection("playerReports").doc(reportId).collection("chunks").doc("0").delete());
  await assertSucceeds(admin.collection("playerReports").doc(reportId).collection("chunks").doc("41").delete());
  await assertSucceeds(admin.collection("playerReports").doc(reportId).delete());
});

test("MatchProof payout lock: Admin approves & rewards once; double-payout amount change fails; player blocked", async () => {
  const admin = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(freshProfile(ALICE_UID)));
  await assertSucceeds(
    admin.collection("tournaments").doc("m_proof_1").set({
      matchCode: "55110",
      modeId: "cs_headshot",
      title: "CS Headshot Clash",
      scheduleLabel: "Tonight 8 PM",
      mapName: "Bermuda",
      matchType: "1v1",
      platform: "Android",
      totalPrize: 180,
      perKill: 0,
      entryFee: 100,
      joinedCount: 2,
      maxSlots: 2,
      roomId: "",
      roomPassword: "",
      status: "PLAYING",
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice submits proof (cannot pre-set rewardPaid)
  await assertFails(
    alice.collection("tournaments").doc("m_proof_1").collection("matchProofs").doc("p_cheat").set({
      matchId: "m_proof_1",
      matchTitle: "CS Headshot Clash",
      userId: ALICE_UID,
      gamerTag: "PlayerOneFF",
      slotNumber: 1,
      proofImageBase64: "data:image/jpeg;base64,AAAA",
      note: "I won",
      status: "PENDING",
      rewardPaid: true,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("tournaments").doc("m_proof_1").collection("matchProofs").doc("p_1").set({
      matchId: "m_proof_1",
      matchTitle: "CS Headshot Clash",
      userId: ALICE_UID,
      gamerTag: "PlayerOneFF",
      slotNumber: 1,
      proofImageBase64: "data:image/jpeg;base64,AAAA",
      note: "Won 7-3",
      status: "PENDING",
      createdAt: ts,
    })
  );

  // Admin approves proof & sets rewardPaid lock
  await assertSucceeds(
    admin.collection("tournaments").doc("m_proof_1").collection("matchProofs").doc("p_1").update({
      status: "APPROVED",
      rewardPaid: true,
      rewardAmount: 180,
      rewardNote: "Screenshot verified winner",
      rewardedBy: ADMIN_UID,
      rewardedAt: new Date(Date.now() - 500),
    })
  );

  // Subsequent attempt to alter rewardAmount once rewardPaid == true MUST FAIL
  await assertFails(
    admin.collection("tournaments").doc("m_proof_1").collection("matchProofs").doc("p_1").update({
      status: "APPROVED",
      rewardPaid: true,
      rewardAmount: 500,
      rewardedAt: new Date(Date.now() - 200),
    })
  );
});


