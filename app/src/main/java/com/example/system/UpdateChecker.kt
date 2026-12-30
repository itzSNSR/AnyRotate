package com.example.system

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateResult {
    data object Idle : UpdateResult
    data object Checking : UpdateResult
    data class UpToDate(val currentVersion: String, val latestTag: String?) : UpdateResult
    data class UpdateAvailable(
        val currentVersion: String,
        val latestTag: String,
        val releaseNotes: String,
        val releaseUrl: String,
    ) : UpdateResult
    data class NoReleasePublished(val repoUrl: String) : UpdateResult
    data class Error(val message: String) : UpdateResult
}

object UpdateChecker {
    const val REPO_SLUG = "itzSNSR/AnyRotate"
    const val REPO_URL = "https://github.com/$REPO_SLUG"
    const val RELEASES_URL = "$REPO_URL/releases"
    private const val LATEST_API_URL = "https://api.github.com/repos/$REPO_SLUG/releases/latest"

    suspend fun checkLatestRelease(currentVersion: String): UpdateResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(LATEST_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "AnyRotate/$currentVersion")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateResult.NoReleasePublished(RELEASES_URL)
            }
            if (code !in 200..299) {
                return@withContext UpdateResult.Error("GitHub returned HTTP $code. Try again later.")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) {
                return@withContext UpdateResult.NoReleasePublished(RELEASES_URL)
            }
            val htmlUrl = json.optString("html_url").trim().ifEmpty { RELEASES_URL }
            val notes = json.optString("body").trim()

            if (isNewerVersion(latestTag = tagName, currentVersion = currentVersion)) {
                UpdateResult.UpdateAvailable(
                    currentVersion = currentVersion,
                    latestTag = tagName,
                    releaseNotes = notes,
                    releaseUrl = htmlUrl,
                )
            } else {
                UpdateResult.UpToDate(currentVersion = currentVersion, latestTag = tagName)
            }
        } catch (_: FileNotFoundException) {
            UpdateResult.NoReleasePublished(RELEASES_URL)
        } catch (t: Throwable) {
            val detail = t.message?.take(80) ?: "Check your internet connection."
            UpdateResult.Error("Could not check for updates: $detail")
        } finally {
            connection?.disconnect()
        }
    }

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latest = parseNumericVersion(latestTag)
        val current = parseNumericVersion(currentVersion)
        val maxLen = maxOf(latest.size, current.size)
        for (i in 0 until maxLen) {
            val l = latest.getOrElse(i) { 0 }
            val c = current.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun parseNumericVersion(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val core = cleaned.substringBefore('-').substringBefore('+')
        return core.split('.').mapNotNull { it.trim().toIntOrNull() }
    }
}
