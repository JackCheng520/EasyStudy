package com.easystudy.app.data

import com.easystudy.app.data.db.AppSettingEntity
import com.easystudy.app.data.db.SettingsDao
import com.easystudy.app.domain.AppSettings

class SettingsRepository(
    private val settingsDao: SettingsDao,
    private val apiKeyStore: SecureApiKeyStore,
) {
    suspend fun getSettings(): AppSettings {
        return AppSettings(
            apiBase = getRaw("apiBase") ?: AppSettings().apiBase,
            visionModel = getRaw("visionModel") ?: AppSettings().visionModel,
            textModel = getRaw("textModel") ?: AppSettings().textModel,
            childName = getRaw("childName") ?: AppSettings().childName,
            autoVision = when (getRaw("autoVision")) {
                null -> true
                "1" -> true
                else -> false
            },
            intervalAgainDays = getRaw("intervalAgainDays")?.toIntOrNull() ?: 1,
            intervalHardDays = getRaw("intervalHardDays")?.toIntOrNull() ?: 3,
            intervalGoodDays = getRaw("intervalGoodDays")?.toIntOrNull() ?: 7,
        )
    }

    suspend fun saveSettings(patch: AppSettings): AppSettings {
        setRaw("apiBase", patch.apiBase)
        setRaw("visionModel", patch.visionModel)
        setRaw("textModel", patch.textModel)
        setRaw("childName", patch.childName)
        setRaw("autoVision", if (patch.autoVision) "1" else "0")
        setRaw("intervalAgainDays", patch.intervalAgainDays.toString())
        setRaw("intervalHardDays", patch.intervalHardDays.toString())
        setRaw("intervalGoodDays", patch.intervalGoodDays.toString())
        return patch
    }

    fun getApiKey(): String = apiKeyStore.getApiKey()

    fun setApiKey(key: String) = apiKeyStore.setApiKey(key)

    private suspend fun getRaw(key: String): String? = settingsDao.get(key)?.value

    private suspend fun setRaw(key: String, value: String) {
        val existing = settingsDao.get(key)
        if (existing == null) {
            settingsDao.insert(AppSettingEntity(key = key, value = value))
        } else {
            settingsDao.update(existing.copy(value = value))
        }
    }
}
