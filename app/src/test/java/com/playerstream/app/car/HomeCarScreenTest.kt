package com.playerstream.app.car

import android.content.Context
import androidx.car.app.CarContext
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.testing.TestCarContext
import androidx.car.app.testing.TestScreenManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35, 36])
class HomeCarScreenTest {
    private val carContext = TestCarContext.createCarContext(ApplicationProvider.getApplicationContext<Context>())
    private var saved = SavedAddresses(home = "", work = "Menara KL")
    private val screen = HomeCarScreen(carContext) { saved }

    @Test fun showsFiveDestinationsInGrid() {
        val template = screen.onGetTemplate() as GridTemplate
        val titles = template.singleList!!.items.map { (it as GridItem).title.toString() }
        assertEquals(listOf("Home", "Work", "Petrol station", "Food", "Mosque & surau"), titles)
        assertEquals("Player Stream", template.header!!.title.toString())
    }

    @Test fun savedOrPlaceDestinationStartsNavigation() {
        screen.open(CarDestination.WORK)
        screen.open(CarDestination.PETROL)
        val intents = carContext.startCarAppIntents
        assertEquals(2, intents.size)
        assertTrue(intents.all { it.action == CarContext.ACTION_NAVIGATE })
        assertEquals("geo:0,0?q=Menara%20KL", intents[0].data.toString())
        assertEquals("geo:0,0?q=petrol%20station", intents[1].data.toString())
    }

    @Test fun missingAddressShowsHowToSetItInsteadOfNavigating() {
        screen.open(CarDestination.HOME)
        assertTrue(carContext.startCarAppIntents.isEmpty())
        val pushed = carContext.getCarService(TestScreenManager::class.java).screensPushed
        assertEquals(1, pushed.size)
        assertTrue(pushed.single() is AddressMissingScreen)
    }
}
