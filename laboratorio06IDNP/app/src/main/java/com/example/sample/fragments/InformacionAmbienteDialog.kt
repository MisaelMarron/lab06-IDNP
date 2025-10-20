package com.example.sample.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.sample.models.Ambiente
import com.google.gson.Gson

class InformacionAmbienteDialog : DialogFragment() {

    companion object {
        private const val ARG_AMBIENTE = "ambiente"

        fun newInstance(ambiente: Ambiente): InformacionAmbienteDialog {
            val fragment = InformacionAmbienteDialog()
            val args = Bundle()
            args.putString(ARG_AMBIENTE, Gson().toJson(ambiente))
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return crearVista()
    }

    private fun crearVista(): View {
        val ambienteJson = arguments?.getString(ARG_AMBIENTE)
        val ambiente = Gson().fromJson(ambienteJson, Ambiente::class.java)

        val context = requireContext()
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 60, 60, 60)
            setBackgroundColor(Color.WHITE)
        }

        // Título
        val titulo = TextView(context).apply {
            text = ambiente.nombre
            textSize = 24f
            setTextColor(Color.parseColor(ambiente.color))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 30)
        }
        layout.addView(titulo)

        // Tipo
        val tipoView = crearLineaInfo("Tipo:",
            if (ambiente.tipo == "salon") "Salón" else "Patio")
        layout.addView(tipoView)

        // Información adicional
        ambiente.informacion.let { info ->
            info.area.let {
                layout.addView(crearLineaInfo("Área:", it))
            }

            info.capacidad?.let {
                layout.addView(crearLineaInfo("Capacidad:", it))
            }

            info.equipamiento?.let {
                layout.addView(crearLineaInfo("Equipamiento:", it))
            }

            info.caracteristicas?.let {
                layout.addView(crearLineaInfo("Características:", it))
            }

            info.horario?.let {
                layout.addView(crearLineaInfo("Horario:", it))
            }

            info.acceso?.let {
                layout.addView(crearLineaInfo("Acceso:", it))
            }

            info.tipo?.let {
                layout.addView(crearLineaInfo("Tipo de espacio:", it))
            }
        }

        // Botón cerrar
        val btnCerrar = TextView(context).apply {
            text = "CERRAR"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(ambiente.color))
            setPadding(40, 30, 40, 30)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 40
            }
            layoutParams = params
            setOnClickListener {
                dismiss()
            }
        }
        layout.addView(btnCerrar)

        return layout
    }

    private fun crearLineaInfo(etiqueta: String, valor: String): LinearLayout {
        val context = requireContext()
        val linearLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 15, 0, 15)
        }

        val etiquetaView = TextView(context).apply {
            text = etiqueta
            textSize = 16f
            setTextColor(Color.DKGRAY)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.4f
            )
        }

        val valorView = TextView(context).apply {
            text = valor
            textSize = 16f
            setTextColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.6f
            )
        }

        linearLayout.addView(etiquetaView)
        linearLayout.addView(valorView)

        return linearLayout
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}