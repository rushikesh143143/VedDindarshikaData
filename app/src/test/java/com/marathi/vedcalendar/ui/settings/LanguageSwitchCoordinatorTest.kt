package com.marathi.vedcalendar.ui.settings

import com.marathi.vedcalendar.util.LanguageManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LanguageSwitchCoordinatorTest {

    @Test
    fun switchLanguage_whenAlreadyCachedAndUpToDate_commitsWithoutDownloading() = runBlocking {
        var syncCalled = false
        var committedLang: String? = null

        val outcome = LanguageSwitchCoordinator.switchLanguage(
            targetLang = LanguageManager.LANG_ENGLISH,
            isDatabaseEmpty = { false },
            hasNewDataVersion = { false },
            syncData = { _, _ ->
                syncCalled = true
                Result.success(Unit)
            },
            clearIncompleteData = {},
            onProgress = { _, _ -> },
            onCommit = { committedLang = it }
        )

        assertFalse(syncCalled)
        assertEquals(LanguageManager.LANG_ENGLISH, committedLang)
        assertEquals(LanguageSwitchCoordinator.SwitchOutcome.Switched(downloaded = false), outcome)
    }

    @Test
    fun switchLanguage_whenTargetDbEmpty_downloadsTargetOnlyAndCommitsAfterSuccess() = runBlocking {
        val events = mutableListOf<String>()
        var syncedLang: String? = null

        val outcome = LanguageSwitchCoordinator.switchLanguage(
            targetLang = LanguageManager.LANG_ENGLISH,
            isDatabaseEmpty = { lang ->
                assertEquals(LanguageManager.LANG_ENGLISH, lang)
                true
            },
            hasNewDataVersion = { false },
            syncData = { lang, onProg ->
                syncedLang = lang
                events.add("sync_start:$lang")
                onProg(0.5f, "Downloading")
                events.add("sync_done:$lang")
                Result.success(Unit)
            },
            clearIncompleteData = { events.add("clear:$it") },
            onProgress = { _, _ -> },
            onCommit = { events.add("commit:$it") }
        )

        assertEquals(LanguageManager.LANG_ENGLISH, syncedLang)
        assertEquals(listOf("sync_start:en", "sync_done:en", "commit:en"), events)
        assertEquals(LanguageSwitchCoordinator.SwitchOutcome.Switched(downloaded = true), outcome)
    }

    @Test
    fun switchLanguage_whenEmptyDbSyncFails_clearsIncompleteTargetOnlyAndDoesNotCommit() = runBlocking {
        var committed = false
        var clearedLang: String? = null

        val outcome = LanguageSwitchCoordinator.switchLanguage(
            targetLang = LanguageManager.LANG_ENGLISH,
            isDatabaseEmpty = { true },
            hasNewDataVersion = { false },
            syncData = { _, _ -> Result.failure(IOException("No internet")) },
            clearIncompleteData = { clearedLang = it },
            onProgress = { _, _ -> },
            onCommit = { committed = true }
        )

        assertFalse(committed)
        assertEquals(LanguageManager.LANG_ENGLISH, clearedLang)
        assertTrue(outcome is LanguageSwitchCoordinator.SwitchOutcome.Failed)
    }

    @Test
    fun switchLanguage_whenCachedDbUpdateFailsOffline_doesNotWipeExistingDataOrCommit() = runBlocking {
        var committed = false
        var clearedCalled = false

        val outcome = LanguageSwitchCoordinator.switchLanguage(
            targetLang = LanguageManager.LANG_MARATHI,
            isDatabaseEmpty = { false },
            hasNewDataVersion = { true },
            syncData = { _, _ -> Result.failure(IOException("Offline")) },
            clearIncompleteData = { clearedCalled = true },
            onProgress = { _, _ -> },
            onCommit = { committed = true }
        )

        assertFalse(committed)
        assertFalse(clearedCalled)
        assertTrue(outcome is LanguageSwitchCoordinator.SwitchOutcome.Failed)
    }
}
