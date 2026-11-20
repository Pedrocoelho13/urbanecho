package com.example.urbanecho.sensores

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Obtém as coordenadas geográficas (latitude e longitude) do local onde
 * a medição sonora está a ser efetuada.
 * Biblioteca utilizada: Google Play Services Location.
 */
class SensorGps(contexto: Context) {
    private val clienteLocalizacao = LocationServices.getFusedLocationProviderClient(contexto)

    @SuppressLint("MissingPermission")
    fun obterCoordenadasAtuais(aoObterLocalizacao: (Double?, Double?) -> Unit) {
        clienteLocalizacao.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { localizacao ->
                aoObterLocalizacao(localizacao?.latitude, localizacao?.longitude)
            }
            .addOnFailureListener {
                aoObterLocalizacao(null, null)
            }
    }
}