const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

const DATABASE_ID = "ai-studio-android-masjidum-4d91012e-6c9c-4e62-89ab-c5c1269ed813";
const db = getFirestore(DATABASE_ID);
const messaging = getMessaging();

const TOPIC_ANNOUNCEMENTS = "masjid_announcements";
const TOPIC_COMMUNITY = "masjid_community";
const TOPIC_ADMINS = "masjid_admins";
const TOPIC_ROLE_VOLUNTEER = "masjid_role_volunteer";
const TOPIC_ROLE_EDUCATOR = "masjid_role_educator";
const TOPIC_ROLE_TREASURER = "masjid_role_treasurer";

const CHANNEL_ANNOUNCEMENTS = "masjid_announcements";
const CHANNEL_COMMUNITY = "masjid_community";

async function sendToTopic(topic, title, body, data = {}) {
  const channelId = data.channelId || (topic === TOPIC_COMMUNITY ? CHANNEL_COMMUNITY : CHANNEL_ANNOUNCEMENTS);
  await messaging.send({
    topic,
    notification: { title, body },
    data: {
      title,
      body,
      channelId,
      ...Object.fromEntries(Object.entries(data).map(([k, v]) => [k, String(v ?? "")])),
    },
    android: {
      priority: "high",
      notification: {
        channelId,
        sound: "default",
      },
    },
  });
}

async function sendToUserTokens(uid, title, body, data = {}) {
  if (!uid) return;
  const snap = await db.collection("users").doc(uid).collection("fcmTokens").get();
  if (snap.empty) return;

  const entries = snap.docs
    .map((doc) => ({ ref: doc.ref, token: doc.get("token") }))
    .filter((item) => typeof item.token === "string" && item.token.length > 0);
  if (entries.length === 0) return;

  const channelId = data.channelId || CHANNEL_ANNOUNCEMENTS;
  const response = await messaging.sendEachForMulticast({
    tokens: entries.map((e) => e.token),
    notification: { title, body },
    data: {
      title,
      body,
      channelId,
      ...Object.fromEntries(Object.entries(data).map(([k, v]) => [k, String(v ?? "")])),
    },
    android: {
      priority: "high",
      notification: {
        channelId,
        sound: "default",
      },
    },
  });

  // Prune stale/invalid registration tokens automatically.
  const deletions = [];
  response.responses.forEach((res, idx) => {
    const code = res.error?.code;
    if (
      code === "messaging/registration-token-not-registered" ||
      code === "messaging/invalid-registration-token"
    ) {
      deletions.push(entries[idx].ref.delete().catch(() => {}));
    }
  });
  await Promise.all(deletions);
}

exports.onAnnouncementCreated = onDocumentCreated(
  { document: "announcements/{announcementId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status === "ARCHIVED") return;
    await sendToTopic(
      TOPIC_ANNOUNCEMENTS,
      `Official Announcement: ${data.title || "Masjidul Umar"}`,
      String(data.body || "").slice(0, 160),
      { type: "ANNOUNCEMENT", refId: event.params.announcementId, channelId: CHANNEL_ANNOUNCEMENTS }
    );
  }
);

exports.onCampaignCreated = onDocumentCreated(
  { document: "campaigns/{campaignId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status === "ARCHIVED") return;
    await sendToTopic(
      TOPIC_ANNOUNCEMENTS,
      `New Baitul Mal Campaign: ${data.title || "Community Fund"}`,
      String(data.description || "").slice(0, 160),
      { type: "CAMPAIGN", refId: event.params.campaignId, channelId: CHANNEL_ANNOUNCEMENTS }
    );
  }
);

exports.onFeedPostCreated = onDocumentCreated(
  { document: "feedPosts/{postId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data) return;
    const body = data.title ? data.title : String(data.content || "").slice(0, 140);
    await sendToTopic(
      TOPIC_COMMUNITY,
      `${data.authorName || "Member"} posted in Masjidul Umar`,
      body,
      { type: "FEED_POST", refId: event.params.postId, channelId: CHANNEL_COMMUNITY }
    );
  }
);

exports.onInternalNoticeCreated = onDocumentCreated(
  { document: "internalNotices/{noticeId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data) return;
    const audience = String(data.audience || "ALL_MEMBERS");
    const title = `Mosque Notice: ${data.title || "Update"}`;
    const body = String(data.body || "").slice(0, 160);
    const meta = {
      type: "INTERNAL_NOTICE",
      audience,
      refId: event.params.noticeId,
      channelId: CHANNEL_ANNOUNCEMENTS,
    };

    if (audience === "ALL_MEMBERS") {
      await sendToTopic(TOPIC_ANNOUNCEMENTS, title, body, meta);
    } else if (audience === "VOLUNTEERS") {
      await Promise.all([
        sendToTopic(TOPIC_ROLE_VOLUNTEER, title, body, meta),
        sendToTopic(TOPIC_ROLE_EDUCATOR, title, body, meta),
        sendToTopic(TOPIC_ROLE_TREASURER, title, body, meta),
        sendToTopic(TOPIC_ADMINS, title, body, meta),
      ]);
    } else if (audience === "LEADERSHIP") {
      await Promise.all([
        sendToTopic(TOPIC_ROLE_EDUCATOR, title, body, meta),
        sendToTopic(TOPIC_ROLE_TREASURER, title, body, meta),
        sendToTopic(TOPIC_ADMINS, title, body, meta),
      ]);
    }
  }
);

exports.onMemberRoleUpdated = onDocumentUpdated(
  { document: "users/{userId}", database: DATABASE_ID },
  async (event) => {
    const before = event.data?.before?.data();
    const after = event.data?.after?.data();
    if (!before || !after || before.role === after.role) return;

    await sendToUserTokens(
      event.params.userId,
      "Masjid Role Updated",
      `Assalamu Alaikum! Your Masjidul Umar role has been updated to ${after.role || "MEMBER"}.`,
      {
        type: "ROLE_UPDATED",
        role: after.role || "MEMBER",
        refId: event.params.userId,
        channelId: CHANNEL_ANNOUNCEMENTS,
      }
    );
  }
);

exports.onAdminRequestCreated = onDocumentCreated(
  { document: "adminRequests/{requestUid}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "PENDING") return;
    await sendToTopic(
      TOPIC_ADMINS,
      "New Admin Approval Request",
      `${data.displayName || "Member"} requested ${data.requestedTitle || "Admin"} access.`,
      { type: "ADMIN_ALERT", refId: event.params.requestUid, channelId: CHANNEL_ANNOUNCEMENTS }
    );
  }
);

exports.onAdminRequestReviewed = onDocumentUpdated(
  { document: "adminRequests/{requestUid}", database: DATABASE_ID },
  async (event) => {
    const before = event.data?.before?.data();
    const after = event.data?.after?.data();
    if (!before || !after || before.status === after.status) return;

    if (after.status === "APPROVED") {
      await sendToUserTokens(
        event.params.requestUid,
        "Admin Account Approved!",
        after.adminMessage || "Assalamu Alaikum! Your Masjidul Umar Admin account has been approved.",
        { type: "ADMIN_APPROVAL", refId: event.params.requestUid, channelId: CHANNEL_ANNOUNCEMENTS }
      );
    } else if (after.status === "REJECTED") {
      await sendToUserTokens(
        event.params.requestUid,
        "Admin Request Update",
        after.adminMessage || "Your admin access request was declined. Contact mosque leadership for details.",
        { type: "ADMIN_APPROVAL", refId: event.params.requestUid, channelId: CHANNEL_ANNOUNCEMENTS }
      );
    }
  }
);

exports.onDonationCreated = onDocumentCreated(
  { document: "donations/{donationId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "PENDING_REVIEW") return;
    const title = "New Donation Receipt Submitted";
    const body = `${data.donorName || "Member"} submitted a payment receipt for review.`;
    const meta = { type: "ADMIN_ALERT", refId: event.params.donationId, channelId: CHANNEL_ANNOUNCEMENTS };
    await Promise.all([
      sendToTopic(TOPIC_ADMINS, title, body, meta),
      sendToTopic(TOPIC_ROLE_TREASURER, title, body, meta),
    ]);
  }
);

exports.onDonationReviewed = onDocumentUpdated(
  { document: "donations/{donationId}", database: DATABASE_ID },
  async (event) => {
    const before = event.data?.before?.data();
    const after = event.data?.after?.data();
    if (!before || !after || before.status === after.status) return;

    if (after.status === "VERIFIED") {
      await sendToUserTokens(
        after.userId,
        "Donation Verified!",
        after.reviewNote || "Your contribution has been verified. JazakAllah Khair!",
        { type: "DONATION_STATUS", refId: event.params.donationId, channelId: CHANNEL_ANNOUNCEMENTS }
      );
    } else if (after.status === "REJECTED") {
      await sendToUserTokens(
        after.userId,
        "Receipt Review Update",
        after.reviewNote || "Please double-check your pasted receipt message and resubmit.",
        { type: "DONATION_STATUS", refId: event.params.donationId, channelId: CHANNEL_ANNOUNCEMENTS }
      );
    }
  }
);

exports.onPostReportCreated = onDocumentCreated(
  { document: "postReports/{reportId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "OPEN") return;
    await sendToTopic(
      TOPIC_ADMINS,
      "Post Reported for Moderation",
      `${data.reporterName || "Member"} flagged a post for review.`,
      { type: "ADMIN_ALERT", refId: event.params.reportId, channelId: CHANNEL_ANNOUNCEMENTS }
    );
  }
);

exports.onEventCreated = onDocumentCreated(
  { document: "events/{eventId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status === "ARCHIVED") return;
    await sendToTopic(
      TOPIC_ANNOUNCEMENTS,
      `New Event: ${data.title || "Masjid Gathering"}`,
      `${data.dateLabel || ""} · ${data.location || "Masjidul Umar"}`.trim().slice(0, 160),
      { type: "ANNOUNCEMENT", refId: event.params.eventId, channelId: CHANNEL_ANNOUNCEMENTS }
    );
  }
);

exports.onProgramCreated = onDocumentCreated(
  { document: "programs/{programId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status === "ARCHIVED") return;
    await sendToTopic(
      TOPIC_COMMUNITY,
      `New Class: ${data.title || "Islamic Program"}`,
      `${data.schedule || ""} · ${data.instructor || "Masjidul Umar"}`.trim().slice(0, 160),
      { type: "FEED_POST", refId: event.params.programId, channelId: CHANNEL_COMMUNITY }
    );
  }
);

exports.onImamRequestCreated = onDocumentCreated(
  { document: "users/{userId}/imamRequests/{requestId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    if (!data || data.status !== "SUBMITTED") return;
    const sender = data.anonymous ? "Anonymous Member" : (data.senderName || "A member");
    const title = "New Imam Q&A / Counseling Request";
    const body = `${sender} asked: ${String(data.subject || "Private question").slice(0, 120)}`;
    const meta = {
      type: "IMAM_REQUEST",
      refId: event.params.requestId,
      channelId: CHANNEL_ANNOUNCEMENTS,
    };
    await Promise.all([
      sendToTopic(TOPIC_ROLE_EDUCATOR, title, body, meta),
      sendToTopic(TOPIC_ADMINS, title, body, meta),
    ]);
  }
);

// Sends killed-app personal push alerts when another user likes your post, replies to your comment,
// or an Imam/Educator answers your private Q&A request.
exports.onUserNotificationCreated = onDocumentCreated(
  { document: "users/{userId}/notifications/{notificationId}", database: DATABASE_ID },
  async (event) => {
    const data = event.data?.data();
    const targetUid = event.params.userId;
    if (!data || !targetUid || data.read === true) return;
    if (data.actorId && data.actorId === targetUid) return;

    const type = String(data.type || "SYSTEM");
    // Donation verification pushes are already handled directly by onDonationReviewed.
    if (type !== "POST_LIKE" && type !== "COMMENT_REPLY" && type !== "IMAM_REPLY" && type !== "SYSTEM") {
      return;
    }

    const channelId = type === "IMAM_REPLY" ? CHANNEL_ANNOUNCEMENTS : CHANNEL_COMMUNITY;
    await sendToUserTokens(
      targetUid,
      String(data.title || "Masjidul Umar").slice(0, 120),
      String(data.body || "You have a new update.").slice(0, 200),
      {
        type,
        refId: data.targetRefId || event.params.notificationId,
        channelId,
      }
    );
  }
);
