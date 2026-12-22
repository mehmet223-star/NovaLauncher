package dev.nova.launcher.core.version

import dev.nova.launcher.core.profile.Profile

data class ResolvedVersion(
    val mainClass: String,
    val classpath: List<String>,
    val gameArgs: List<String>,
    val assetsIndex: String,
)

/**
 * Surum manifest'ini cozer ve dosyalari indirir.
 * Mojang piston-meta (version_manifest_v2.json) -> <id>.json -> libraries/assets.
 * Fabric icin meta.fabricmc.net/v2/versions/loader/<mc>/<loader>/profile/json birlestirilir.
 */
interface VersionResolver {
    suspend fun ensureInstalled(profile: Profile): Result<Unit>
    fun resolve(profile: Profile): Result<ResolvedVersion>
}

/** TODO: gercek uygulama (indirme, SHA1 dogrulama, rules/natives filtreleme, asset index). */
class ManifestVersionResolver(private val gameRoot: java.io.File) : VersionResolver {
    override suspend fun ensureInstalled(profile: Profile): Result<Unit> =
        Result.failure(NotImplementedError("TODO: surum/kutuphane/asset indirme (bkz. README > Yapilacaklar)"))

    override fun resolve(profile: Profile): Result<ResolvedVersion> =
        Result.failure(NotImplementedError("TODO: <id>.json ayristirma ve classpath olusturma"))
}
