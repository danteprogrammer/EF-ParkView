package com.example.parkview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs

class PagoExitosoFragment : Fragment() {

    private val args: PagoExitosoFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pago_exitoso, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Llenado del Ticket Visual ---
        val tvUbicacion = view.findViewById<TextView>(R.id.tv_resumen_ubicacion)
        val tvTiempo = view.findViewById<TextView>(R.id.tv_resumen_tiempo)
        val tvTotal = view.findViewById<TextView>(R.id.tv_resumen_total)

        if (tvUbicacion != null) {
            tvUbicacion.text = "P${args.floor} - ${args.spot}"
            tvTiempo.text = "${args.time} min"
            tvTotal.text = "S/ ${args.price}"
        }

        // --- Botón Volver al Inicio ---
        val btnVolver: Button = view.findViewById(R.id.btn_volver_inicio)
        btnVolver.setOnClickListener {
            findNavController().navigate(R.id.action_pagoExitosoFragment_to_dashboard)
        }

        // --- Botón CÓMO LLEGAR (Actualizado con Tiempo) ---
        val btnComoLlegar: Button? = view.findViewById(R.id.btn_como_llegar)
        btnComoLlegar?.setOnClickListener {
            // Enviamos piso, espacio Y TIEMPO al mapa
            val action = PagoExitosoFragmentDirections.actionPagoExitosoFragmentToPlanoInterno(
                floor = args.floor,
                spot = args.spot,
                time = args.time // ¡Nuevo dato!
            )
            findNavController().navigate(action)
        }
    }
}