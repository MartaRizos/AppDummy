package es.martaortiz.appdummy

import android.app.Application
import es.martaortiz.appdummy.data.di.AppContainer
import es.martaortiz.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultAppContainer(this)
    }
}