package com.islami.domain.usecases.stories

import com.islami.common.core.error.Result
import com.islami.common.core.usecase.NoParams
import com.islami.common.core.usecase.UseCase
import com.islami.domain.entities.Story
import com.islami.domain.repositories.StoriesRepository

class LoadStoriesUseCase(
    private val storiesRepository: StoriesRepository
) : UseCase<NoParams, List<Story>>() {
    override suspend fun invoke(params: NoParams): Result<List<Story>> = storiesRepository.loadStories()
}
