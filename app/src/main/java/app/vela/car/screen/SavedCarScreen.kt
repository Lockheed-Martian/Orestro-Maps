package app.vela.car.screen

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Template
import app.vela.car.appString

/**
 * Every saved place, Home and Work first. The landing screen shows only six destinations mixed
 * with recents; this is the whole list. A row previews a route to the place.
 */
class SavedCarScreen(carContext: CarContext, private val deps: CarDeps) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val places = carDestinations(carContext, deps, includeRecents = false)

        // The host says how many rows a list may hold; rows past it are not shown.
        val limit = runCatching {
            carContext.getCarService(ConstraintManager::class.java)
                .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
        }.getOrDefault(DEFAULT_LIMIT)

        val list = ItemList.Builder()
        val here = deps.mapRenderer(carContext).lastFix()
        places.take(limit).forEach { d ->
            list.addItem(d.row(carContext, here, browsable = true) {
                screenManager.push(RoutePreviewCarScreen(carContext, deps, d.name, d.location, address = d.address))
            })
        }
        if (places.isEmpty()) list.setNoItemsMessage(carContext.appString(app.vela.R.string.car_saved_empty))

        return ListTemplate.Builder()
            .setTitle(carContext.appString(app.vela.R.string.car_saved))
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }

    private companion object {
        const val DEFAULT_LIMIT = 6
    }
}
