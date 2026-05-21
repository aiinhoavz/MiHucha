package com.example.mihucha.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddTransactionFragment : Fragment() {

    private var tipo = "Ingreso"
    private var repeticion = "Nunca"
    private var categoria = "Salario"
    private var simbolo = "€"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_transaction,
            container,
            false
        )
    }

    override fun onResume() {
        super.onResume()

        val prefs =
            requireContext().getSharedPreferences(
                "mihucha_prefs",
                0
            )

        categoria =
            prefs.getString(
                "categoriaSeleccionada",
                "Salario"
            ) ?: "Salario"

        view?.findViewById<TextView>(
            R.id.txtCategoria
        )?.text = "$categoria  ›"
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val uid =
            FirebaseAuth.getInstance()
                .currentUser
                ?.uid

        if (uid == null) {

            Toast.makeText(
                requireContext(),
                "Sesión expirada",
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigate(
                R.id.authFragment
            )

            return
        }

        val database =
            FirebaseDatabase.getInstance().reference

        database.child("usuarios")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                simbolo =
                    snapshot.child("divisaSimbolo")
                        .getValue(String::class.java)
                        ?: "€"

                val editCantidad =
                    view.findViewById<EditText>(
                        R.id.editCantidad
                    )

                editCantidad.hint =
                    "0,00 $simbolo"
            }

        val btnCerrar =
            view.findViewById<TextView>(
                R.id.btnCerrar
            )

        val btnGuardar =
            view.findViewById<TextView>(
                R.id.btnGuardar
            )

        val btnGasto =
            view.findViewById<TextView>(
                R.id.btnGasto
            )

        val btnIngreso =
            view.findViewById<TextView>(
                R.id.btnIngreso
            )

        val btnTransferencia =
            view.findViewById<TextView>(
                R.id.btnTransferencia
            )

        val editCantidad =
            view.findViewById<EditText>(
                R.id.editCantidad
            )

        val layoutCategoria =
            view.findViewById<LinearLayout>(
                R.id.layoutCategoria
            )

        val layoutFecha =
            view.findViewById<LinearLayout>(
                R.id.layoutFecha
            )

        val txtFecha =
            view.findViewById<TextView>(
                R.id.txtFecha
            )

        val txtRepeticion =
            view.findViewById<TextView>(
                R.id.txtRepeticion
            )

        val chipNunca =
            view.findViewById<TextView>(
                R.id.chipNunca
            )

        val chipDiario =
            view.findViewById<TextView>(
                R.id.chipDiario
            )

        val chipSemanal =
            view.findViewById<TextView>(
                R.id.chipSemanal
            )

        val chipMensual =
            view.findViewById<TextView>(
                R.id.chipMensual
            )

        val chipAnual =
            view.findViewById<TextView>(
                R.id.chipAnual
            )

        btnCerrar.setOnClickListener {

            findNavController()
                .popBackStack()
        }

        layoutCategoria.setOnClickListener {

            findNavController().navigate(
                R.id.action_addTransactionFragment_to_categoriaFragment
            )
        }

        btnGasto.setOnClickListener {

            tipo = "Gasto"

            btnGasto.setBackgroundResource(
                R.drawable.chip_pink
            )

            btnIngreso.setBackgroundResource(
                R.drawable.chip_white
            )

            btnTransferencia.setBackgroundResource(
                R.drawable.chip_white
            )
        }

        btnIngreso.setOnClickListener {

            tipo = "Ingreso"

            btnIngreso.setBackgroundResource(
                R.drawable.chip_pink
            )

            btnGasto.setBackgroundResource(
                R.drawable.chip_white
            )

            btnTransferencia.setBackgroundResource(
                R.drawable.chip_white
            )
        }

        btnTransferencia.setOnClickListener {

            tipo = "Transferencia"

            btnTransferencia.setBackgroundResource(
                R.drawable.chip_pink
            )

            btnGasto.setBackgroundResource(
                R.drawable.chip_white
            )

            btnIngreso.setBackgroundResource(
                R.drawable.chip_white
            )
        }

        layoutFecha.setOnClickListener {

            val calendar =
                Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->

                    txtFecha.text =
                        "$day/${month + 1}/$year ›"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        fun seleccionarRepeticion(
            valor: String
        ) {

            repeticion = valor

            txtRepeticion.text =
                "$valor ⌄"

            chipNunca.setBackgroundResource(
                if (valor == "Nunca")
                    R.drawable.chip_pink
                else
                    R.drawable.chip_white
            )

            chipDiario.setBackgroundResource(
                if (valor == "Diario")
                    R.drawable.chip_pink
                else
                    R.drawable.chip_white
            )

            chipSemanal.setBackgroundResource(
                if (valor == "Semanal")
                    R.drawable.chip_pink
                else
                    R.drawable.chip_white
            )

            chipMensual.setBackgroundResource(
                if (valor == "Mensual")
                    R.drawable.chip_pink
                else
                    R.drawable.chip_white
            )

            chipAnual.setBackgroundResource(
                if (valor == "Anual")
                    R.drawable.chip_pink
                else
                    R.drawable.chip_white
            )
        }

        txtRepeticion.setOnClickListener {

            val opciones =
                arrayOf(
                    "Nunca",
                    "Diario",
                    "Semanal",
                    "Mensual",
                    "Anual"
                )

            android.app.AlertDialog.Builder(
                requireContext()
            )
                .setTitle("Repetición")
                .setItems(opciones) { _, which ->

                    seleccionarRepeticion(
                        opciones[which]
                    )
                }
                .show()
        }

        chipNunca.setOnClickListener {
            seleccionarRepeticion("Nunca")
        }

        chipDiario.setOnClickListener {
            seleccionarRepeticion("Diario")
        }

        chipSemanal.setOnClickListener {
            seleccionarRepeticion("Semanal")
        }

        chipMensual.setOnClickListener {
            seleccionarRepeticion("Mensual")
        }

        chipAnual.setOnClickListener {
            seleccionarRepeticion("Anual")
        }

        btnGuardar.setOnClickListener {

            val cantidadTexto =
                editCantidad.text.toString()
                    .replace(simbolo, "")
                    .replace("€", "")
                    .replace("$", "")
                    .replace("R$", "")
                    .replace("CHF", "")
                    .replace("S/", "")
                    .replace("£", "")
                    .replace("¥", "")
                    .replace(",", ".")
                    .trim()

            val cantidad =
                cantidadTexto.toFloatOrNull()

            if (
                cantidad == null ||
                cantidad <= 0f
            ) {

                Toast.makeText(
                    requireContext(),
                    "Introduce una cantidad válida",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val transaccionId =
                database
                    .child("transacciones")
                    .child(uid)
                    .push()
                    .key
                    ?: return@setOnClickListener

            val fechaFinal =
                txtFecha.text.toString()
                    .replace("›", "")
                    .trim()

            val nuevaTransaccion =
                hashMapOf(
                    "id" to transaccionId,
                    "tipo" to tipo,
                    "categoria" to categoria,
                    "cantidad" to cantidad,
                    "repeticion" to repeticion,
                    "fecha" to fechaFinal,
                    "simbolo" to simbolo
                )

            database
                .child("transacciones")
                .child(uid)
                .child(transaccionId)
                .setValue(nuevaTransaccion)
                .addOnSuccessListener {

                    Toast.makeText(
                        requireContext(),
                        "Transacción guardada 😎",
                        Toast.LENGTH_SHORT
                    ).show()

                    findNavController()
                        .popBackStack()
                }
                .addOnFailureListener {

                    Toast.makeText(
                        requireContext(),
                        "Error al guardar",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }
}