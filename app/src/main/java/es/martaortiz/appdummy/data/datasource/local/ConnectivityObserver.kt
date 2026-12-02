package es.martaortiz.appdummy.data.datasource.local

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class ConnectivityObserver(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun observarConectividad(): Flow<Boolean> = callbackFlow {

        // Redes que tienen acceso real a Internet.
        val redesValidadas = mutableSetOf<Network>()

        // Comprobamos si ya existe una conexión al iniciar.
        val redActual = connectivityManager.activeNetwork
        val capacidadesActuales =
            redActual?.let {
                connectivityManager.getNetworkCapabilities(it)
            }

        if (
            redActual != null &&
            capacidadesActuales?.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_VALIDATED
            ) == true
        ) {
            redesValidadas.add(redActual)
        }

        val callback = object : ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                // La red está disponible, pero todavía no sabemos
                // si tiene acceso real a Internet.
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val conexionValidada =
                    networkCapabilities.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET
                    ) &&
                            networkCapabilities.hasCapability(
                                NetworkCapabilities.NET_CAPABILITY_VALIDATED
                            )

                if (conexionValidada) {
                    redesValidadas.add(network)
                } else {
                    redesValidadas.remove(network)
                }

                trySend(redesValidadas.isNotEmpty())
            }

            override fun onLost(network: Network) {
                redesValidadas.remove(network)

                trySend(redesValidadas.isNotEmpty())
            }
        }

        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(
            networkRequest,
            callback
        )

        trySend(redesValidadas.isNotEmpty())

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    private fun hayConexionDisponible(): Boolean {

        val network = connectivityManager.activeNetwork ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) && capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )
    }
}
