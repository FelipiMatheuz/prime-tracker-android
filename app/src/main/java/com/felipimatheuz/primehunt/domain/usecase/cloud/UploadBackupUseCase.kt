package com.felipimatheuz.primehunt.domain.usecase.cloud

import com.felipimatheuz.primehunt.data.local.dao.GoalDao
import com.felipimatheuz.primehunt.data.local.dao.GoalTagDao
import com.felipimatheuz.primehunt.data.local.dao.InventoryDao
import com.felipimatheuz.primehunt.data.mapper.toInventoryMap
import com.felipimatheuz.primehunt.domain.repository.AuthRepository
import com.felipimatheuz.primehunt.domain.repository.CloudRemoteDataSource
import com.felipimatheuz.primehunt.domain.repository.CloudRepository
import com.felipimatheuz.primehunt.ui.viewmodel.cloud.CloudActionResult
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UploadBackupUseCase @Inject constructor(
    private val remoteDataSource: CloudRemoteDataSource,
    private val inventoryDao: InventoryDao,
    private val goalDao: GoalDao,
    private val tagDao: GoalTagDao,
    private val cloudRepository: CloudRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(userId: String): CloudActionResult {
        cloudRepository.setTransferActive(true)
        try {
            val initialUser = authRepository.getCurrentUser()
            if (initialUser == null || initialUser.userId != userId) {
                return CloudActionResult.Error("Account changed before upload")
            }

            val inventory = inventoryDao.observeInventory().first().toInventoryMap()
            val goals = goalDao.observeAll().first().map { goal ->
            mapOf(
                "targetType" to goal.targetType.name,
                "targetId" to goal.targetId,
                "currentQuantity" to goal.currentQuantity,
                "desiredQuantity" to goal.desiredQuantity,
                "tagId" to goal.tagId,
                "status" to goal.status.name,
                "note" to goal.note,
                "createdAt" to goal.createdAt,
                "completedAt" to goal.completedAt
            )
        }
        val tags = tagDao.observeAll().first().map { tag ->
            mapOf(
                "id" to tag.id,
                "name" to tag.name,
                "icon" to tag.icon.name,
                "color" to tag.color
            )
        }
        
        val data = mapOf(
            "inventory" to inventory,
            "goals" to goals,
            "tags" to tags,
            "updatedAt" to System.currentTimeMillis()
        )
        
        val success = remoteDataSource.uploadBackup(userId, data)
        return if (success) CloudActionResult.SuccessBackupUpload else CloudActionResult.Error("Failed to upload backup")
        } finally {
            cloudRepository.setTransferActive(false)
        }
    }
}
