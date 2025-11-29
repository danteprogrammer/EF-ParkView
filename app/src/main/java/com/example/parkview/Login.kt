package com.example.parkview

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
// *** NUEVAS IMPORTACIONES DE MATERIAL ***
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textfield.TextInputEditText

class Login : Fragment() {

    private lateinit var auth: FirebaseAuth

    // *** CAMBIO DE TIPOS: Usamos las clases de Material ***
    private lateinit var tilEmailLogin: TextInputLayout
    private lateinit var tilPasswordLogin: TextInputLayout
    private lateinit var etEmailLogin: TextInputEditText
    private lateinit var etPasswordLogin: TextInputEditText

    private lateinit var btnLogin: Button
    private lateinit var btnGoToRegister: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // *** REFERENCIAS ACTUALIZADAS A LOS NUEVOS IDS Y TIPOS ***
        tilEmailLogin = view.findViewById(R.id.til_email_login)
        tilPasswordLogin = view.findViewById(R.id.til_password_login)
        etEmailLogin = view.findViewById(R.id.et_email_login)
        etPasswordLogin = view.findViewById(R.id.et_password_login)
        // El resto se mantiene igual
        btnLogin = view.findViewById(R.id.btn_login)
        btnGoToRegister = view.findViewById(R.id.btn_register_card)

        val tvForgotPassword = view.findViewById<TextView>(R.id.tv_forgot_password)

        btnLogin.setOnClickListener {
            // Limpiamos los errores de Material antes de revalidar
            tilEmailLogin.error = null
            tilPasswordLogin.error = null

            val email = etEmailLogin.text.toString().trim()
            val password = etPasswordLogin.text.toString().trim()

            if (validateInput(email, password)) {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(requireActivity()) { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context, "Inicio de sesión exitoso.", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_login_to_dashboard)
                        } else {
                            Toast.makeText(context, "Error en el inicio de sesión: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }

        btnGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        tvForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_forgotPasswordFragment)
        }
    }

    // *** FUNCIÓN MODIFICADA PARA USAR EL MANEJO DE ERRORES DE MATERIAL ***
    private fun validateInput(email: String, pass: String): Boolean {
        var isValid = true

        // 1. Validar Email
        if (email.isEmpty()) {
            // Se usa el TextInputLayout para mostrar el error (Librería Material)
            tilEmailLogin.error = "Por favor, ingresa tu correo electrónico."
            // Se elimina el Toast y el etEmailLogin.error antiguo
            isValid = false
        }

        // 2. Validar Contraseña
        if (pass.isEmpty()) {
            // Se usa el TextInputLayout para mostrar el error (Librería Material)
            tilPasswordLogin.error = "Por favor, ingresa tu contraseña."
            // Se elimina el Toast y el etPasswordLogin.error antiguo
            isValid = false
        }

        return isValid
    }
}