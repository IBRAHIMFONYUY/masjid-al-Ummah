const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_member_1";
const BOB_UID = "bob_member_2";
const ADMIN_EMAIL = "ibrahimfonyuy06@gmail.com";
const ADMIN_UID = "admin_imam_1";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write community data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("announcements").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("donations").where("userId", "==", ALICE_UID).get()
  );
});

test("Member profile registration blocks self-assigned ADMIN role and isolates PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid member profile creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      role: "MEMBER",
      householdSize: 4,
      skills: "Teaching, Hospitality",
      committee: "Community Care",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject self-assigned ADMIN role
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob User",
      role: "ADMIN",
      householdSize: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject member escalating their own role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial profile update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Amina K. Rahman",
      householdSize: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Private PII isolation
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("private")
      .doc("profile")
      .set({
        userId: ALICE_UID,
        email: "amina@example.com",
        phone: "555-0142",
        address: "123 Crescent Way",
        emergencyContact: "Tariq 555-0199",
        updatedAt: now,
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("private")
      .doc("profile")
      .get()
  );
});

test("Email spoofing attack without email_verified is denied admin writes", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    spoofDb.collection("announcements").doc("ann_spoof").set({
      title: "Fake Notice",
      body: "Trying to spoof verified admin email",
      category: "GENERAL",
      authorId: "spoof_uid",
      authorName: "Spoofer",
      pinned: false,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Verified admin can publish announcements, events, programs, and reports", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const memberDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "Friday Jumuah Reminder",
      body: "Khutbah begins promptly at 1:15 PM in the main prayer hall.",
      category: "PRAYER",
      authorId: ADMIN_UID,
      authorName: "Imam Ibrahim",
      pinned: true,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member query matching rules filter succeeds; unfiltered fails
  await assertSucceeds(
    memberDb.collection("announcements").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(memberDb.collection("announcements").get());

  // Member cannot write announcements
  await assertFails(
    memberDb.collection("announcements").doc("ann_2").set({
      title: "Unauthorized",
      body: "Members cannot create announcements.",
      category: "GENERAL",
      authorId: ALICE_UID,
      authorName: "Amina",
      pinned: false,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("financialReports").doc("rep_2026_12").set({
      periodLabel: "December 2026",
      incomeCents: 2450000,
      expenseCents: 1820000,
      zakatDistributedCents: 650000,
      summary: "All operating obligations met and Zakat fully disbursed.",
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      createdAt: now,
    })
  );
});

test("Donations are strictly isolated per userId, start as PENDING_REVIEW, and reject future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("donations").doc("don_1").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "ZAKAT_AL_MAL",
      amountCents: 25000,
      currency: "XAF",
      paymentMethod: "MTN_MOMO",
      receiptMessage: "TxId: 88291003 Confirmed 25000 FCFA",
      transactionRef: "88291003",
      note: "Annual Zakat al-Mal",
      status: "PENDING_REVIEW",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member cannot self-verify a donation on create
  await assertFails(
    aliceDb.collection("donations").doc("don_self_verify").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "ZAKAT_AL_MAL",
      amountCents: 25000,
      status: "VERIFIED",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost field ("id")
  await assertFails(
    aliceDb.collection("donations").doc("don_bad").set({
      id: "don_bad",
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "GENERAL",
      amountCents: 5000,
      status: "PENDING_REVIEW",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("donations").doc("don_future").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "GENERAL",
      amountCents: 5000,
      status: "PENDING_REVIEW",
      dateLabel: "Dec 18, 2026",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Scoped query succeeds; Bob cannot read or verify Alice's donation
  await assertSucceeds(
    aliceDb.collection("donations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("donations").get());
  await assertFails(bobDb.collection("donations").doc("don_1").get());
  await assertFails(
    bobDb.collection("donations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(
    aliceDb.collection("donations").doc("don_1").update({
      status: "VERIFIED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can review and verify Alice's donation
  await assertSucceeds(
    adminDb.collection("donations").doc("don_1").update({
      status: "VERIFIED",
      reviewNote: "Matched MTN MoMo ref 88291003",
      reviewedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Personal enrollments, attendance, RSVPs, and service requests enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("prog_tajweed")
      .set({
        userId: ALICE_UID,
        programId: "prog_tajweed",
        programTitle: "Foundations of Tajweed",
        completedLessons: 2,
        totalLessons: 12,
        status: "ACTIVE",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("prog_tajweed")
      .update({
        completedLessons: 3,
        status: "ACTIVE",
        updatedAt: new Date(Date.now() - 500),
      })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("att_1")
      .set({
        userId: ALICE_UID,
        activityTitle: "Jumuah Congregational Prayer",
        category: "JUMUAH",
        dateLabel: "Dec 18, 2026",
        notes: "First prayer session",
        createdAt: now,
      })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attendance").get()
  );
});

test("Islamic Feed allows member posts, likes, comments, shares, and blocks role spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Member can post as MEMBER
  await assertSucceeds(
    aliceDb.collection("feedPosts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Amina Rahman",
      authorRole: "MEMBER",
      category: "HADITH",
      title: "Morning Reminder",
      content: "The best charity is given in secret and with sincerity.",
      likeCount: 0,
      commentCount: 0,
      shareCount: 0,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member cannot spoof ADMIN role on post
  await assertFails(
    bobDb.collection("feedPosts").doc("post_spoof").set({
      authorId: BOB_UID,
      authorName: "Bob User",
      authorRole: "ADMIN",
      category: "REMINDER",
      content: "Trying to impersonate an admin.",
      likeCount: 0,
      commentCount: 0,
      shareCount: 0,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can like, comment, and increment counters
  await assertSucceeds(
    bobDb.collection("feedPosts").doc("post_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("feedPosts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob User",
      text: "JazakAllah Khair for sharing!",
      dateLabel: "Dec 18",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("feedPosts").doc("post_1").update({
      likeCount: 1,
      commentCount: 1,
      shareCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot delete Alice's post; Admin can moderate and delete
  await assertFails(bobDb.collection("feedPosts").doc("post_1").delete());
  await assertSucceeds(adminDb.collection("feedPosts").doc("post_1").delete());
});

test("Baitul Mal campaigns are admin-managed (members submit PENDING_REVIEW receipts; NIKAH/AQIQAH allowed)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Member cannot launch a Baitul Mal campaign
  await assertFails(
    aliceDb.collection("campaigns").doc("camp_unauth").set({
      title: "Unauthorized Drive",
      description: "Members cannot launch official campaigns.",
      fundType: "ZAKAT_AL_FITR",
      goalCents: 100000,
      raisedCents: 0,
      status: "ACTIVE",
      deadlineLabel: "Eid",
      visibility: "PUBLIC",
      authorId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin launches Zakat al-Fitr campaign
  await assertSucceeds(
    adminDb.collection("campaigns").doc("camp_fitr").set({
      title: "Eid Zakat al-Fitr Relief",
      description: "Collect and distribute Zakat al-Fitr food packs to families in need.",
      fundType: "ZAKAT_AL_FITR",
      goalCents: 500000,
      raisedCents: 0,
      currency: "XAF",
      status: "ACTIVE",
      deadlineLabel: "Before Eid",
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member submits PENDING_REVIEW pledge/receipt, and cannot directly mutate campaign raisedCents
  await assertSucceeds(
    aliceDb.collection("donations").doc("don_fitr_1").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "ZAKAT_AL_FITR",
      amountCents: 5000,
      currency: "XAF",
      paymentMethod: "ORANGE_MONEY",
      receiptMessage: "OrangeMoney Ref #OM4412",
      campaignId: "camp_fitr",
      status: "PENDING_REVIEW",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("campaigns").doc("camp_fitr").update({
      raisedCents: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin verifies and increments raisedCents on the campaign
  await assertSucceeds(
    adminDb.collection("campaigns").doc("camp_fitr").update({
      raisedCents: 5000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Member can submit NIKAH and AQIQAH ceremony requests
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("serviceRequests").doc("req_nikah").set({
      userId: ALICE_UID,
      category: "NIKAH",
      subject: "Nikah scheduling inquiry",
      details: "Requesting guidance for an Islamic marriage ceremony next month.",
      status: "SUBMITTED",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("serviceRequests").doc("req_aqiqah").set({
      userId: ALICE_UID,
      category: "AQIQAH",
      subject: "Newborn naming ceremony",
      details: "Requesting Aqiqah blessing and family gathering coordination.",
      status: "SUBMITTED",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin approval queue protects PENDING submissions, blocks self-approval, and grants privileges upon admin promotion", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofDb = testEnv
    .authenticatedContext("spoof_admin", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  const superAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Alice creates a member profile first
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Rahman",
      role: "MEMBER",
      householdSize: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant cannot submit pre-approved request
  await assertFails(
    aliceDb.collection("adminRequests").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Amina Rahman",
      email: "amina@example.com",
      requestedTitle: "Secretary",
      status: "APPROVED",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant cannot submit request under someone else's uid
  await assertFails(
    aliceDb.collection("adminRequests").doc(BOB_UID).set({
      uid: BOB_UID,
      displayName: "Amina Rahman",
      email: "amina@example.com",
      requestedTitle: "Secretary",
      status: "PENDING",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid PENDING request by owner succeeds
  await assertSucceeds(
    aliceDb.collection("adminRequests").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Amina Rahman",
      email: "amina@example.com",
      requestedTitle: "Madarassatu Coordinator",
      note: "Coordinating weekend Quran classes",
      status: "PENDING",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner can read own request; Bob cannot read/list; Alice cannot self-update status
  await assertSucceeds(aliceDb.collection("adminRequests").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("adminRequests").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("adminRequests").get());
  await assertFails(
    aliceDb.collection("adminRequests").doc(ALICE_UID).update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unverified spoof admin cannot list or approve
  await assertFails(spoofDb.collection("adminRequests").get());
  await assertFails(
    spoofDb.collection("adminRequests").doc(ALICE_UID).update({
      status: "APPROVED",
      reviewedBy: "spoof_admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-admin cannot add themselves to /admins
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      title: "Self Promoted",
      createdAt: now,
    })
  );

  // Verified super-admin lists queue, approves request, adds /admins/{uid}, and upgrades /users/{uid}.role
  await assertSucceeds(superAdminDb.collection("adminRequests").get());
  await assertSucceeds(
    superAdminDb.collection("adminRequests").doc(ALICE_UID).update({
      status: "APPROVED",
      adminMessage: "Welcome to Masjidul Umar leadership.",
      reviewedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    superAdminDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      title: "Madarassatu Coordinator",
      createdAt: now,
    })
  );
  await assertSucceeds(
    superAdminDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Now Alice possesses admin permissions via /admins/{ALICE_UID}
  await assertSucceeds(
    aliceDb.collection("announcements").doc("ann_by_promoted").set({
      title: "Madarassatu Registration Open",
      body: "Saturday and Sunday youth Quran halaqa begins this week.",
      category: "EDUCATION",
      authorId: ALICE_UID,
      authorName: "Amina Rahman",
      pinned: false,
      visibility: "PUBLIC",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Islamic Academy progress validates topic, correct <= answered invariant, and owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid create
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("QURAN")
      .set({
        userId: ALICE_UID,
        topic: "QURAN",
        answeredCount: 5,
        correctCount: 4,
        xp: 60,
        lastSurahNumber: 18,
        lastAyahNumber: 10,
        updatedAt: now,
      })
  );

  // Valid update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("QURAN")
      .update({
        answeredCount: 6,
        correctCount: 5,
        xp: 75,
        lastSurahNumber: 18,
        lastAyahNumber: 11,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject impossible score (correctCount > answeredCount)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("FIQH")
      .set({
        userId: ALICE_UID,
        topic: "FIQH",
        answeredCount: 2,
        correctCount: 5,
        xp: 100,
        updatedAt: now,
      })
  );

  // Reject invalid topic enum or out-of-range surah number
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("INVALID")
      .set({
        userId: ALICE_UID,
        topic: "HISTORY",
        answeredCount: 1,
        correctCount: 1,
        xp: 10,
        updatedAt: now,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("QURAN")
      .update({
        lastSurahNumber: 115,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("academyProgress").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("academyProgress")
      .doc("QURAN")
      .set({
        userId: BOB_UID,
        topic: "QURAN",
        answeredCount: 1,
        correctCount: 1,
        xp: 10,
        updatedAt: now,
      })
  );
});

test("Quran ayah bookmarks validate surah/ayah bounds and enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid bookmark creation
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("surah_2_ayah_255")
      .set({
        userId: ALICE_UID,
        surahNumber: 2,
        surahName: "Al-Baqarah",
        ayahNumber: 255,
        note: "Ayat al-Kursi evening review",
        excerpt: "Allahu la ilaha illa Huwa, Al-Hayyul-Qayyum",
        updatedLabel: "Dec 18, 2026",
        updatedAt: now,
      })
  );

  // Valid bookmark update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("surah_2_ayah_255")
      .update({
        note: "Memorized Ayat al-Kursi!",
        updatedLabel: "Dec 18, 2026",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject invalid surahNumber (> 114) and ayahNumber (< 1 or > 286)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("bad_surah")
      .set({
        userId: ALICE_UID,
        surahNumber: 115,
        surahName: "Invalid",
        ayahNumber: 1,
        updatedLabel: "Dec 18, 2026",
        updatedAt: now,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("bad_ayah")
      .set({
        userId: ALICE_UID,
        surahNumber: 1,
        surahName: "Al-Fatihah",
        ayahNumber: 0,
        updatedLabel: "Dec 18, 2026",
        updatedAt: now,
      })
  );

  // Bob cannot read, modify, or delete Alice's bookmarks
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quranBookmarks").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("surah_2_ayah_255")
      .delete()
  );

  // Alice can delete own bookmark
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quranBookmarks")
      .doc("surah_2_ayah_255")
      .delete()
  );
});

test("Feed post reports and FCM device tokens enforce moderation and privilege boundaries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Member submits OPEN post report
  await assertSucceeds(
    bobDb.collection("postReports").doc("rep_post_1").set({
      postId: "post_1",
      postAuthorName: "Amina Rahman",
      postExcerpt: "Off-topic link",
      reporterId: BOB_UID,
      reporterName: "Bob User",
      reason: "SPAM",
      details: "Contains promotional spam link.",
      status: "OPEN",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Members cannot list all reports or resolve reports
  await assertFails(bobDb.collection("postReports").get());
  await assertFails(aliceDb.collection("postReports").doc("rep_post_1").get());
  await assertFails(
    bobDb.collection("postReports").doc("rep_post_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin lists and resolves report
  await assertSucceeds(adminDb.collection("postReports").get());
  await assertSucceeds(
    adminDb.collection("postReports").doc("rep_post_1").update({
      status: "RESOLVED",
      resolutionNote: "Post reviewed and removed.",
      reviewedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // FCM tokens: owner can register with isAdmin == false, blocked from claiming isAdmin == true
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fcmTokens").doc("dev_alice_1").set({
      userId: ALICE_UID,
      token: "fcm_valid_sample_token_1234567890",
      platform: "ANDROID",
      feedAlertsEnabled: true,
      isAdmin: false,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).collection("fcmTokens").doc("dev_bob_1").set({
      userId: BOB_UID,
      token: "fcm_valid_sample_token_0987654321",
      platform: "ANDROID",
      feedAlertsEnabled: true,
      isAdmin: true,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("fcmTokens").get()
  );
});

test("Authors can edit own feed posts with videoBase64 and roles grant scoped Educator/Treasurer/Volunteer privileges", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const educatorUid = "educator_uid_1";
  const treasurerUid = "treasurer_uid_1";
  const educatorDb = testEnv.authenticatedContext(educatorUid).firestore();
  const treasurerDb = testEnv.authenticatedContext(treasurerUid).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Setup user profiles with specific roles assigned by Admin
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Volunteer",
      role: "MEMBER",
      householdSize: 2,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    educatorDb.collection("users").doc(educatorUid).set({
      userId: educatorUid,
      displayName: "Ustadh Educator",
      role: "MEMBER",
      householdSize: 3,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    treasurerDb.collection("users").doc(treasurerUid).set({
      userId: treasurerUid,
      displayName: "Haji Treasurer",
      role: "MEMBER",
      householdSize: 4,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({ role: "VOLUNTEER", updatedAt: now })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(educatorUid).update({ role: "EDUCATOR", updatedAt: now })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(treasurerUid).update({ role: "TREASURER", updatedAt: now })
  );

  // Volunteer creates and edits own feed post with inline videoBase64
  await assertSucceeds(
    aliceDb.collection("feedPosts").doc("post_vid_1").set({
      authorId: ALICE_UID,
      authorName: "Amina Volunteer",
      authorRole: "VOLUNTEER",
      category: "COMMUNITY",
      title: "Cleanup Clip",
      content: "Preparation before Jumuah prayer at Nkozoa Lac.",
      mediaType: "VIDEO",
      videoBase64: "AAAAIGZ0eXBpc29t",
      likeCount: 0,
      commentCount: 0,
      shareCount: 0,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("feedPosts").doc("post_vid_1").update({
      content: "Updated: Preparation before Jumuah prayer is complete.",
      category: "REMINDER",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Bob cannot edit Alice's post
  await assertFails(
    bobDb.collection("feedPosts").doc("post_vid_1").update({
      content: "Hijacked content",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin posts VOLUNTEERS and LEADERSHIP internal notices
  await assertSucceeds(
    adminDb.collection("internalNotices").doc("notice_vol").set({
      title: "Volunteer Setup",
      body: "Meet 30 minutes before Maghrib.",
      audience: "VOLUNTEERS",
      authorId: ADMIN_UID,
      authorName: "Ameer",
      dateLabel: "Dec 18",
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("internalNotices").doc("notice_lead").set({
      title: "Board Briefing",
      body: "Review quarterly financial ledger.",
      audience: "LEADERSHIP",
      authorId: ADMIN_UID,
      authorName: "Ameer",
      dateLabel: "Dec 18",
      createdAt: now,
    })
  );

  // Volunteer can read VOLUNTEERS notice but NOT LEADERSHIP notice
  await assertSucceeds(aliceDb.collection("internalNotices").doc("notice_vol").get());
  await assertFails(aliceDb.collection("internalNotices").doc("notice_lead").get());

  // Educator can read LEADERSHIP notice and create Madarassatu program, cannot verify donations
  await assertSucceeds(educatorDb.collection("internalNotices").doc("notice_lead").get());
  await assertSucceeds(
    educatorDb.collection("programs").doc("prog_edu_1").set({
      title: "Tajweed Mastery",
      instructor: "Ustadh Educator",
      summary: "Weekly recitation accuracy and makharij class.",
      schedule: "Sat 4:00 PM",
      track: "TAJWEED",
      level: "INTERMEDIATE",
      totalLessons: 10,
      status: "ACTIVE",
      visibility: "PUBLIC",
      authorId: educatorUid,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Treasurer can verify donations and read all donations, cannot create public announcements
  await assertSucceeds(
    aliceDb.collection("donations").doc("don_t_1").set({
      userId: ALICE_UID,
      donorName: "Amina Volunteer",
      fundType: "SADAQAH",
      amountCents: 15000,
      currency: "XAF",
      paymentMethod: "MTN_MOMO",
      status: "PENDING_REVIEW",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(treasurerDb.collection("donations").get());
  await assertSucceeds(
    treasurerDb.collection("donations").doc("don_t_1").update({
      status: "VERIFIED",
      reviewedBy: treasurerUid,
      reviewNote: "Confirmed on Baitul Mal MoMo line.",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    treasurerDb.collection("announcements").doc("ann_unauth").set({
      title: "Unauthorized Broadcast",
      body: "Treasurer cannot publish official announcements.",
      category: "GENERAL",
      authorId: treasurerUid,
      authorName: "Haji Treasurer",
      pinned: false,
      visibility: "PUBLIC",
      dateLabel: "Dec 18",
      createdAt: now,
      updatedAt: now,
    })
  );
});


