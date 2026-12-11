package com.sunkar.relatfinder.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sunkar.relatfinder.model.PostResponse
import com.sunkar.relatfinder.model.SearchPost
import kotlinx.coroutines.tasks.await
import kotlin.text.get

class FirebaseRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun currentUserEmail(): String? = auth.currentUser?.email
    fun currentUserId(): String? = auth.currentUser?.uid

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun getPosts(category: String): Result<List<SearchPost>> = runCatching {
        val baseQuery = db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val snapshot = if (category == "Все") {
            baseQuery.get().await()
        } else {
            baseQuery.whereEqualTo("category", category).get().await()
        }
        snapshot.toObjects(SearchPost::class.java)
    }

    suspend fun addPost(
        title: String,
        category: String,
        format: String,
        description: String
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Пользователь не авторизован")
        val email = auth.currentUser?.email ?: "unknown"
        val doc = db.collection("posts").document()
        val item = SearchPost(
            id = doc.id,
            authorId = uid,
            authorEmail = email,
            title = title.trim(),
            category = category,
            format = format,
            description = description.trim()
        )
        doc.set(item).await()
    }


    suspend fun sendResponse(post: SearchPost, message: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Пользователь не авторизован")
        val email = auth.currentUser?.email ?: "unknown"
        val doc = db.collection("responses").document()
        val response = PostResponse(
            id = doc.id,
            postId = post.id,
            postTitle = post.title,
            senderId = uid,
            senderEmail = email,
            message = message.trim()
        )
        doc.set(response).await()
    }

    suspend fun getResponsesForPost(postId: String): Result<List<PostResponse>> {
        return try {
            val snapshot = db.collection("responses")
                .whereEqualTo("postId", postId)
                .get()
                .await()
            val items = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PostResponse::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.timestamp }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}

