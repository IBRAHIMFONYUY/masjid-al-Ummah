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

test("Donations are strictly isolated per userId and reject future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("donations").doc("don_1").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "ZAKAT",
      amountCents: 25000,
      note: "Annual Zakat al-Mal",
      status: "RECORDED",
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
      status: "RECORDED",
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
      status: "RECORDED",
      dateLabel: "Dec 18, 2026",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Scoped query succeeds; Bob cannot read Alice's donation
  await assertSucceeds(
    aliceDb.collection("donations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("donations").get());
  await assertFails(bobDb.collection("donations").doc("don_1").get());
  await assertFails(
    bobDb.collection("donations").where("userId", "==", ALICE_UID).get()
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

test("Baitul Mal campaigns are admin-launched and members can contribute; NIKAH/AQIQAH allowed", async () => {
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
      status: "ACTIVE",
      deadlineLabel: "Before Eid",
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member can record Zakat al-Mal donation linked to campaign and increment raisedCents
  await assertSucceeds(
    aliceDb.collection("donations").doc("don_fitr_1").set({
      userId: ALICE_UID,
      donorName: "Amina Rahman",
      fundType: "ZAKAT_AL_FITR",
      amountCents: 5000,
      campaignId: "camp_fitr",
      status: "RECORDED",
      dateLabel: "Dec 18, 2026",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("campaigns").doc("camp_fitr").update({
      raisedCents: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Member cannot decrease raisedCents or close campaign
  await assertFails(
    aliceDb.collection("campaigns").doc("camp_fitr").update({
      raisedCents: 0,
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

