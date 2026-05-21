package com.example.mihucha.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AjustesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_ajustes,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val btnVolver =
            view.findViewById<TextView>(R.id.btnVolver)

        val txtNombre =
            view.findViewById<TextView>(R.id.txtNombre)

        val txtEmail =
            view.findViewById<TextView>(R.id.txtEmail)

        val txtDivisa =
            view.findViewById<TextView>(R.id.txtDivisa)

        val btnCerrarSesion =
            view.findViewById<Button>(R.id.btnCerrarSesion)

        btnVolver.setOnClickListener {

            findNavController().popBackStack()
        }

        val uid =
            FirebaseAuth.getInstance()
                .currentUser
                ?.uid
                ?: return

        val database =
            FirebaseDatabase.getInstance()
                .reference

        database
            .child("usuarios")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val nombre =
                    snapshot.child("nombre")
                        .value
                        .toString()

                val email =
                    snapshot.child("email")
                        .value
                        .toString()

                val codigo =
                    snapshot.child("divisaCodigo")
                        .value
                        .toString()

                val simbolo =
                    snapshot.child("divisaSimbolo")
                        .value
                        .toString()

                txtNombre.text = nombre
                txtEmail.text = email
                txtDivisa.text = "$codigo $simbolo"

                txtDivisa.setTextColor(
                    Color.parseColor("#E96A9A")
                )
            }

        // CAMBIAR DIVISA

        txtDivisa.setOnClickListener {

            val monedas = arrayOf(
                "EUR €",
                "USD $",
                "GBP £",
                "JPY ¥",
                "ARS $",
                "BRL R$"
            )

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Selecciona una divisa")
                .setItems(monedas) { _, which ->

                    val seleccion =
                        monedas[which]

                    val codigo =
                        seleccion.split(" ")[0]

                    val simbolo =
                        seleccion.split(" ")[1]

                    database
                        .child("usuarios")
                        .child(uid)
                        .child("divisaCodigo")
                        .setValue(codigo)

                    database
                        .child("usuarios")
                        .child(uid)
                        .child("divisaSimbolo")
                        .setValue(simbolo)

                    txtDivisa.text =
                        "$codigo $simbolo"
                }
                .show()
        }

        // CERRAR SESIÓN

        btnCerrarSesion.setOnClickListener {

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Cerrar sesión")
                .setMessage("¿Seguro que quieres cerrar sesión?")
                .setPositiveButton("Sí") { _, _ ->

                    FirebaseAuth
                        .getInstance()
                        .signOut()

                    findNavController().navigate(
                        R.id.authFragment
                    )
                }

                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}