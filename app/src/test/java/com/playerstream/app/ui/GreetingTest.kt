package com.playerstream.app.ui

import androidx.compose.ui.unit.dp
import com.playerstream.app.R
import com.playerstream.app.ui.components.greetingFor
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {
    @Test fun morning() = assertEquals(R.string.greeting_morning, greetingFor(8))
    @Test fun afternoon() = assertEquals(R.string.greeting_afternoon, greetingFor(13))
    @Test fun evening() = assertEquals(R.string.greeting_evening, greetingFor(18))
    @Test fun night() {
        assertEquals(R.string.greeting_night, greetingFor(23))
        assertEquals(R.string.greeting_night, greetingFor(3))
    }

    @Test fun compactOnPhonesNotOnHeadUnits() {
        org.junit.Assert.assertTrue(com.playerstream.app.ui.components.isCompact(914.dp, 411.dp))
        org.junit.Assert.assertTrue(com.playerstream.app.ui.components.isCompact(740.dp, 340.dp))
        org.junit.Assert.assertFalse(com.playerstream.app.ui.components.isCompact(1184.dp, 720.dp))
    }
}
