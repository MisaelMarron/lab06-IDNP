package com.example.sample.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.example.sample.models.Ambiente
import com.example.sample.view.PlanoView
import com.example.sample.viewmodel.EdificacionViewModel

class PlanoFragment : Fragment() {

    private val viewModel: EdificacionViewModel by activityViewModels()
    private lateinit var planoView: PlanoView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        planoView = PlanoView(requireContext())
        return planoView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar el listener de clicks
        planoView.setOnAmbienteClickListener { ambiente ->
            viewModel.seleccionarAmbiente(ambiente)
            mostrarDialogoInformacion(ambiente)
        }

        // Observar los ambientes
        viewModel.ambientes.observe(viewLifecycleOwner, Observer { ambientes ->
            if (ambientes.isNotEmpty()) {
                planoView.setAmbientes(ambientes)
            }
        })

        // Observar errores
        viewModel.error.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        })

        // Cargar datos si aún no se han cargado
        if (viewModel.ambientes.value == null) {
            viewModel.cargarDatosDesdeAssets()
        }
    }

    private fun mostrarDialogoInformacion(ambiente: Ambiente) {
        val dialogFragment = InformacionAmbienteDialog.newInstance(ambiente)
        dialogFragment.show(parentFragmentManager, "InformacionAmbienteDialog")
    }
}