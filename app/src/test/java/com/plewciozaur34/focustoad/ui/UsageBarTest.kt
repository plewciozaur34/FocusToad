package com.plewciozaur34.focustoad.ui

import com.plewciozaur34.focustoad.ui.components.filledBlocks
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageBarTest {
    @Test
    fun nothingUsedFillsNothing() = assertEquals(0, filledBlocks(used = 0, total = 60))

    @Test
    fun aBlockFillsOnlyOnceItsShareIsUsed() {
        assertEquals(0, filledBlocks(used = 5, total = 60))
        assertEquals(1, filledBlocks(used = 6, total = 60))
        assertEquals(7, filledBlocks(used = 42, total = 60))
    }

    @Test
    fun fullExactlyWhenTheTimeRunsOut() {
        assertEquals(9, filledBlocks(used = 59, total = 60))
        assertEquals(10, filledBlocks(used = 60, total = 60))
    }

    @Test
    fun neverMoreThanFull() = assertEquals(10, filledBlocks(used = 90, total = 60))
}
