package com.example.sample.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.sample.models.Ambiente
import com.example.sample.models.EdificacionData
import com.google.gson.Gson
import java.io.IOException

class EdificacionViewModel(application: Application) : AndroidViewModel(application) {

    private val _ambientes = MutableLiveData<List<Ambiente>>()
    val ambientes: LiveData<List<Ambiente>> = _ambientes

    private val _ambienteSeleccionado = MutableLiveData<Ambiente?>()
    val ambienteSeleccionado: LiveData<Ambiente?> = _ambienteSeleccionado

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun cargarDatosDesdeAssets() {
        try {
            val json = getApplication<Application>().assets
                .open("edificacion_data.json")
                .bufferedReader()
                .use { it.readText() }

            val gson = Gson()
            val edificacionData = gson.fromJson(json, EdificacionData::class.java)
            _ambientes.value = edificacionData.edificacion.ambientes
            _error.value = null
        } catch (e: IOException) {
            _error.value = "Error al cargar el archivo: ${e.message}"
            _ambientes.value = emptyList()
        } catch (e: Exception) {
            _error.value = "Error al procesar los datos: ${e.message}"
            _ambientes.value = emptyList()
        }
    }

    fun seleccionarAmbiente(ambiente: Ambiente) {
        _ambienteSeleccionado.value = ambiente
    }

    fun limpiarSeleccion() {
        _ambienteSeleccionado.value = null
    }
}