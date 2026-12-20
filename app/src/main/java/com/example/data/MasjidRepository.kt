package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MasjidRepository(
    private val db: FirebaseFirestore,
    private val localDao: MasjidLocalDao? = null
) {

    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ).also { instance ->
            runCatching {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(50L * 1024L * 1024L) // 50 MB offline cache
                            .build()
                    )
                    .build()
                instance.firestoreSettings = settings
            }
        },
        localDao = runCatching {
            MasjidLocalDatabase.getDatabase(context.applicationContext).localDao()
        }.getOrNull()
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun todayLabel(): String =
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())

    @Volatile
    var hasApprovedAdminRecord: Boolean = false

    @Volatile
    var currentMemberRole: MemberRole = MemberRole.MEMBER

    private fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return isVerifiedAdminEmail(user.email, user.isEmailVerified) || hasApprovedAdminRecord
    }

    private fun <T> Flow<T>.logAndRethrow(
        uid: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = error.extractFirestoreError()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- Social Islamic Feed ---

    fun observeCachedFeedPosts(): Flow<List<FeedPost>> =
        localDao?.getCachedFeedPosts()?.map { entities -> entities.map { it.toFeedPost() } }
            ?: flow { emit(emptyList()) }

    fun observeFeedPosts(): Flow<List<FeedPost>> = flow {
        val uid = requireUserId()
        val cached = runCatching {
            localDao?.getCachedFeedPostsOnce()?.map { it.toFeedPost() }.orEmpty()
        }.getOrDefault(emptyList())
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        emitAll(
            db.collection("feedPosts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    val posts = snap.toObjects(FeedPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    runCatching {
                        localDao?.replaceFeedPosts(posts.map { it.toCachedEntity() })
                    }
                    posts
                }
                .catch { error ->
                    val fallback = runCatching {
                        localDao?.getCachedFeedPostsOnce()?.map { it.toFeedPost() }.orEmpty()
                    }.getOrDefault(emptyList())
                    if (fallback.isNotEmpty()) {
                        emit(fallback)
                    } else {
                        throw error
                    }
                }
                .logAndRethrow(uid, OperationType.LIST, "feedPosts")
        )
    }

    suspend fun refreshFeedPosts(): Result<List<FeedPost>> {
        val path = "feedPosts"
        return try {
            requireUserId()
            val snap = db.collection("feedPosts")
                .whereEqualTo("visibility", "PUBLIC")
                .get(Source.SERVER)
                .await()
            val posts = snap.toObjects(FeedPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
            runCatching {
                localDao?.replaceFeedPosts(posts.map { it.toCachedEntity() })
            }
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observePostLikedByMe(postId: String): Flow<Boolean> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("feedPosts").document(postId).collection("likes").document(uid)
                .snapshots()
                .map { it.exists() }
                .logAndRethrow(uid, OperationType.GET, "feedPosts/$postId/likes/$uid")
        )
    }

    fun observePostComments(postId: String): Flow<List<FeedComment>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("feedPosts").document(postId).collection("comments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FeedComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "feedPosts/$postId/comments")
        )
    }

    fun observeCommentLikedByMe(postId: String, commentId: String): Flow<Boolean> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("feedPosts").document(postId)
                .collection("comments").document(commentId)
                .collection("likes").document(uid)
                .snapshots()
                .map { it.exists() }
                .logAndRethrow(uid, OperationType.GET, "feedPosts/$postId/comments/$commentId/likes/$uid")
        )
    }

    suspend fun createFeedPost(
        title: String,
        content: String,
        category: FeedCategory,
        authorName: String,
        authorRole: MemberRole = currentMemberRole,
        mediaType: FeedMediaType = FeedMediaType.NONE,
        mediaUrl: String = "",
        imageBase64: String = "",
        videoBase64: String = ""
    ): Result<Unit> {
        var path = "feedPosts"
        return try {
            val uid = requireUserId()
            val cleanContent = content.trim()
            require(cleanContent.length in 5..2000) { "Post content must be 5–2000 characters." }

            val cleanUrl = mediaUrl.trim().take(600)
            val cleanBase64 = imageBase64.trim()
            val cleanVideoBase64 = videoBase64.trim()
            if (cleanBase64.length > 200_000) {
                return Result.failure(IllegalArgumentException("Image is too large. Please pick a smaller photo."))
            }
            if (cleanVideoBase64.length > 480_000) {
                return Result.failure(IllegalArgumentException("Video clip is too large for inline upload. Use a shorter clip or paste a link."))
            }

            val resolvedMediaType = when {
                cleanVideoBase64.isNotEmpty() -> FeedMediaType.VIDEO
                cleanBase64.isNotEmpty() -> FeedMediaType.IMAGE
                mediaType != FeedMediaType.NONE && cleanUrl.isNotEmpty() -> mediaType
                else -> FeedMediaType.NONE
            }

            val resolvedAuthorRole = when {
                isCurrentUserAdmin() -> MemberRole.ADMIN.name
                authorRole == MemberRole.ADMIN -> MemberRole.MEMBER.name
                else -> authorRole.name
            }

            val docRef = db.collection("feedPosts").document()
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to authorName.trim().take(80).ifEmpty { "Community Member" },
                "authorRole" to resolvedAuthorRole,
                "category" to category.name,
                "title" to title.trim().take(120).ifEmpty { null },
                "content" to cleanContent,
                "mediaType" to resolvedMediaType.name,
                "mediaUrl" to cleanUrl.ifEmpty { null },
                "imageBase64" to cleanBase64.ifEmpty { null },
                "videoBase64" to cleanVideoBase64.ifEmpty { null },
                "likeCount" to 0L,
                "commentCount" to 0L,
                "shareCount" to 0L,
                "visibility" to "PUBLIC",
                "dateLabel" to todayLabel(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFeedPost(
        postId: String,
        title: String,
        content: String,
        category: FeedCategory,
        mediaType: FeedMediaType,
        mediaUrl: String,
        imageBase64: String,
        videoBase64: String
    ): Result<Unit> {
        val path = "feedPosts/$postId"
        return try {
            requireUserId()
            val cleanContent = content.trim()
            require(cleanContent.length in 5..2000) { "Post content must be 5–2000 characters." }

            val cleanUrl = mediaUrl.trim().take(600)
            val cleanImageBase64 = imageBase64.trim()
            val cleanVideoBase64 = videoBase64.trim()
            if (cleanImageBase64.length > 200_000) {
                return Result.failure(IllegalArgumentException("Image is too large. Please pick a smaller photo."))
            }
            if (cleanVideoBase64.length > 480_000) {
                return Result.failure(IllegalArgumentException("Video clip is too large for inline upload. Use a shorter clip or paste a link."))
            }

            val resolvedMediaType = when {
                cleanVideoBase64.isNotEmpty() -> FeedMediaType.VIDEO
                cleanImageBase64.isNotEmpty() -> FeedMediaType.IMAGE
                mediaType != FeedMediaType.NONE && cleanUrl.isNotEmpty() -> mediaType
                else -> FeedMediaType.NONE
            }

            val updates = mapOf<String, Any>(
                "title" to (title.trim().take(120).ifEmpty { null } ?: FieldValue.delete()),
                "content" to cleanContent,
                "category" to category.name,
                "mediaType" to resolvedMediaType.name,
                "mediaUrl" to (cleanUrl.ifEmpty { null } ?: FieldValue.delete()),
                "imageBase64" to (cleanImageBase64.ifEmpty { null } ?: FieldValue.delete()),
                "videoBase64" to (cleanVideoBase64.ifEmpty { null } ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("feedPosts").document(postId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(
        postId: String,
        currentlyLiked: Boolean,
        actorName: String = "Community Member"
    ): Result<Unit> {
        val path = "feedPosts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("feedPosts").document(postId)
            val likeRef = postRef.collection("likes").document(uid)
            if (currentlyLiked) {
                likeRef.delete().await()
                postRef.update(
                    mapOf(
                        "likeCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                likeRef.set(
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                postRef.update(
                    mapOf(
                        "likeCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                runCatching {
                    val postSnap = postRef.get().await()
                    val authorId = postSnap.getString("authorId").orEmpty()
                    val postTitle = postSnap.getString("title").orEmpty()
                        .ifBlank { postSnap.getString("content").orEmpty().take(70) }
                    if (authorId.isNotBlank() && authorId != uid) {
                        val safeActor = actorName.trim().ifBlank { "Community Member" }.take(60)
                        createNotificationForUser(
                            targetUserId = authorId,
                            actorName = safeActor,
                            type = AppNotificationType.POST_LIKE,
                            title = "$safeActor liked your post",
                            body = postTitle.ifBlank { "Your Islamic Feed reminder received a new like." },
                            targetRefId = postId
                        )
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        postId: String,
        authorName: String,
        text: String,
        parentCommentId: String = "",
        replyToName: String = ""
    ): Result<Unit> {
        val path = "feedPosts/$postId/comments"
        return try {
            val uid = requireUserId()
            val clean = text.trim()
            require(clean.length in 1..600) { "Comment must be 1–600 characters." }

            val postRef = db.collection("feedPosts").document(postId)
            val commentRef = postRef.collection("comments").document()
            val safeAuthor = authorName.trim().take(80).ifEmpty { "Community Member" }
            val payload = mutableMapOf<String, Any>(
                "postId" to postId,
                "authorId" to uid,
                "authorName" to safeAuthor,
                "text" to clean,
                "likeCount" to 0L,
                "dateLabel" to todayLabel(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (parentCommentId.isNotBlank()) {
                payload["parentCommentId"] = parentCommentId.take(128)
            }
            if (replyToName.isNotBlank()) {
                payload["replyToName"] = replyToName.trim().take(80)
            }
            commentRef.set(payload).await()
            postRef.update(
                mapOf(
                    "commentCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            runCatching {
                val notified = mutableSetOf(uid)
                if (parentCommentId.isNotBlank()) {
                    val parentSnap = postRef.collection("comments").document(parentCommentId).get().await()
                    val parentAuthorId = parentSnap.getString("authorId").orEmpty()
                    if (parentAuthorId.isNotBlank() && notified.add(parentAuthorId)) {
                        createNotificationForUser(
                            targetUserId = parentAuthorId,
                            actorName = safeAuthor,
                            type = AppNotificationType.COMMENT_REPLY,
                            title = "$safeAuthor replied to your comment",
                            body = clean.take(160),
                            targetRefId = postId
                        )
                    }
                }
                val postSnap = postRef.get().await()
                val postAuthorId = postSnap.getString("authorId").orEmpty()
                if (postAuthorId.isNotBlank() && notified.add(postAuthorId)) {
                    val actionWord = if (parentCommentId.isNotBlank()) "replied on your post" else "commented on your post"
                    createNotificationForUser(
                        targetUserId = postAuthorId,
                        actorName = safeAuthor,
                        type = AppNotificationType.COMMENT_REPLY,
                        title = "$safeAuthor $actionWord",
                        body = clean.take(160),
                        targetRefId = postId
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeComment(
        postId: String,
        commentId: String,
        currentlyLiked: Boolean
    ): Result<Unit> {
        val path = "feedPosts/$postId/comments/$commentId"
        return try {
            val uid = requireUserId()
            val commentRef = db.collection("feedPosts").document(postId)
                .collection("comments").document(commentId)
            val likeRef = commentRef.collection("likes").document(uid)
            if (currentlyLiked) {
                likeRef.delete().await()
                commentRef.update("likeCount", FieldValue.increment(-1L)).await()
            } else {
                likeRef.set(
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                commentRef.update("likeCount", FieldValue.increment(1L)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        val path = "feedPosts/$postId/comments/$commentId"
        return try {
            requireUserId()
            val postRef = db.collection("feedPosts").document(postId)
            postRef.collection("comments").document(commentId).delete().await()
            runCatching {
                postRef.update(
                    mapOf(
                        "commentCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementShareCount(postId: String): Result<Unit> {
        val path = "feedPosts/$postId"
        return try {
            requireUserId()
            db.collection("feedPosts").document(postId)
                .update(
                    mapOf(
                        "shareCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFeedPost(postId: String): Result<Unit> {
        val path = "feedPosts/$postId"
        return try {
            requireUserId()
            db.collection("feedPosts").document(postId).delete().await()
            runCatching { localDao?.deleteCachedFeedPost(postId) }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Baitul Mal Campaigns ---

    fun observeCampaigns(): Flow<List<BaitulMalCampaign>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("campaigns")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BaitulMalCampaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "campaigns")
        )
    }

    suspend fun launchCampaign(
        title: String,
        description: String,
        fundType: FundType,
        goalAmount: Double,
        currency: String,
        deadlineLabel: String
    ): Result<Unit> {
        var path = "campaigns"
        return try {
            val uid = requireUserId()
            val goalCents = (goalAmount * 100.0).toLong()
            require(title.trim().length in 3..120) { "Campaign title must be 3–120 characters." }
            require(description.trim().length in 5..1000) { "Description must be 5–1000 characters." }
            require(goalCents in 100L..100000000000L) { "Please enter a valid goal amount." }

            val normalizedFund = when (fundType) {
                FundType.EDUCATION -> "COMMUNITY_CARE"
                else -> fundType.name
            }
            val safeCurrency = if (currency.equals("USD", ignoreCase = true)) "USD" else "XAF"

            val docRef = db.collection("campaigns").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "fundType" to normalizedFund,
                    "goalCents" to goalCents,
                    "raisedCents" to 0L,
                    "currency" to safeCurrency,
                    "status" to "ACTIVE",
                    "deadlineLabel" to deadlineLabel.trim().take(40).ifEmpty { "Ongoing" },
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCampaign(
        campaignId: String,
        title: String,
        description: String,
        goalAmount: Double,
        currency: String,
        deadlineLabel: String
    ): Result<Unit> {
        val path = "campaigns/$campaignId"
        return try {
            requireUserId()
            val goalCents = (goalAmount * 100.0).toLong()
            require(title.trim().length in 3..120) { "Campaign title must be 3–120 characters." }
            require(description.trim().length in 5..1000) { "Description must be 5–1000 characters." }
            require(goalCents in 100L..100000000000L) { "Please enter a valid goal amount." }
            val safeCurrency = if (currency.equals("USD", ignoreCase = true)) "USD" else "XAF"
            db.collection("campaigns").document(campaignId).update(
                mapOf(
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "goalCents" to goalCents,
                    "currency" to safeCurrency,
                    "deadlineLabel" to deadlineLabel.trim().take(40).ifEmpty { "Ongoing" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setCampaignStatus(campaignId: String, status: String): Result<Unit> {
        val path = "campaigns/$campaignId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "CLOSED", "ARCHIVED" -> status
                else -> "ACTIVE"
            }
            db.collection("campaigns").document(campaignId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCampaign(campaignId: String): Result<Unit> {
        val path = "campaigns/$campaignId"
        return try {
            requireUserId()
            db.collection("campaigns").document(campaignId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Community Post Reporting & Moderation ---

    suspend fun reportFeedPost(
        post: FeedPost,
        reporterName: String,
        reason: PostReportReason,
        details: String
    ): Result<Unit> {
        var path = "postReports"
        return try {
            val uid = requireUserId()
            val reportId = "${post.id}_${uid}".take(120)
            val docRef = db.collection("postReports").document(reportId)
            path = docRef.path
            val excerpt = listOf(post.title, post.content)
                .filter { it.isNotBlank() }
                .joinToString(" — ")
                .take(280)
            docRef.set(
                mapOf(
                    "postId" to post.id,
                    "postAuthorName" to post.authorName.trim().take(80),
                    "postExcerpt" to excerpt,
                    "reporterId" to uid,
                    "reporterName" to reporterName.trim().take(80).ifEmpty { "Community Member" },
                    "reason" to reason.name,
                    "details" to details.trim().take(500),
                    "status" to "OPEN",
                    "dateLabel" to todayLabel(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observePostReportsForAdmin(): Flow<List<PostReport>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("postReports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PostReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<PostReport> {
                                when (it.status) {
                                    "OPEN" -> 0
                                    "RESOLVED" -> 1
                                    else -> 2
                                }
                            }.thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .logAndRethrow(uid, OperationType.LIST, "postReports")
        )
    }

    suspend fun resolvePostReport(
        report: PostReport,
        newStatus: String,
        resolutionNote: String,
        removePost: Boolean
    ): Result<Unit> {
        val path = "postReports/${report.id}"
        return try {
            val uid = requireUserId()
            val safeStatus = when (newStatus) {
                "RESOLVED", "DISMISSED" -> newStatus
                else -> "OPEN"
            }
            val reportRef = db.collection("postReports").document(report.id)
            val updates = mapOf(
                "status" to safeStatus,
                "resolutionNote" to resolutionNote.trim().take(300),
                "reviewedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (removePost && report.postId.isNotBlank()) {
                val postRef = db.collection("feedPosts").document(report.postId)
                db.runBatch { batch ->
                    batch.delete(postRef)
                    batch.update(reportRef, updates)
                }.await()
            } else {
                reportRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePostReport(reportId: String): Result<Unit> {
        val path = "postReports/$reportId"
        return try {
            requireUserId()
            require(reportId.isNotBlank()) { "Invalid report ID." }
            db.collection("postReports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Payment Settings (Admin-configured Accounts & USSD Instructions) ---

    fun observePaymentSettings(): Flow<PaymentSettings> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("settings").document("paymentConfig")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PaymentSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PaymentSettings()
                    } else {
                        PaymentSettings()
                    }
                }
                .logAndRethrow(uid, OperationType.GET, "settings/paymentConfig")
        )
    }

    suspend fun savePaymentSettings(settings: PaymentSettings): Result<Unit> {
        val path = "settings/paymentConfig"
        return try {
            val uid = requireUserId()
            val safeCurrency = if (settings.currencyCode.equals("USD", ignoreCase = true)) "USD" else "XAF"
            val safeNisab = settings.nisabAmount.coerceIn(100L, 1_000_000_000L)
            val payload = mapOf<String, Any?>(
                "currencyCode" to safeCurrency,
                "mtnMomoName" to settings.mtnMomoName.trim().take(80).ifEmpty { null },
                "mtnMomoNumber" to settings.mtnMomoNumber.trim().take(40).ifEmpty { null },
                "mtnUssdCode" to settings.mtnUssdCode.trim().take(60).ifEmpty { null },
                "orangeMoneyName" to settings.orangeMoneyName.trim().take(80).ifEmpty { null },
                "orangeMoneyNumber" to settings.orangeMoneyNumber.trim().take(40).ifEmpty { null },
                "orangeUssdCode" to settings.orangeUssdCode.trim().take(60).ifEmpty { null },
                "bankName" to settings.bankName.trim().take(80).ifEmpty { null },
                "bankAccountName" to settings.bankAccountName.trim().take(80).ifEmpty { null },
                "bankAccountNumber" to settings.bankAccountNumber.trim().take(80).ifEmpty { null },
                "bankNotes" to settings.bankNotes.trim().take(300).ifEmpty { null },
                "instructions" to settings.instructions.trim().take(600).ifEmpty { null },
                "nisabAmount" to safeNisab,
                "nisabStandard" to when (settings.nisabStandard) {
                    "GOLD", "SILVER" -> settings.nisabStandard
                    else -> "MANUAL"
                },
                "nisabUpdatedLabel" to settings.nisabUpdatedLabel.trim().take(60).ifEmpty { todayLabel() },
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("settings").document("paymentConfig").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Existing Mosque Streams ---

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logAndRethrow(uid, OperationType.LIST, "announcements")
        )
    }

    fun observeEvents(): Flow<List<MosqueEvent>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("events")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MosqueEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "events")
        )
    }

    fun observePrograms(): Flow<List<LearningProgram>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("programs")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LearningProgram::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.title }
                }
                .logAndRethrow(uid, OperationType.LIST, "programs")
        )
    }

    fun observeInitiatives(): Flow<List<CommunityInitiative>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("initiatives")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityInitiative::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.title }
                }
                .logAndRethrow(uid, OperationType.LIST, "initiatives")
        )
    }

    fun observeInternalNotices(role: MemberRole = currentMemberRole): Flow<List<InternalNotice>> = flow {
        val uid = requireUserId()
        val effectiveRole = if (isCurrentUserAdmin()) MemberRole.ADMIN else role
        val query = when {
            effectiveRole == MemberRole.ADMIN -> db.collection("internalNotices")
            effectiveRole.canAccessLeadershipNotices -> db.collection("internalNotices")
                .whereIn("audience", listOf("ALL_MEMBERS", "VOLUNTEERS", "LEADERSHIP"))
            effectiveRole.canAccessVolunteerNotices -> db.collection("internalNotices")
                .whereIn("audience", listOf("ALL_MEMBERS", "VOLUNTEERS"))
            else -> db.collection("internalNotices").whereEqualTo("audience", "ALL_MEMBERS")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(InternalNotice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "internalNotices")
        )
    }

    fun observeFinancialReports(): Flow<List<FinancialReport>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("financialReports")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FinancialReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "financialReports")
        )
    }

    fun observeMyProfile(): Flow<MemberProfile?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(MemberProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(uid, OperationType.GET, "users/$uid")
        )
    }

    fun observeMyPrivateInfo(): Flow<MemberPrivateInfo?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("private").document("profile")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(MemberPrivateInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(uid, OperationType.GET, "users/$uid/private/profile")
        )
    }

    fun observeAllMembersForAdmin(): Flow<List<MemberProfile>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MemberProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName }
                }
                .logAndRethrow(uid, OperationType.LIST, "users")
        )
    }

    fun observeMyEnrollments(): Flow<List<Enrollment>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("enrollments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/enrollments")
        )
    }

    fun observeMyAttendance(): Flow<List<AttendanceRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("attendance")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/attendance")
        )
    }

    fun observeMyRsvps(): Flow<List<EventRsvp>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("rsvps")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EventRsvp::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/rsvps")
        )
    }

    fun observeMyServiceRequests(): Flow<List<ServiceRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("serviceRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/serviceRequests")
        )
    }

    fun observeMyDonations(): Flow<List<DonationRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("donations")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DonationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "donations")
        )
    }

    // --- Mutations ---

    suspend fun saveMemberProfile(
        displayName: String,
        householdSize: Long,
        skills: String,
        committee: String,
        email: String,
        phone: String,
        address: String,
        emergencyContact: String,
        existingProfile: MemberProfile?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val trimmedName = displayName.trim()
            require(trimmedName.length in 2..80) { "Name must be between 2 and 80 characters." }
            require(householdSize in 1..30) { "Household size must be between 1 and 30." }

            val docRef = db.collection("users").document(uid)
            path = docRef.path
            if (existingProfile == null) {
                val role = if (isCurrentUserAdmin()) "ADMIN" else "MEMBER"
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to trimmedName,
                    "role" to role,
                    "householdSize" to householdSize,
                    "skills" to skills.trim().take(200).ifEmpty { null },
                    "committee" to committee.trim().take(80).ifEmpty { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to trimmedName,
                        "householdSize" to householdSize,
                        "skills" to skills.trim().take(200),
                        "committee" to committee.trim().take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val privateRef = docRef.collection("private").document("profile")
            path = privateRef.path
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "email" to email.trim().take(160).ifEmpty { null },
                    "phone" to phone.trim().take(40).ifEmpty { null },
                    "address" to address.trim().take(240).ifEmpty { null },
                    "emergencyContact" to emergencyContact.trim().take(120).ifEmpty { null },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                privateRef.set(privatePayload).await()
            } else {
                privateRef.update(
                    mapOf(
                        "email" to email.trim().take(160),
                        "phone" to phone.trim().take(40),
                        "address" to address.trim().take(240),
                        "emergencyContact" to emergencyContact.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureMyProfileExists(defaultName: String, email: String, isAdmin: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        val docRef = db.collection("users").document(uid)
        val snap = runCatching { docRef.get().await() }.getOrNull()
        if (snap == null || !snap.exists()) {
            val role = if (isAdmin || isVerifiedAdminEmail(email, true)) "ADMIN" else "MEMBER"
            val payload = mapOf(
                "userId" to uid,
                "displayName" to defaultName.trim().take(80).ifEmpty { "Community Member" },
                "role" to role,
                "householdSize" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching { docRef.set(payload).await() }
        }
    }

    suspend fun updateMemberRole(targetUserId: String, newRole: MemberRole): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "Member ID is required." }
            db.collection("users").document(targetUserId)
                .set(
                    mapOf(
                        "role" to newRole.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
            if (newRole == MemberRole.ADMIN) {
                db.collection("admins").document(targetUserId)
                    .set(
                        mapOf(
                            "uid" to targetUserId,
                            "title" to "Mosque Admin",
                            "createdAt" to FieldValue.serverTimestamp()
                        ),
                        com.google.firebase.firestore.SetOptions.merge()
                    ).await()
            } else {
                runCatching {
                    db.collection("admins").document(targetUserId).delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(
        title: String,
        body: String,
        category: AnnouncementCategory,
        pinned: Boolean,
        authorName: String
    ): Result<Unit> {
        var path = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 3..120) { "Title must be 3–120 characters." }
            require(cleanBody.length in 5..1500) { "Message must be 5–1500 characters." }

            val docRef = db.collection("announcements").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category.name,
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifEmpty { "Ameer / Admin" },
                    "pinned" to pinned,
                    "visibility" to "PUBLIC",
                    "dateLabel" to todayLabel(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAnnouncement(
        announcementId: String,
        title: String,
        body: String,
        category: AnnouncementCategory,
        pinned: Boolean
    ): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 3..120) { "Title must be 3–120 characters." }
            require(cleanBody.length in 5..1500) { "Message must be 5–1500 characters." }
            db.collection("announcements").document(announcementId).update(
                mapOf(
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category.name,
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAnnouncementPinned(announcementId: String, pinned: Boolean): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAnnouncementStatus(announcementId: String, status: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            val safeStatus = if (status == "ARCHIVED") "ARCHIVED" else "ACTIVE"
            db.collection("announcements").document(announcementId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createEvent(
        title: String,
        description: String,
        dateLabel: String,
        timeLabel: String,
        location: String,
        category: EventCategory,
        capacity: Long
    ): Result<Unit> {
        var path = "events"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(description.trim().length in 5..1200) { "Description must be 5–1200 characters." }
            require(capacity in 1..5000) { "Capacity must be 1–5000." }

            val docRef = db.collection("events").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "dateLabel" to dateLabel.trim().take(40).ifEmpty { todayLabel() },
                    "timeLabel" to timeLabel.trim().take(40).ifEmpty { "After Maghrib" },
                    "location" to location.trim().take(120).ifEmpty { "Main Prayer Hall" },
                    "category" to category.name,
                    "capacity" to capacity,
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateEvent(
        eventId: String,
        title: String,
        description: String,
        dateLabel: String,
        timeLabel: String,
        location: String,
        category: EventCategory,
        capacity: Long
    ): Result<Unit> {
        val path = "events/$eventId"
        return try {
            requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(description.trim().length in 5..1200) { "Description must be 5–1200 characters." }
            require(capacity in 1..5000) { "Capacity must be 1–5000." }
            db.collection("events").document(eventId).update(
                mapOf(
                    "title" to title.trim(),
                    "description" to description.trim(),
                    "dateLabel" to dateLabel.trim().take(40).ifEmpty { todayLabel() },
                    "timeLabel" to timeLabel.trim().take(40).ifEmpty { "After Maghrib" },
                    "location" to location.trim().take(120).ifEmpty { "Main Prayer Hall" },
                    "category" to category.name,
                    "capacity" to capacity,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setEventStatus(eventId: String, status: String): Result<Unit> {
        val path = "events/$eventId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "CLOSED", "ARCHIVED" -> status
                else -> "ACTIVE"
            }
            db.collection("events").document(eventId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        val path = "events/$eventId"
        return try {
            requireUserId()
            db.collection("events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createProgram(
        title: String,
        instructor: String,
        summary: String,
        schedule: String,
        track: LearningTrack,
        level: LearningLevel,
        totalLessons: Long
    ): Result<Unit> {
        var path = "programs"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(instructor.trim().length in 2..80) { "Instructor name is required." }
            require(summary.trim().length in 5..1000) { "Summary must be 5–1000 characters." }
            require(totalLessons in 1..200) { "Lessons must be between 1 and 200." }

            val docRef = db.collection("programs").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "instructor" to instructor.trim(),
                    "summary" to summary.trim(),
                    "schedule" to schedule.trim().take(100).ifEmpty { "Saturdays · 10:00 AM" },
                    "track" to track.name,
                    "level" to level.name,
                    "totalLessons" to totalLessons,
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProgram(
        programId: String,
        title: String,
        instructor: String,
        summary: String,
        schedule: String,
        track: LearningTrack,
        level: LearningLevel,
        totalLessons: Long
    ): Result<Unit> {
        val path = "programs/$programId"
        return try {
            requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(instructor.trim().length in 2..80) { "Instructor name is required." }
            require(summary.trim().length in 5..1000) { "Summary must be 5–1000 characters." }
            require(totalLessons in 1..200) { "Lessons must be between 1 and 200." }
            db.collection("programs").document(programId).update(
                mapOf(
                    "title" to title.trim(),
                    "instructor" to instructor.trim(),
                    "summary" to summary.trim(),
                    "schedule" to schedule.trim().take(100).ifEmpty { "Saturdays · 10:00 AM" },
                    "track" to track.name,
                    "level" to level.name,
                    "totalLessons" to totalLessons,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setProgramStatus(programId: String, status: String): Result<Unit> {
        val path = "programs/$programId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "CLOSED", "ARCHIVED" -> status
                else -> "ACTIVE"
            }
            db.collection("programs").document(programId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProgram(programId: String): Result<Unit> {
        val path = "programs/$programId"
        return try {
            requireUserId()
            db.collection("programs").document(programId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun enrollInProgram(program: LearningProgram): Result<Unit> {
        var path = "users/enrollments"
        return try {
            val uid = requireUserId()
            val docId = program.id.ifBlank { return Result.failure(IllegalArgumentException("Invalid program.")) }
            val docRef = db.collection("users").document(uid).collection("enrollments").document(docId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "programId" to docId,
                    "programTitle" to program.title.take(120),
                    "completedLessons" to 0L,
                    "totalLessons" to program.totalLessons.coerceIn(1L, 200L),
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceEnrollment(enrollment: Enrollment): Result<Unit> {
        var path = "users/enrollments"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("enrollments").document(enrollment.id)
            path = docRef.path
            val next = (enrollment.completedLessons + 1L).coerceAtMost(enrollment.totalLessons)
            val newStatus = if (next >= enrollment.totalLessons) "COMPLETED" else "ACTIVE"
            docRef.update(
                mapOf(
                    "completedLessons" to next,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createInitiative(
        title: String,
        summary: String,
        category: InitiativeCategory,
        schedule: String,
        coordinator: String,
        spotsAvailable: Long
    ): Result<Unit> {
        var path = "initiatives"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(summary.trim().length in 5..1000) { "Summary must be 5–1000 characters." }
            require(spotsAvailable in 0..2000) { "Spots must be 0–2000." }

            val docRef = db.collection("initiatives").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "summary" to summary.trim(),
                    "category" to category.name,
                    "schedule" to schedule.trim().take(100).ifEmpty { "Sundays 1:00 PM" },
                    "coordinator" to coordinator.trim().take(80).ifEmpty { "Baitul Mal Team" },
                    "spotsAvailable" to spotsAvailable,
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRsvp(targetId: String, targetTitle: String, kind: String, currentlyJoined: Boolean): Result<Unit> {
        var path = "users/rsvps"
        return try {
            val uid = requireUserId()
            val safeId = targetId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid).collection("rsvps").document(safeId)
            path = docRef.path
            if (currentlyJoined) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to safeId,
                        "targetTitle" to targetTitle.trim().take(120),
                        "kind" to kind,
                        "attendees" to 1L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitServiceRequest(
        category: ServiceRequestCategory,
        subject: String,
        details: String
    ): Result<Unit> {
        var path = "users/serviceRequests"
        return try {
            val uid = requireUserId()
            require(subject.trim().length in 3..120) { "Subject must be 3–120 characters." }
            require(details.trim().length in 10..1500) { "Please provide at least 10 characters of detail." }

            val docRef = db.collection("users").document(uid).collection("serviceRequests").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "category" to category.name,
                    "subject" to subject.trim(),
                    "details" to details.trim(),
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logAttendance(
        activityTitle: String,
        category: AttendanceCategory,
        notes: String
    ): Result<Unit> {
        var path = "users/attendance"
        return try {
            val uid = requireUserId()
            require(activityTitle.trim().length in 3..120) { "Activity title must be 3–120 characters." }

            val docRef = db.collection("users").document(uid).collection("attendance").document()
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "activityTitle" to activityTitle.trim(),
                "category" to category.name,
                "dateLabel" to todayLabel(),
                "notes" to notes.trim().take(300).ifEmpty { null },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAttendance(attendanceId: String): Result<Unit> {
        var path = "users/attendance/$attendanceId"
        return try {
            val uid = requireUserId()
            require(attendanceId.isNotBlank()) { "Invalid attendance ID." }
            val docRef = db.collection("users").document(uid)
                .collection("attendance").document(attendanceId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun postInternalNotice(
        title: String,
        body: String,
        audience: NoticeAudience,
        authorName: String
    ): Result<Unit> {
        var path = "internalNotices"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(body.trim().length in 5..1500) { "Notice body must be 5–1500 characters." }

            val docRef = db.collection("internalNotices").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim(),
                    "body" to body.trim(),
                    "audience" to audience.name,
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(80).ifEmpty { "Leadership" },
                    "dateLabel" to todayLabel(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteInternalNotice(noticeId: String): Result<Unit> {
        val path = "internalNotices/$noticeId"
        return try {
            requireUserId()
            require(noticeId.isNotBlank()) { "Invalid notice ID." }
            db.collection("internalNotices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordDonation(
        donorName: String,
        fundType: FundType,
        amount: Double,
        currency: String,
        paymentMethod: PaymentMethod,
        receiptMessage: String,
        transactionRef: String,
        note: String,
        campaignId: String? = null
    ): Result<Unit> {
        var path = "donations"
        return try {
            val uid = requireUserId()
            val amountCents = (amount * 100.0).toLong()
            val safeCurrency = if (currency.equals("USD", ignoreCase = true)) "USD" else "XAF"
            require(donorName.trim().length in 2..80) { "Please enter a donor name (2–80 characters)." }
            require(amountCents in 100L..100000000000L) { "Please enter a valid contribution amount." }

            val cleanReceipt = receiptMessage.trim().take(1000)
            require(cleanReceipt.length >= 6) { "Please paste your USSD/SMS payment receipt message for verification." }

            val docRef = db.collection("donations").document()
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "donorName" to donorName.trim(),
                "fundType" to fundType.name,
                "amountCents" to amountCents,
                "currency" to safeCurrency,
                "paymentMethod" to paymentMethod.name,
                "receiptMessage" to cleanReceipt,
                "transactionRef" to transactionRef.trim().take(120).ifEmpty { null },
                "note" to note.trim().take(300).ifEmpty { null },
                "campaignId" to campaignId?.takeIf { it.isNotBlank() }?.take(128),
                "status" to "PENDING_REVIEW",
                "dateLabel" to todayLabel(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyDonation(
        donation: DonationRecord,
        reviewNote: String
    ): Result<Unit> {
        var path = "donations/${donation.id}"
        return try {
            val reviewerUid = requireUserId()
            val donationRef = db.collection("donations").document(donation.id)
            donationRef.update(
                mapOf(
                    "status" to "VERIFIED",
                    "reviewNote" to reviewNote.trim().take(400).ifEmpty { "Payment verified. JazakAllah Khair!" },
                    "reviewedBy" to reviewerUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Credit linked Baitul Mal campaign only once verified (avoid double-counting already verified records)
            if (donation.campaignId.isNotBlank() && donation.status != "VERIFIED") {
                path = "campaigns/${donation.campaignId}"
                runCatching {
                    db.collection("campaigns").document(donation.campaignId)
                        .update(
                            mapOf(
                                "raisedCents" to FieldValue.increment(donation.amountCents),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            val finalNote = reviewNote.trim().take(400).ifEmpty { "Payment verified. JazakAllah Khair!" }
            if (donation.userId.isNotBlank()) {
                runCatching {
                    createNotificationForUser(
                        targetUserId = donation.userId,
                        actorName = "Baitul Mal",
                        type = AppNotificationType.DONATION_STATUS,
                        title = "Donation Verified · JazakAllah Khair",
                        body = finalNote,
                        targetRefId = donation.id
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectDonation(
        donation: DonationRecord,
        reviewNote: String
    ): Result<Unit> {
        val path = "donations/${donation.id}"
        return try {
            val reviewerUid = requireUserId()
            val finalNote = reviewNote.trim().take(400)
                .ifEmpty { "Receipt could not be verified. Please double-check the SMS message or contact Baitul Mal." }
            db.collection("donations").document(donation.id)
                .update(
                    mapOf(
                        "status" to "REJECTED",
                        "reviewNote" to finalNote,
                        "reviewedBy" to reviewerUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            if (donation.userId.isNotBlank()) {
                runCatching {
                    createNotificationForUser(
                        targetUserId = donation.userId,
                        actorName = "Baitul Mal",
                        type = AppNotificationType.DONATION_STATUS,
                        title = "Receipt Review Update",
                        body = finalNote,
                        targetRefId = donation.id
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDonation(donationId: String): Result<Unit> {
        val path = "donations/$donationId"
        return try {
            requireUserId()
            require(donationId.isNotBlank()) { "Invalid donation ID." }
            db.collection("donations").document(donationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishFinancialReport(
        periodLabel: String,
        incomeAmount: Double,
        expenseAmount: Double,
        zakatAmount: Double,
        currency: String,
        summary: String
    ): Result<Unit> {
        var path = "financialReports"
        return try {
            val uid = requireUserId()
            require(periodLabel.trim().length in 3..60) { "Period label must be 3–60 characters." }
            require(summary.trim().length in 5..1000) { "Summary must be 5–1000 characters." }
            val safeCurrency = if (currency.equals("USD", ignoreCase = true)) "USD" else "XAF"

            val docRef = db.collection("financialReports").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "periodLabel" to periodLabel.trim(),
                    "incomeCents" to (incomeAmount * 100.0).toLong().coerceAtLeast(0L),
                    "expenseCents" to (expenseAmount * 100.0).toLong().coerceAtLeast(0L),
                    "zakatDistributedCents" to (zakatAmount * 100.0).toLong().coerceAtLeast(0L),
                    "currency" to safeCurrency,
                    "summary" to summary.trim(),
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Real-Time Academy & Qur'an Sync ---

    fun observeAcademyQuestions(): Flow<List<AcademyQuestion>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("academyQuestions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AcademyQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "academyQuestions")
        )
    }

    suspend fun createAcademyQuestion(
        topic: AcademyTopic,
        questionType: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        reference: String
    ): Result<Unit> {
        var path = "academyQuestions"
        return try {
            val uid = requireUserId()
            require(prompt.trim().length in 8..1000) { "Question prompt must be 8–1000 characters." }
            val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
            require(cleanOptions.size in 2..4) { "Provide 2 to 4 answer options." }
            require(correctIndex in cleanOptions.indices) { "Select a valid correct answer." }

            val docRef = db.collection("academyQuestions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "topic" to topic.name,
                    "questionType" to if (questionType == "SCENARIO") "SCENARIO" else "MCQ",
                    "prompt" to prompt.trim(),
                    "options" to cleanOptions,
                    "correctIndex" to correctIndex.toLong(),
                    "explanation" to explanation.trim().take(1000).ifEmpty { "Verified by Masjidul Umar Academy." },
                    "reference" to reference.trim().take(120).ifEmpty { "Islamic Studies" },
                    "difficulty" to "INTERMEDIATE",
                    "visibility" to "PUBLIC",
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAcademyQuestion(
        questionId: String,
        topic: AcademyTopic,
        questionType: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        reference: String
    ): Result<Unit> {
        val path = "academyQuestions/$questionId"
        return try {
            requireUserId()
            require(prompt.trim().length in 8..1000) { "Question prompt must be 8–1000 characters." }
            val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
            require(cleanOptions.size in 2..4) { "Provide 2 to 4 answer options." }
            require(correctIndex in cleanOptions.indices) { "Select a valid correct answer." }
            db.collection("academyQuestions").document(questionId).update(
                mapOf(
                    "topic" to topic.name,
                    "questionType" to if (questionType == "SCENARIO") "SCENARIO" else "MCQ",
                    "prompt" to prompt.trim(),
                    "options" to cleanOptions,
                    "correctIndex" to correctIndex.toLong(),
                    "explanation" to explanation.trim().take(1000).ifEmpty { "Verified by Masjidul Umar Academy." },
                    "reference" to reference.trim().take(120).ifEmpty { "Islamic Studies" }
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAcademyQuestionStatus(questionId: String, status: String): Result<Unit> {
        val path = "academyQuestions/$questionId"
        return try {
            requireUserId()
            val safeStatus = if (status == "ARCHIVED") "ARCHIVED" else "ACTIVE"
            db.collection("academyQuestions").document(questionId).update(
                mapOf("status" to safeStatus)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAcademyQuestion(questionId: String): Result<Unit> {
        val path = "academyQuestions/$questionId"
        return try {
            requireUserId()
            db.collection("academyQuestions").document(questionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMyAcademyProgress(): Flow<List<AcademyProgress>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("academyProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AcademyProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/academyProgress")
        )
    }

    suspend fun recordAcademyAnswer(topic: AcademyTopic, isCorrect: Boolean): Result<Unit> {
        var path = "users/academyProgress"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("academyProgress").document(topic.name)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "topic" to topic.name,
                        "answeredCount" to 1L,
                        "correctCount" to if (isCorrect) 1L else 0L,
                        "xp" to if (isCorrect) 25L else 5L,
                        "lastSurahNumber" to 1L,
                        "lastAyahNumber" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "answeredCount" to FieldValue.increment(1L),
                        "correctCount" to FieldValue.increment(if (isCorrect) 1L else 0L),
                        "xp" to FieldValue.increment(if (isCorrect) 25L else 5L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeMyQuranBookmark(): Flow<QuranBookmark?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("quranBookmarks").document("current")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(QuranBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(uid, OperationType.GET, "users/$uid/quranBookmarks/current")
        )
    }

    fun observeAllQuranBookmarks(): Flow<List<QuranBookmark>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("quranBookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuranBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/quranBookmarks")
        )
    }

    suspend fun saveQuranBookmark(surahNumber: Int, surahName: String, ayahNumber: Int): Result<Unit> =
        saveAyahBookmark(surahNumber, surahName, ayahNumber, note = "", excerpt = "")

    suspend fun saveAyahBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        note: String,
        excerpt: String
    ): Result<Unit> {
        var path = "users/quranBookmarks"
        return try {
            val uid = requireUserId()
            val safeSurah = surahNumber.toLong().coerceIn(1L, 114L)
            val safeAyah = ayahNumber.toLong().coerceIn(1L, 286L)
            val safeName = surahName.trim().take(80).ifEmpty { "Surah $safeSurah" }
            val safeNote = note.trim().take(300)
            val safeExcerpt = excerpt.trim().take(240)
            val col = db.collection("users").document(uid).collection("quranBookmarks")
            val bookmarkDoc = col.document("s${safeSurah}_a${safeAyah}")
            val currentDoc = col.document("current")
            path = bookmarkDoc.path

            val payload = mapOf(
                "userId" to uid,
                "surahNumber" to safeSurah,
                "surahName" to safeName,
                "ayahNumber" to safeAyah,
                "note" to safeNote,
                "excerpt" to safeExcerpt,
                "updatedLabel" to todayLabel(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.runBatch { batch ->
                batch.set(bookmarkDoc, payload)
                batch.set(currentDoc, payload)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLastReadBookmark(surahNumber: Int, surahName: String, ayahNumber: Int): Result<Unit> {
        var path = "users/quranBookmarks/current"
        return try {
            val uid = requireUserId()
            val safeSurah = surahNumber.toLong().coerceIn(1L, 114L)
            val safeAyah = ayahNumber.toLong().coerceIn(1L, 286L)
            val safeName = surahName.trim().take(80).ifEmpty { "Surah $safeSurah" }
            val currentDoc = db.collection("users").document(uid)
                .collection("quranBookmarks").document("current")
            path = currentDoc.path
            currentDoc.set(
                mapOf(
                    "userId" to uid,
                    "surahNumber" to safeSurah,
                    "surahName" to safeName,
                    "ayahNumber" to safeAyah,
                    "updatedLabel" to todayLabel(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeQuranBookmark(bookmarkId: String): Result<Unit> {
        var path = "users/quranBookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("quranBookmarks").document(bookmarkId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Real-Time Admin Command Dashboard ---

    fun observeAllDonationsForAdmin(): Flow<List<DonationRecord>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin() && !currentMemberRole.canReviewFinance) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("donations")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DonationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<DonationRecord> {
                                when (it.status) {
                                    "PENDING_REVIEW" -> 0
                                    "RECORDED" -> 1
                                    "VERIFIED" -> 2
                                    else -> 3
                                }
                            }.thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .logAndRethrow(uid, OperationType.LIST, "donations")
        )
    }

    fun observeAllServiceRequestsForAdmin(): Flow<List<ServiceRequest>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collectionGroup("serviceRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "serviceRequests (group)")
        )
    }

    suspend fun updateServiceRequestStatus(
        targetUserId: String,
        requestId: String,
        newStatus: String
    ): Result<Unit> {
        val path = "users/$targetUserId/serviceRequests/$requestId"
        return try {
            requireUserId()
            require(newStatus in setOf("SUBMITTED", "IN_REVIEW", "RESOLVED")) { "Invalid status." }
            db.collection("users").document(targetUserId)
                .collection("serviceRequests").document(requestId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteServiceRequest(targetUserId: String, requestId: String): Result<Unit> {
        var path = "users/$targetUserId/serviceRequests/$requestId"
        return try {
            val currentUid = requireUserId()
            val ownerUid = targetUserId.ifBlank { currentUid }
            require(requestId.isNotBlank()) { "Invalid request ID." }
            val docRef = db.collection("users").document(ownerUid)
                .collection("serviceRequests").document(requestId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Account Approval Workflow ---

    fun observeIsApprovedAdmin(): Flow<Boolean> = flow {
        val uid = requireUserId()
        if (isVerifiedAdminEmail(auth.currentUser?.email, auth.currentUser?.isEmailVerified == true)) {
            hasApprovedAdminRecord = true
            emit(true)
            return@flow
        }
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snap ->
                    val exists = snap.exists()
                    hasApprovedAdminRecord = exists
                    exists
                }
                .logAndRethrow(uid, OperationType.GET, "admins/$uid")
        )
    }

    fun observeMyAdminRequest(): Flow<AdminAccessRequest?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("adminRequests").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AdminAccessRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(uid, OperationType.GET, "adminRequests/$uid")
        )
    }

    fun observeAllAdminRequestsForAdmin(): Flow<List<AdminAccessRequest>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("adminRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminAccessRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<AdminAccessRequest> {
                                when (it.status) {
                                    "PENDING" -> 0
                                    "APPROVED" -> 1
                                    else -> 2
                                }
                            }.thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .logAndRethrow(uid, OperationType.LIST, "adminRequests")
        )
    }

    suspend fun submitAdminAccessRequest(
        displayName: String,
        requestedTitle: String,
        note: String
    ): Result<Unit> {
        var path = "adminRequests"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email?.trim().orEmpty()
            val cleanName = displayName.trim().take(80)
            val cleanTitle = requestedTitle.trim().take(80)
            val cleanNote = note.trim().take(500)
            require(cleanName.length >= 2) { "Please enter your full name." }
            require(cleanTitle.length >= 2) { "Please select or enter a leadership role." }
            require(email.length >= 3) { "A valid Google account email is required." }

            val docRef = db.collection("adminRequests").document(uid)
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "uid" to uid,
                "displayName" to cleanName,
                "email" to email,
                "requestedTitle" to cleanTitle,
                "note" to cleanNote.ifEmpty { null },
                "status" to "PENDING",
                "dateLabel" to todayLabel(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveAdminRequest(
        request: AdminAccessRequest,
        message: String = "Assalamu Alaikum! Your Masjidul Umar Admin account has been approved. You can now access all administrative tools."
    ): Result<Unit> {
        var path = "admins/${request.uid}"
        return try {
            val reviewerUid = requireUserId()
            val targetUid = request.uid.ifBlank { return Result.failure(IllegalArgumentException("Invalid applicant UID.")) }
            val title = request.requestedTitle.trim().take(80).ifEmpty { "Mosque Admin" }

            // 1. Grant real Firestore admin privileges via /admins/{uid}
            db.collection("admins").document(targetUid)
                .set(
                    mapOf(
                        "uid" to targetUid,
                        "title" to title,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            // 2. Mark approval request APPROVED with message delivered in real time to applicant
            path = "adminRequests/$targetUid"
            db.collection("adminRequests").document(targetUid)
                .update(
                    mapOf(
                        "status" to "APPROVED",
                        "adminMessage" to message.trim().take(400),
                        "reviewedBy" to reviewerUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            // 3. Upgrade member profile role if profile already exists
            runCatching {
                val userRef = db.collection("users").document(targetUid)
                if (userRef.get().await().exists()) {
                    userRef.update(
                        mapOf(
                            "role" to MemberRole.ADMIN.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectAdminRequest(
        request: AdminAccessRequest,
        message: String = "Your admin access request was not approved at this time. Please contact mosque leadership for verification."
    ): Result<Unit> {
        val path = "adminRequests/${request.uid}"
        return try {
            val reviewerUid = requireUserId()
            val targetUid = request.uid.ifBlank { return Result.failure(IllegalArgumentException("Invalid applicant UID.")) }
            db.collection("adminRequests").document(targetUid)
                .update(
                    mapOf(
                        "status" to "REJECTED",
                        "adminMessage" to message.trim().take(400),
                        "reviewedBy" to reviewerUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminRequest(targetUid: String): Result<Unit> {
        val path = "adminRequests/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Invalid applicant UID." }
            db.collection("adminRequests").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FCM Push Token Registry ---

    suspend fun upsertFcmToken(
        deviceId: String,
        token: String,
        feedAlertsEnabled: Boolean,
        isAdmin: Boolean,
        role: MemberRole = currentMemberRole
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in to enable push alerts."))
        val safeDeviceId = deviceId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/fcmTokens/$safeDeviceId"
        return try {
            val effectiveAdminFlag = isAdmin && isCurrentUserAdmin()
            val effectiveRole = if (effectiveAdminFlag) MemberRole.ADMIN else role
            db.collection("users").document(uid)
                .collection("fcmTokens").document(safeDeviceId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "token" to token.take(1024),
                        "platform" to "ANDROID",
                        "feedAlertsEnabled" to feedAlertsEnabled,
                        "isAdmin" to effectiveAdminFlag,
                        "role" to effectiveRole.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFcmToken(deviceId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeDeviceId = deviceId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/fcmTokens/$safeDeviceId"
        return try {
            db.collection("users").document(uid)
                .collection("fcmTokens").document(safeDeviceId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun isCurrentUserStaffOrAdmin(): Boolean =
        isCurrentUserAdmin() || currentMemberRole == MemberRole.EDUCATOR

    // --- Khutbah / Lecture Audio Archive ---

    fun observeKhutbahs(): Flow<List<KhutbahRecording>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("khutbahs")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(KhutbahRecording::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "khutbahs")
        )
    }

    suspend fun createKhutbah(
        title: String,
        speaker: String,
        category: KhutbahCategory,
        summary: String,
        audioUrl: String,
        durationLabel: String,
        dateLabel: String
    ): Result<Unit> {
        var path = "khutbahs"
        return try {
            val uid = requireUserId()
            if (!isCurrentUserStaffOrAdmin()) {
                return Result.failure(SecurityException("Only Educators or Admins can publish recordings."))
            }
            val cleanUrl = audioUrl.trim()
            require(cleanUrl.startsWith("https://")) { "Audio URL must start with https://" }
            val docRef = db.collection("khutbahs").document()
            path = docRef.path
            val data = mutableMapOf<String, Any>(
                "title" to title.trim().take(160),
                "speaker" to speaker.trim().take(120),
                "category" to category.name,
                "audioUrl" to cleanUrl.take(1024),
                "dateLabel" to dateLabel.trim().ifBlank { todayLabel() }.take(60),
                "visibility" to "PUBLIC",
                "authorId" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (summary.isNotBlank()) data["summary"] = summary.trim().take(1500)
            if (durationLabel.isNotBlank()) data["durationLabel"] = durationLabel.trim().take(32)
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateKhutbah(
        khutbahId: String,
        title: String,
        speaker: String,
        category: KhutbahCategory,
        summary: String,
        audioUrl: String,
        durationLabel: String,
        dateLabel: String
    ): Result<Unit> {
        val path = "khutbahs/$khutbahId"
        return try {
            requireUserId()
            if (!isCurrentUserStaffOrAdmin()) {
                return Result.failure(SecurityException("Only Educators or Admins can edit recordings."))
            }
            val cleanUrl = audioUrl.trim()
            require(cleanUrl.startsWith("https://")) { "Audio URL must start with https://" }
            db.collection("khutbahs").document(khutbahId)
                .update(
                    mapOf(
                        "title" to title.trim().take(160),
                        "speaker" to speaker.trim().take(120),
                        "category" to category.name,
                        "summary" to summary.trim().take(1500),
                        "audioUrl" to cleanUrl.take(1024),
                        "durationLabel" to durationLabel.trim().take(32),
                        "dateLabel" to dateLabel.trim().ifBlank { todayLabel() }.take(60),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteKhutbah(khutbahId: String): Result<Unit> {
        val path = "khutbahs/$khutbahId"
        return try {
            requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(SecurityException("Only Admins can delete recordings."))
            }
            db.collection("khutbahs").document(khutbahId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Ramadan Fasting Logs ---

    fun observeMyFastingLogs(): Flow<List<FastingLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("fastingLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FastingLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/fastingLogs")
        )
    }

    suspend fun upsertFastingLog(dateKey: String, status: FastingStatus, note: String = ""): Result<Unit> {
        var path = "users/fastingLogs/$dateKey"
        return try {
            val uid = requireUserId()
            require(Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey)) { "Invalid date key." }
            val docRef = db.collection("users").document(uid).collection("fastingLogs").document(dateKey)
            path = docRef.path
            val data = mutableMapOf<String, Any>(
                "userId" to uid,
                "dateKey" to dateKey,
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (note.isNotBlank()) data["note"] = note.trim().take(400)
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFastingLog(dateKey: String): Result<Unit> {
        var path = "users/fastingLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("fastingLogs").document(dateKey)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Daily Worship Habit Tracker (Tied to Academy XP) ---

    fun observeMyHabitLogs(): Flow<List<HabitLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("habitLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(HabitLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/habitLogs")
        )
    }

    suspend fun upsertHabitLogAndAwardXp(
        dateKey: String,
        quranRead: Boolean,
        hifzDone: Boolean,
        prayersDone: Boolean,
        adhkarDone: Boolean,
        xpEarned: Long,
        xpDelta: Long
    ): Result<Unit> {
        var path = "users/habitLogs/$dateKey"
        return try {
            val uid = requireUserId()
            require(Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey)) { "Invalid date key." }
            val clampedXp = xpEarned.coerceIn(0L, 200L)
            val habitRef = db.collection("users").document(uid).collection("habitLogs").document(dateKey)
            path = habitRef.path
            habitRef.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "quranRead" to quranRead,
                    "hifzDone" to hifzDone,
                    "prayersDone" to prayersDone,
                    "adhkarDone" to adhkarDone,
                    "xpEarned" to clampedXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (xpDelta != 0L) {
                val progressRef = db.collection("users").document(uid)
                    .collection("academyProgress").document(AcademyTopic.QURAN.name)
                val snap = progressRef.get().await()
                if (!snap.exists()) {
                    progressRef.set(
                        mapOf(
                            "userId" to uid,
                            "topic" to AcademyTopic.QURAN.name,
                            "answeredCount" to 0L,
                            "correctCount" to 0L,
                            "xp" to xpDelta.coerceAtLeast(0L),
                            "lastSurahNumber" to 1L,
                            "lastAyahNumber" to 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val currentXp = snap.getLong("xp") ?: 0L
                    val nextXp = (currentXp + xpDelta).coerceAtLeast(0L)
                    progressRef.update(
                        mapOf(
                            "xp" to nextXp,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Private Imam Q&A & Counseling Inbox ---

    fun observeMyImamRequests(): Flow<List<ImamRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("imamRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ImamRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/imamRequests")
        )
    }

    fun observeAllImamRequestsForStaff(): Flow<List<ImamRequest>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserStaffOrAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collectionGroup("imamRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ImamRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "imamRequests(collectionGroup)")
        )
    }

    suspend fun submitImamRequest(
        senderName: String,
        requestType: ImamRequestType,
        topic: ImamRequestTopic,
        subject: String,
        message: String,
        preferredDate: String,
        preferredTime: String,
        anonymous: Boolean
    ): Result<Unit> {
        var path = "users/imamRequests"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("imamRequests").document()
            path = docRef.path
            val data = mutableMapOf<String, Any>(
                "userId" to uid,
                "senderName" to (if (anonymous) "Anonymous Member" else senderName.trim().ifBlank { "Member" }).take(100),
                "requestType" to requestType.name,
                "topic" to topic.name,
                "subject" to subject.trim().take(140),
                "message" to message.trim().take(3000),
                "anonymous" to anonymous,
                "status" to ImamRequestStatus.SUBMITTED.name,
                "dateLabel" to todayLabel().take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (preferredDate.isNotBlank()) data["preferredDate"] = preferredDate.trim().take(40)
            if (preferredTime.isNotBlank()) data["preferredTime"] = preferredTime.trim().take(40)
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToImamRequest(
        targetUserId: String,
        requestId: String,
        status: ImamRequestStatus,
        imamReply: String,
        repliedByName: String,
        scheduledSlot: String
    ): Result<Unit> {
        val path = "users/$targetUserId/imamRequests/$requestId"
        return try {
            requireUserId()
            if (!isCurrentUserStaffOrAdmin()) {
                return Result.failure(SecurityException("Only Imam/Educator or Admin can respond."))
            }
            db.collection("users").document(targetUserId)
                .collection("imamRequests").document(requestId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "imamReply" to imamReply.trim().take(3000),
                        "repliedByName" to repliedByName.trim().ifBlank { "Imam / Scholar" }.take(100),
                        "scheduledSlot" to scheduledSlot.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            if (targetUserId.isNotBlank()) {
                runCatching {
                    val responder = repliedByName.trim().ifBlank { "Imam / Scholar" }.take(80)
                    createNotificationForUser(
                        targetUserId = targetUserId,
                        actorName = responder,
                        type = AppNotificationType.IMAM_REPLY,
                        title = "Response from $responder",
                        body = imamReply.trim().ifBlank { scheduledSlot.ifBlank { "Your Imam Q&A / counseling request was updated." } }.take(180),
                        targetRefId = requestId
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteImamRequest(targetUserId: String, requestId: String): Result<Unit> {
        val path = "users/$targetUserId/imamRequests/$requestId"
        return try {
            val uid = requireUserId()
            if (uid != targetUserId && !isCurrentUserAdmin()) {
                return Result.failure(SecurityException("Not permitted to delete this request."))
            }
            db.collection("users").document(targetUserId)
                .collection("imamRequests").document(requestId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- In-App Notifications Inbox ---

    fun observeMyNotifications(): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "users/$uid/notifications")
        )
    }

    suspend fun createNotificationForUser(
        targetUserId: String,
        actorName: String,
        type: AppNotificationType,
        title: String,
        body: String,
        targetRefId: String = "",
        deterministicId: String = ""
    ): Result<Unit> {
        val cleanTarget = targetUserId.trim()
        if (cleanTarget.isBlank()) return Result.success(Unit)
        val path = "users/$cleanTarget/notifications"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().ifBlank { "Masjidul Umar Update" }.take(120)
            val safeBody = body.trim().ifBlank { "You have a new community update." }.take(500)
            val notifCollection = db.collection("users").document(cleanTarget).collection("notifications")
            val docRef = if (deterministicId.isNotBlank()) {
                val safeDocId = deterministicId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(80)
                val ref = notifCollection.document(safeDocId)
                if (ref.get().await().exists()) return Result.success(Unit)
                ref
            } else {
                notifCollection.document()
            }
            val payload = mutableMapOf<String, Any>(
                "targetUserId" to cleanTarget,
                "actorId" to uid,
                "actorName" to actorName.trim().ifBlank { "Community Member" }.take(80),
                "type" to type.name,
                "title" to if (safeTitle.length >= 2) safeTitle else "$safeTitle ",
                "body" to if (safeBody.length >= 2) safeBody else "$safeBody ",
                "read" to false,
                "dateLabel" to todayLabel().take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (targetRefId.isNotBlank()) {
                payload["targetRefId"] = targetRefId.trim().take(128)
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notifications/$notificationId"
        return try {
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (unreadIds.isEmpty()) return Result.success(Unit)
        return try {
            unreadIds.chunked(250).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    val ref = db.collection("users").document(uid).collection("notifications").document(id)
                    batch.update(
                        ref,
                        mapOf(
                            "read" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications")
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notifications/$notificationId"
        return try {
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Google Play Compliant Account & User Data Deletion ---

    suspend fun deleteAccountAndData(context: Context): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val uid = user.uid
        return try {
            runCatching { FcmTokenManager.clearOnSignOut(context.applicationContext, this) }

            val userSubcollections = listOf(
                "private",
                "enrollments",
                "attendance",
                "rsvps",
                "serviceRequests",
                "academyProgress",
                "quranBookmarks",
                "fcmTokens",
                "fastingLogs",
                "habitLogs",
                "imamRequests",
                "notifications"
            )
            for (sub in userSubcollections) {
                runCatching {
                    val docs = db.collection("users").document(uid).collection(sub).get().await()
                    docs.documents.chunked(250).forEach { chunk ->
                        val batch = db.batch()
                        chunk.forEach { batch.delete(it.reference) }
                        batch.commit().await()
                    }
                }
            }

            runCatching { db.collection("adminRequests").document(uid).delete().await() }
            runCatching { db.collection("users").document(uid).delete().await() }

            runCatching {
                localDao?.clearFeedPosts()
                localDao?.clearPrayerTimes()
            }
            runCatching {
                PrayerTimesService(context.applicationContext).clearAllLocalPrefs()
            }

            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}

