package com.islami.data.repository

import com.islami.common.core.error.Result
import com.islami.common.core.error.orThrow
import com.islami.common.core.error.resultOf
import com.islami.common.firebase.FirebaseStorageClient
import com.islami.domain.entities.ImageFolder
import com.islami.domain.entities.StorageImage
import com.islami.domain.images.ImageType
import com.islami.domain.repositories.ImageLibraryRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.random.Random

class ImageLibraryRepositoryImpl(
    private val storage: FirebaseStorageClient
) : ImageLibraryRepository {

    // Only files directly in the folder: subfolders (like backups) aren't images to pick.
    override suspend fun list(folder: ImageFolder): Result<List<StorageImage>> = resultOf {
        val paths = storage.list(folder.path).orThrow()
        coroutineScope {
            paths.sorted().map { path ->
                async {
                    (storage.downloadUrl(path) as? Result.Success)?.data?.let { StorageImage(path.removePrefix("/"), it) }
                }
            }.awaitAll().filterNotNull()
        }
    }

    override suspend fun upload(folder: ImageFolder, bytes: ByteArray, type: ImageType): Result<StorageImage> = resultOf {
        // Random 32-hex names, like the existing images, so uploads never overwrite one another.
        val name = (1..32).joinToString("") { Random.nextInt(16).toString(16) }
        val path = "${folder.path}/$name.${type.extension}"
        storage.upload(path, bytes, type.contentType).orThrow()
        StorageImage(path, storage.downloadUrl(path).orThrow())
    }
}
