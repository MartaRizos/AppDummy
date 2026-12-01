package es.martaortiz.appdummy

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import es.martaortiz.appdummy.data.datasource.remote.RetrofitClient
import es.martaortiz.appdummy.data.di.AppContainer
import es.martaortiz.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application(), SingletonImageLoader.Factory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultAppContainer(this)
    }

    override fun newImageLoader(context: android.content.Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { RetrofitClient.okHttpClient }
                    )
                )
            }
            .build()
    }
}