package dev.nova.launcher.core.profile

import dev.nova.launcher.core.storage.JsonStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import java.io.File
import java.util.UUID

@Serializable
data class ProfileStoreData(
    val profiles: List<Profile> = emptyList(),
    val selectedId: String? = null,
)

class ProfileRepository(rootDir: File) {
    private val store = JsonStore(
        File(rootDir, "profiles.json"), ProfileStoreData.serializer(), ProfileStoreData(),
    )
    private val _state = MutableStateFlow(seed(store.read()))
    val state: StateFlow<ProfileStoreData> = _state.asStateFlow()

    private fun seed(data: ProfileStoreData): ProfileStoreData {
        if (data.profiles.isNotEmpty()) return data
        val p = Profile(
            id = UUID.randomUUID().toString(),
            name = "Fabric 1.20.4",
            mcVersion = "1.20.4",
            loader = LoaderType.FABRIC,
            loaderVersion = "0.15.6",
        )
        return ProfileStoreData(listOf(p), p.id).also(store::write)
    }

    private fun commit(data: ProfileStoreData) {
        store.write(data)
        _state.value = data
    }

    fun upsert(profile: Profile) {
        val cur = _state.value
        val list = if (cur.profiles.any { it.id == profile.id })
            cur.profiles.map { if (it.id == profile.id) profile else it }
        else cur.profiles + profile
        commit(cur.copy(profiles = list, selectedId = cur.selectedId ?: profile.id))
    }

    fun select(id: String) = commit(_state.value.copy(selectedId = id))

    fun delete(id: String) {
        val cur = _state.value
        val list = cur.profiles.filterNot { it.id == id }
        commit(cur.copy(profiles = list, selectedId = cur.selectedId.takeIf { it != id } ?: list.firstOrNull()?.id))
    }
}
