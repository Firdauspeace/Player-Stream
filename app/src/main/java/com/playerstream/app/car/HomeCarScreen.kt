package com.playerstream.app.car

import android.content.Intent
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.Header
import androidx.car.app.model.ItemList
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.playerstream.app.R

/** Car screen home: one big tile per destination. Tapping starts navigation in the car's map app. */
class HomeCarScreen(carContext: CarContext, private val addresses: () -> SavedAddresses) : Screen(carContext) {

    init {
        // Addresses may have changed on the phone while the car screen was hidden.
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = invalidate()
        })
    }

    override fun onGetTemplate(): Template {
        val items = ItemList.Builder()
        CarDestination.entries.forEach { dest ->
            items.addItem(
                GridItem.Builder()
                    .setTitle(carContext.getString(dest.label))
                    .setImage(CarIcon.Builder(IconCompat.createWithResource(carContext, dest.icon)).build(), GridItem.IMAGE_TYPE_ICON)
                    .setOnClickListener { open(dest) }
                    .build(),
            )
        }
        return GridTemplate.Builder()
            .setHeader(Header.Builder().setTitle(carContext.getString(R.string.app_name)).setStartHeaderAction(Action.APP_ICON).build())
            .setSingleList(items.build())
            .build()
    }

    fun open(dest: CarDestination) {
        val query = dest.query(addresses())
        if (query == null) {
            screenManager.push(AddressMissingScreen(carContext, dest))
        } else {
            carContext.startCarApp(Intent(CarContext.ACTION_NAVIGATE, navigationUri(query)))
        }
    }
}

/** Shown when Home or Work is tapped before an address is saved on the phone. */
class AddressMissingScreen(carContext: CarContext, private val dest: CarDestination) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val body = if (dest == CarDestination.WORK) R.string.car_address_missing_work else R.string.car_address_missing_home
        return MessageTemplate.Builder(carContext.getString(body))
            .setHeader(
                Header.Builder().setTitle(carContext.getString(R.string.car_address_missing_title)).setStartHeaderAction(Action.BACK).build(),
            )
            .build()
    }
}
