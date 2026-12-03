package com.playerstream.app.car

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.playerstream.app.R

data class SavedAddresses(val home: String, val work: String)

/** The tiles on the car screen. Home and Work use the addresses saved on the phone; the rest search nearby. */
enum class CarDestination(@StringRes val label: Int, @DrawableRes val icon: Int, private val search: String?) {
    HOME(R.string.car_home, R.drawable.ic_car_home, null),
    WORK(R.string.car_work, R.drawable.ic_car_work, null),
    PETROL(R.string.car_petrol, R.drawable.ic_car_petrol, "petrol station"),
    FOOD(R.string.car_food, R.drawable.ic_car_food, "restaurant"),
    MOSQUE(R.string.car_mosque, R.drawable.ic_car_mosque, "mosque");

    /** What to navigate to, or null when Home/Work has no saved address yet. */
    fun query(addresses: SavedAddresses): String? = when (this) {
        HOME -> addresses.home.trim().ifEmpty { null }
        WORK -> addresses.work.trim().ifEmpty { null }
        else -> search
    }
}

fun navigationUri(query: String): Uri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
