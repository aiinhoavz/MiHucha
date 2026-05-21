package com.example.mihucha.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mihucha.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class TransaccionesFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_transacciones,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        database = FirebaseDatabase
            .getInstance()
            .reference
    }

    override fun onResume() {
        super.onResume()
        cargarTransacciones()
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    private fun cargarTransacciones() {

        val view = view ?: return

        val txtSinTransacciones =
            view.findViewById<TextView>(R.id.txtSinTransacciones)

        val layoutLista =
            view.findViewById<LinearLayout>(R.id.layoutListaTransacciones)

        layoutLista.removeAllViews()

        val uid =
            auth.currentUser?.uid ?: return

        database
            .child("usuarios")
            .child(uid)
            .get()
            .addOnSuccessListener { usuarioSnapshot ->

                val simbolo =
                    usuarioSnapshot
                        .child("divisaSimbolo")
                        .getValue(String::class.java)
                        ?: "€"

                database
                    .child("transacciones")
                    .child(uid)
                    .addValueEventListener(object : ValueEventListener {

                        override fun onDataChange(snapshot: DataSnapshot) {

                            layoutLista.removeAllViews()

                            if (!snapshot.exists()) {

                                txtSinTransacciones.visibility =
                                    View.VISIBLE

                                layoutLista.visibility =
                                    View.GONE

                                return
                            }

                            txtSinTransacciones.visibility =
                                View.GONE

                            layoutLista.visibility =
                                View.VISIBLE

                            val lista =
                                mutableListOf<DataSnapshot>()

                            for (transaccionSnapshot in snapshot.children) {
                                lista.add(transaccionSnapshot)
                            }

                            for (i in lista.indices.reversed()) {

                                val item = lista[i]

                                val id =
                                    item.child("id")
                                        .getValue(String::class.java)
                                        ?: ""

                                val categoria =
                                    item.child("categoria")
                                        .getValue(String::class.java)
                                        ?: ""

                                val tipo =
                                    item.child("tipo")
                                        .getValue(String::class.java)
                                        ?: ""

                                val fecha =
                                    item.child("fecha")
                                        .getValue(String::class.java)
                                        ?: ""

                                val repeticion =
                                    item.child("repeticion")
                                        .getValue(String::class.java)
                                        ?: "Nunca"

                                val cantidad =
                                    item.child("cantidad")
                                        .getValue(Double::class.java)
                                        ?: 0.0

                                val card =
                                    LinearLayout(requireContext())

                                card.orientation =
                                    LinearLayout.VERTICAL

                                card.setPadding(
                                    dp(16),
                                    dp(14),
                                    dp(16),
                                    dp(14)
                                )

                                card.setBackgroundResource(
                                    R.drawable.card_white
                                )

                                card.elevation =
                                    dp(4).toFloat()

                                val paramsCard =
                                    LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                    )

                                paramsCard.setMargins(
                                    0,
                                    0,
                                    0,
                                    dp(14)
                                )

                                card.layoutParams =
                                    paramsCard

                                val filaTop =
                                    LinearLayout(requireContext())

                                filaTop.orientation =
                                    LinearLayout.HORIZONTAL

                                filaTop.gravity =
                                    Gravity.CENTER_VERTICAL

                                val txtCategoria =
                                    TextView(requireContext())

                                txtCategoria.text =
                                    categoria

                                txtCategoria.textSize =
                                    16f

                                txtCategoria.setTextColor(
                                    Color.parseColor("#2B2B2B")
                                )

                                txtCategoria.typeface =
                                    resources.getFont(
                                        R.font.poppins_bold
                                    )

                                txtCategoria.layoutParams =
                                    LinearLayout.LayoutParams(
                                        0,
                                        LinearLayout.LayoutParams.WRAP_CONTENT,
                                        1f
                                    )

                                val txtCantidad =
                                    TextView(requireContext())

                                txtCantidad.textSize =
                                    16f

                                txtCantidad.typeface =
                                    resources.getFont(
                                        R.font.poppins_bold
                                    )

                                if (tipo == "Gasto") {

                                    txtCantidad.text =
                                        "-%.2f %s".format(
                                            cantidad,
                                            simbolo
                                        )

                                    txtCantidad.setTextColor(
                                        Color.parseColor("#E96A9A")
                                    )

                                } else {

                                    txtCantidad.text =
                                        "+%.2f %s".format(
                                            cantidad,
                                            simbolo
                                        )

                                    txtCantidad.setTextColor(
                                        Color.parseColor("#4CAF50")
                                    )
                                }

                                val txtFecha =
                                    TextView(requireContext())

                                txtFecha.text =
                                    fecha

                                txtFecha.textSize =
                                    13f

                                txtFecha.setTextColor(
                                    Color.parseColor("#888888")
                                )

                                txtFecha.typeface =
                                    resources.getFont(
                                        R.font.poppins_regular
                                    )

                                txtFecha.setPadding(
                                    0,
                                    dp(6),
                                    0,
                                    0
                                )

                                val txtRepeticion =
                                    TextView(requireContext())

                                txtRepeticion.text =
                                    "📅 $repeticion"

                                txtRepeticion.textSize =
                                    12f

                                txtRepeticion.setTextColor(
                                    Color.parseColor("#B57EDC")
                                )

                                txtRepeticion.typeface =
                                    resources.getFont(
                                        R.font.poppins_bold
                                    )

                                txtRepeticion.setPadding(
                                    0,
                                    dp(4),
                                    0,
                                    0
                                )

                                filaTop.addView(txtCategoria)
                                filaTop.addView(txtCantidad)

                                card.addView(filaTop)
                                card.addView(txtFecha)

                                if (repeticion != "Nunca") {
                                    card.addView(txtRepeticion)
                                }

                                card.setOnClickListener {

                                    android.app.AlertDialog.Builder(
                                        requireContext()
                                    )
                                        .setTitle(categoria)
                                        .setItems(
                                            arrayOf(
                                                "✏ Editar",
                                                "🗑 Borrar"
                                            )
                                        ) { _, which ->

                                            when (which) {

                                                0 -> {

                                                    val layoutEditar =
                                                        LinearLayout(requireContext())

                                                    layoutEditar.orientation =
                                                        LinearLayout.VERTICAL

                                                    layoutEditar.setPadding(
                                                        50,
                                                        30,
                                                        50,
                                                        10
                                                    )

                                                    // CATEGORÍA

                                                    val inputCategoria =
                                                        EditText(requireContext())

                                                    inputCategoria.hint =
                                                        "Categoría"

                                                    inputCategoria.setText(categoria)

                                                    // CANTIDAD

                                                    val inputCantidad =
                                                        EditText(requireContext())

                                                    inputCantidad.hint =
                                                        "Cantidad"

                                                    inputCantidad.setText(
                                                        cantidad.toString()
                                                    )

                                                    // FECHA

                                                    val inputFecha =
                                                        EditText(requireContext())

                                                    inputFecha.hint =
                                                        "Fecha"

                                                    inputFecha.setText(fecha)

                                                    // TIPO

                                                    val inputTipo =
                                                        EditText(requireContext())

                                                    inputTipo.hint =
                                                        "Tipo"

                                                    inputTipo.setText(tipo)

                                                    layoutEditar.addView(inputCategoria)
                                                    layoutEditar.addView(inputCantidad)
                                                    layoutEditar.addView(inputFecha)
                                                    layoutEditar.addView(inputTipo)

                                                    android.app.AlertDialog.Builder(
                                                        requireContext()
                                                    )
                                                        .setTitle("Editar transacción ✏")
                                                        .setView(layoutEditar)

                                                        .setPositiveButton(
                                                            "Guardar"
                                                        ) { _, _ ->

                                                            val nuevaCategoria =
                                                                inputCategoria.text.toString()

                                                            val nuevaFecha =
                                                                inputFecha.text.toString()

                                                            val nuevoTipo =
                                                                inputTipo.text.toString()

                                                            val nuevaCantidad =
                                                                inputCantidad.text
                                                                    .toString()
                                                                    .toDoubleOrNull()

                                                            if (
                                                                nuevaCantidad != null &&
                                                                nuevaCantidad > 0
                                                            ) {

                                                                database
                                                                    .child("transacciones")
                                                                    .child(uid)
                                                                    .child(id)
                                                                    .child("categoria")
                                                                    .setValue(nuevaCategoria)

                                                                database
                                                                    .child("transacciones")
                                                                    .child(uid)
                                                                    .child(id)
                                                                    .child("fecha")
                                                                    .setValue(nuevaFecha)

                                                                database
                                                                    .child("transacciones")
                                                                    .child(uid)
                                                                    .child(id)
                                                                    .child("tipo")
                                                                    .setValue(nuevoTipo)

                                                                database
                                                                    .child("transacciones")
                                                                    .child(uid)
                                                                    .child(id)
                                                                    .child("cantidad")
                                                                    .setValue(nuevaCantidad)

                                                                Toast.makeText(
                                                                    requireContext(),
                                                                    "Transacción editada 😎",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        }

                                                        .setNegativeButton(
                                                            "Cancelar",
                                                            null
                                                        )
                                                        .show()
                                                }

                                                1 -> {

                                                    val uidActual =
                                                        auth.currentUser?.uid

                                                    if (uidActual == null) {

                                                        Toast.makeText(
                                                            requireContext(),
                                                            "Error de sesión",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        return@setItems
                                                    }

                                                    database
                                                        .child("transacciones")
                                                        .child(uidActual)
                                                        .child(id)
                                                        .removeValue()
                                                        .addOnSuccessListener {

                                                            Toast.makeText(
                                                                requireContext(),
                                                                "Transacción borrada 🗑",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                        .addOnFailureListener {

                                                            Toast.makeText(
                                                                requireContext(),
                                                                "Error al borrar",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                }
                                            }
                                        }
                                        .show()
                                }

                                card.alpha = 0f

                                card.animate()
                                    .alpha(1f)
                                    .setDuration(500)
                                    .start()

                                layoutLista.addView(card)
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {

                        }
                    })
            }
    }
}