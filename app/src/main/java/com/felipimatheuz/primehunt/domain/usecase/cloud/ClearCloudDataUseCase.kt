package com.felipimatheuz.primehunt.domain.usecase.cloud

import com.felipimatheuz.primehunt.domain.repository.CloudRemoteDataSource
import com.felipimatheuz.primehunt.domain.repository.CloudRepository
import com.felipimatheuz.primehunt.ui.viewmodel.cloud.CloudActionResult
import javax.inject.Inject

class ClearCloudDataUseCase @Inject constructor(
    private val remoteDataSource: CloudRemoteDataSource,
    private val cloudRepository: CloudRepository
) {
    suspend operator fun invoke(userId: String): CloudActionResult {
        cloudRepository.setTransferActive(true)
        try {
            val success = remoteDataSource.deleteBackup(userId)
            return if (success) CloudActionResult.SuccessClearData else CloudActionResult.Error("Failed to delete cloud data")
        } finally {
            cloudRepository.setTransferActive(false)
        }
    }
}
