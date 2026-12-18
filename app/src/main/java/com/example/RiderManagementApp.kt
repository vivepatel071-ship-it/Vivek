package com.example

import android.app.Application
import com.example.data.OrderRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.service.OrderAlertNotifier

class AppContainer(application: Application) {
    val database: AppDatabase = AppDatabase.getInstance(application)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(application)
    val orderRepository: OrderRepository = OrderRepository(
        orderDao = database.orderDao(),
        preferencesRepository = preferencesRepository
    )
}

class RiderManagementApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        OrderAlertNotifier.ensureChannels(this)
    }
}
