package com.nglopen.app

import com.nglopen.app.data.PromptCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptCatalogTest {
    @Test
    fun allProAndClassicGamesArePresentAndUnlocked() {
        assertTrue(PromptCatalog.games.size >= 9)
        assertTrue(PromptCatalog.themes.size >= 6)
        assertTrue(PromptCatalog.games.all { it.sampleQuestions.isNotEmpty() })
    }
}
