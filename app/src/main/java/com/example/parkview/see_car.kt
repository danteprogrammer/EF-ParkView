package com.example.parkview

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class see_car : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private var lastLocationData: HashMap<String, Any>? = null

    private lateinit var locationRef: DatabaseReference
    private lateinit var locationListener: ValueEventListener

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_see_car, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        val btnVerPlano = view.findViewById<AppCompatButton>(R.id.btn_ver_plano)
        val btnNavegarMaps = view.findViewById<AppCompatButton>(R.id.btn_navegar_maps)
        val btnRegresar = view.findViewById<AppCompatButton>(R.id.btn_regresar_see_car)

        // Cargar datos en la nueva interfaz
        loadCarLocation(view)

        btnVerPlano.setOnClickListener {
            if (lastLocationData != null) {
                val bundle = Bundle()
                val data = lastLocationData!!

                // Preparamos los datos para enviarlos al plano (igual que en el pago exitoso)
                if (data.containsKey("floor") && data.containsKey("spot")) {
                    // Convertimos Long a Int de forma segura (Firebase devuelve Long para números enteros)
                    val floorLong = data["floor"] as? Long ?: -1
                    val spotString = data["spot"] as? String ?: ""

                    bundle.putInt("floor", floorLong.toInt())
                    bundle.putString("spot", spotString)
                }

                findNavController().navigate(R.id.action_see_car_to_planoInterno, bundle)
            } else {
                Toast.makeText(context, "No hay ubicación guardada para mostrar.", Toast.LENGTH_SHORT).show()
            }
        }

        btnNavegarMaps.setOnClickListener {
            findNavController().navigate(R.id.action_see_car_to_googleMapsFragment)
        }

        btnRegresar.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun loadCarLocation(view: View) {
        val userId = auth.currentUser?.uid ?: return
        locationRef = database.getReference("locations").child(userId).child("last_location")

        // Referencias a los nuevos TextViews del diseño moderno
        val tvUbicacionDetalle = view.findViewById<TextView>(R.id.tv_ubicacion_detalle)
        val tvPisoDetalle = view.findViewById<TextView>(R.id.tv_piso_detalle)
        val tvEstado = view.findViewById<TextView>(R.id.tv_estado_actual)
        val btnVerPlano = view.findViewById<AppCompatButton>(R.id.btn_ver_plano)

        locationListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                if (snapshot.exists()) {
                    lastLocationData = snapshot.value as? HashMap<String, Any>

                    val floor = lastLocationData?.get("floor")
                    val spot = lastLocationData?.get("spot")

                    // Actualizamos la UI con estilo
                    tvUbicacionDetalle.text = "Espacio $spot"
                    tvPisoDetalle.text = "Estacionamiento Central - Piso $floor"

                    tvEstado.text = "Estado: ● Activo"
                    tvEstado.setTextColor(Color.parseColor("#4CAF50")) // Verde
                    btnVerPlano.isEnabled = true
                    btnVerPlano.alpha = 1.0f

                } else {
                    // Estado vacío (si borró la ubicación o expiró)
                    tvUbicacionDetalle.text = "No hay vehículo"
                    tvPisoDetalle.text = "No tienes una ubicación guardada"

                    tvEstado.text = "Estado: Inactivo"
                    tvEstado.setTextColor(Color.GRAY)

                    btnVerPlano.isEnabled = false
                    btnVerPlano.alpha = 0.5f
                    lastLocationData = null
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (!isAdded) return
                tvUbicacionDetalle.text = "Error de conexión"
            }
        }
        locationRef.addValueEventListener(locationListener)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::locationRef.isInitialized && ::locationListener.isInitialized) {
            locationRef.removeEventListener(locationListener)
        }
    }
}