package com.mindmatrix.parisara_cycle

import android.app.Application
import com.mindmatrix.parisara_cycle.data.db.AppDatabase
import com.mindmatrix.parisara_cycle.data.repository.*

/**
 * Application class — acts as a manual DI container.
 * All repositories are created here and accessed via the Activity / ViewModel.
 */
class ParisaraCycleApp : Application() {

    // Lazy database instance — created only when first accessed
    val database by lazy { AppDatabase.getInstance(this) }

    val sceneRepository    by lazy { SceneRepository(database.sceneDao()) }
    val puppetRepository   by lazy { PuppetRepository(database.puppetDao()) }
    val workshopRepository by lazy { WorkshopRepository(database.workshopBookingDao()) }
    val cartRepository     by lazy { CartRepository(database.cartItemDao()) }
    val videoRepository    by lazy { VideoRepository(database.videoHistoryDao()) }
}
