package com.islami.domain.usecases.release

import com.islami.common.core.error.Result
import com.islami.common.core.usecase.NoParams
import com.islami.common.core.usecase.UseCase
import com.islami.domain.entities.AppReleaseHistoryEntry
import com.islami.domain.repositories.AppReleaseRepository

class ListAppReleaseHistoryUseCase(
    private val appReleaseRepository: AppReleaseRepository
) : UseCase<NoParams, List<AppReleaseHistoryEntry>>() {
    override suspend fun invoke(params: NoParams): Result<List<AppReleaseHistoryEntry>> =
        appReleaseRepository.history()
}
