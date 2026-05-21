package com.example.mihucha.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AuthFragment : Fragment() {

    private var modoRegistro = false

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_auth, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val btnAuth = view.findViewById<Button>(R.id.btnAuth)
        val txtCambiarModo = view.findViewById<TextView>(R.id.txtCambiarModo)

        val layoutNombre =
            view.findViewById<TextInputLayout>(R.id.layoutNombre)

        val layoutConfirmPassword =
            view.findViewById<TextInputLayout>(R.id.layoutConfirmPassword)

        val editNombre =
            view.findViewById<TextInputEditText>(R.id.editNombre)

        val editEmail =
            view.findViewById<TextInputEditText>(R.id.editEmail)

        val editPassword =
            view.findViewById<TextInputEditText>(R.id.editPassword)

        val editConfirmPassword =
            view.findViewById<TextInputEditText>(R.id.editConfirmPassword)

        btnAuth.setOnClickListener {

            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()
            val confirmPassword =
                editConfirmPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Rellena email y contraseña",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (modoRegistro) {

                val nombre = editNombre.text.toString().trim()

                if (nombre.isEmpty()) {

                    Toast.makeText(
                        requireContext(),
                        "Escribe tu nombre",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                if (password != confirmPassword) {

                    Toast.makeText(
                        requireContext(),
                        "Las contraseñas no coinciden",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                registrarUsuario(nombre, email, password)

            } else {

                iniciarSesion(email, password)
            }
        }

        txtCambiarModo.setOnClickListener {

            modoRegistro = !modoRegistro

            if (modoRegistro) {

                layoutNombre.visibility = View.VISIBLE
                layoutConfirmPassword.visibility = View.VISIBLE

                btnAuth.text = "Registrarse"

                txtCambiarModo.text =
                    "¿Ya tienes cuenta? Inicia sesión"

            } else {

                layoutNombre.visibility = View.GONE
                layoutConfirmPassword.visibility = View.GONE

                btnAuth.text = "Iniciar sesión"

                txtCambiarModo.text =
                    "¿No tienes cuenta? Regístrate"
            }
        }
    }

    private fun registrarUsuario(
        nombre: String,
        email: String,
        password: String
    ) {

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {

                if (it.isSuccessful) {

                    val uid = auth.currentUser?.uid ?: ""

                    val prefs =
                        requireContext().getSharedPreferences(
                            "mihucha_prefs",
                            0
                        )

                    val simbolo =
                        prefs.getString("divisaSimbolo", "€")

                    val codigo =
                        prefs.getString("divisaCodigo", "EUR")

                    val usuarioMap = hashMapOf(
                        "nombre" to nombre,
                        "email" to email,
                        "divisaCodigo" to codigo,
                        "divisaSimbolo" to simbolo
                    )

                    FirebaseDatabase.getInstance()
                        .reference
                        .child("usuarios")
                        .child(uid)
                        .setValue(usuarioMap)

                    prefs.edit()
                        .putString("nombreUsuario", nombre)
                        .apply()

                    Toast.makeText(
                        requireContext(),
                        "Cuenta creada 😎",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController()
                        .navigate(R.id.action_authFragment_to_homeFragment)

                } else {

                    Toast.makeText(
                        requireContext(),
                        it.exception?.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun iniciarSesion(
        email: String,
        password: String
    ) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {

                if (it.isSuccessful) {

                    val uid = auth.currentUser?.uid ?: ""

                    FirebaseDatabase.getInstance()
                        .reference
                        .child("usuarios")
                        .child(uid)
                        .get()
                        .addOnSuccessListener { snapshot ->

                            val nombre =
                                snapshot.child("nombre")
                                    .value.toString()

                            val simbolo =
                                snapshot.child("divisaSimbolo")
                                    .value.toString()

                            val codigo =
                                snapshot.child("divisaCodigo")
                                    .value.toString()

                            requireContext()
                                .getSharedPreferences(
                                    "mihucha_prefs",
                                    0
                                )
                                .edit()
                                .putString("nombreUsuario", nombre)
                                .putString("divisaSimbolo", simbolo)
                                .putString("divisaCodigo", codigo)
                                .apply()

                            Toast.makeText(
                                requireContext(),
                                "Bienvenida 😎",
                                Toast.LENGTH_SHORT
                            ).show()

                            findNavController()
                                .navigate(R.id.action_authFragment_to_homeFragment)
                        }

                } else {

                    Toast.makeText(
                        requireContext(),
                        "Correo o contraseña incorrectos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}