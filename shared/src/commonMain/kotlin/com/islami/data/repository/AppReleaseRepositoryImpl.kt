package com.islami.data.repository

import com.islami.common.core.error.Result
import com.islami.common.core.error.resultOf
import com.islami.common.core.time.currentTimeMillis
import com.islami.common.firebase.FirebaseFirestoreClient
import com.islami.common.firebase.FirebasePaths
import com.islami.common.firebase.text
import com.islami.common.firebase.textList
import com.islami.domain.entities.AppReleaseConfig
import com.islami.domain.entities.AppReleaseConflictException
import com.islami.domain.entities.AppReleaseHistoryEntry
import com.islami.domain.entities.AppReleaseHistoryException
import com.islami.domain.entities.AppReleaseSnapshot
import com.islami.domain.entities.ContentKind
import com.islami.domain.repositories.AppReleaseRepository
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.firestore.FirebaseFirestore

/**
 * Edits the release fields of `root/version`. Only those four fields are ever written (a field
 * update, not a document set), so release notes edits can't clobber `azkarVersion` and friends.
 */
class AppReleaseRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val firestoreClient: FirebaseFirestoreClient,
    private val auth: FirebaseAuth
) : AppReleaseRepository {

    override suspend fun load(): Result<AppReleaseSnapshot> = resultOf { readSnapshot() }

    override suspend fun save(
        config: AppReleaseConfig,
        base: AppReleaseConfig,
        overwrite: Boolean
    ): Result<AppReleaseSnapshot> = resultOf {
        val live = readSnapshot()
        if (!overwrite && live.config != base) throw AppReleaseConflictException()

        versionDocument().updateFields {
            STORE_VERSION to config.storeVersion
            MIN_VERSION to config.minVersion
            RELEASE_NOTES_AR to config.releaseNotesAr
            RELEASE_NOTES_EN to config.releaseNotesEn
        }
        val saved = live.copy(config = config)

        val savedAt = currentTimeMillis()
        val entry = AppReleaseHistoryEntry(
            id = savedAt.toString(),
            before = live.config,
            after = config,
            savedAt = savedAt,
            savedBy = auth.currentUser?.email
        )
        val logged = firestoreClient.setDocument(FirebasePaths.VERSION_HISTORY, entry.id, entry, AppReleaseHistoryEntry.serializer())
        if (logged is Result.Error) throw AppReleaseHistoryException(saved, logged.exception)
        saved
    }

    override suspend fun history(): Result<List<AppReleaseHistoryEntry>> =
        when (val result = firestoreClient.getCollection(FirebasePaths.VERSION_HISTORY, AppReleaseHistoryEntry.serializer())) {
            is Result.Success -> Result.Success(result.data.sortedByDescending { it.savedAt })
            else -> result
        }

    private suspend fun readSnapshot(): AppReleaseSnapshot {
        val doc = versionDocument().get()
        return AppReleaseSnapshot(
            config = AppReleaseConfig(
                storeVersion = doc.text(STORE_VERSION).trim(),
                minVersion = doc.text(MIN_VERSION).trim(),
                releaseNotesAr = doc.textList(RELEASE_NOTES_AR),
                releaseNotesEn = doc.textList(RELEASE_NOTES_EN)
            ),
            contentVersions = ContentKind.entries.associateWith { doc.text(it.versionField).trim().toIntOrNull() ?: 0 }
        )
    }

    private fun versionDocument() = firestore.document(FirebasePaths.VERSION_DOCUMENT)

    private companion object {
        const val STORE_VERSION = "storeVersion"
        const val MIN_VERSION = "minVersion"
        const val RELEASE_NOTES_AR = "releaseNotesAr"
        const val RELEASE_NOTES_EN = "releaseNotesEn"
    }
}
