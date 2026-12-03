package com.playerstream.app.car

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35, 36])
class CarDestinationTest {
    private val addresses = SavedAddresses(home = "  No 5, Jalan Mawar, Shah Alam ", work = "")

    @Test fun gridOrderMatchesDesign() = assertEquals(
        listOf(CarDestination.HOME, CarDestination.WORK, CarDestination.PETROL, CarDestination.FOOD, CarDestination.MOSQUE),
        CarDestination.entries.toList(),
    )

    @Test fun homeAndWorkUseSavedAddressTrimmed() {
        assertEquals("No 5, Jalan Mawar, Shah Alam", CarDestination.HOME.query(addresses))
        assertNull(CarDestination.WORK.query(addresses))
    }

    @Test fun placesUseFixedSearch() {
        assertEquals("petrol station", CarDestination.PETROL.query(addresses))
        assertEquals("restaurant", CarDestination.FOOD.query(addresses))
        assertEquals("mosque", CarDestination.MOSQUE.query(addresses))
    }

    @Test fun navigationUriIsEncodedGeoQuery() =
        assertEquals("geo:0,0?q=No%205%2C%20Jalan%20Mawar", navigationUri("No 5, Jalan Mawar").toString())
}
