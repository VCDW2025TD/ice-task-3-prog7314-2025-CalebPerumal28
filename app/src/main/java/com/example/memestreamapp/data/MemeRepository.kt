package com.example.memestreamapp.data

import android.content.Context
import com.example.memestreamapp.data.local.AppDatabase
import com.example.memestreamapp.data.local.MemeEntity
import com.example.memestreamapp.data.model.MemeDto
import com.example.memestreamapp.data.network.RetrofitClients
import com.example.memestreamapp.data.util.isoOrMillisToEpochMs
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class MemeRepository(context: Context) {

    private val dao = AppDatabase.get(context).memeDao()

    /** UI reads from Room; call refresh() to update cache from network. */
    fun observeFeed(): Flow<List<MemeEntity>> = dao.observeAll()
    fun observeMine(userId: String): Flow<List<MemeEntity>> = dao.observeByUser(userId)

    /** Pull latest from API and cache in Room (as synced). */
    suspend fun refresh() {
        val remote: List<MemeDto> = RetrofitClients.backend.getMemes()
        val entities = remote.map {
            MemeEntity(
                id = it._id ?: it.imageUrl,
                userId = it.userId,
                imageUrl = it.imageUrl,
                caption = it.caption,
                lat = it.lat,
                lng = it.lng,
                timestamp = isoOrMillisToEpochMs(it.timestamp),
                pendingUpload = false
            )
        }
        dao.upsertAll(entities)
    }

    /**
     * Create meme with offline-first behavior:
     * - Try POST to API → cache as synced.
     * - If it fails (offline), cache locally as pending.
     */
    suspend fun createMemeOfflineFirst(payload: MemeDto): Result<Unit> {
        return try {
            // Try network first
            val created = RetrofitClients.backend.postMeme(payload)

            val entity = MemeEntity(
                id = created._id ?: created.imageUrl,
                userId = created.userId,
                imageUrl = created.imageUrl,
                caption = created.caption,
                lat = created.lat,
                lng = created.lng,
                timestamp = isoOrMillisToEpochMs(created.timestamp),
                pendingUpload = false
            )
            dao.upsert(entity)
            Result.success(Unit)

        } catch (e: Exception) {
            // Offline fallback → save a pending row with a temp id
            val tempId = "local_${UUID.randomUUID()}"
            val entity = MemeEntity(
                id = tempId,
                userId = payload.userId,
                imageUrl = payload.imageUrl,
                caption = payload.caption,
                lat = payload.lat,
                lng = payload.lng,
                timestamp = isoOrMillisToEpochMs(payload.timestamp),
                pendingUpload = true
            )
            dao.upsert(entity)
            Result.failure(e) // UI can show “Saved offline—will sync later”
        }
    }

    /**
     * Push all pending memes to the API.
     * On success, replace temp id with server id and mark as synced.
     * @return number of successfully pushed items.
     */
    suspend fun pushPending(): Int {
        val pending = dao.getPending()
        var success = 0
        for (p in pending) {
            try {
                val created = RetrofitClients.backend.postMeme(
                    MemeDto(
                        _id = null,                // server assigns
                        userId = p.userId,
                        imageUrl = p.imageUrl,
                        caption = p.caption,
                        lat = p.lat,
                        lng = p.lng,
                        // send millis as String; server stores as Date
                        timestamp = p.timestamp.toString()
                    )
                )
                val newId = created._id ?: created.imageUrl
                dao.markSynced(tempId = p.id, newId = newId)
                success++
            } catch (_: Exception) {
                // keep pending; a later WorkManager run will retry
            }
        }
        return success
    }
}
