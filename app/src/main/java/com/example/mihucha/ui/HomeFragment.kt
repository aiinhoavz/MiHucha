package com.example.mihucha.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import org.json.JSONObject
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class HomeFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_home,
            container,
            false
        )
    }

    override fun onResume() {
        super.onResume()
        cargarDatosFirebase()
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        database =
            FirebaseDatabase
                .getInstance()
                .reference

        val fabAdd =
            view.findViewById<FloatingActionButton>(R.id.fabAdd)

        val btnVerTodas =
            view.findViewById<TextView>(R.id.btnVerTodas)

        // ANIMACIÓN FAB

        fabAdd.scaleX = 0f
        fabAdd.scaleY = 0f

        fabAdd.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setInterpolator(OvershootInterpolator())
            .setDuration(700)
            .start()

        btnVerTodas.setOnClickListener {

            findNavController().navigate(
                R.id.transaccionesFragment
            )
        }

        fabAdd.setOnClickListener {

            findNavController().navigate(
                R.id.action_homeFragment_to_addTransactionFragment
            )
        }

        cargarDatosFirebase()
    }

    private fun dp(valor: Int): Int {

        return (
                valor *
                        resources.displayMetrics.density
                ).toInt()
    }

    private fun formatearDinero(
        cantidad: Double,
        simbolo: String
    ): String {

        return "%.2f %s".format(
            cantidad,
            simbolo
        )
    }

    private fun cargarDatosFirebase() {

        val view = view ?: return

        val txtSaludo =
            view.findViewById<TextView>(R.id.txtSaludo)

        val txtSaldo =
            view.findViewById<TextView>(R.id.txtSaldo)

        val txtIngresos =
            view.findViewById<TextView>(R.id.txtIngresos)

        val txtGastos =
            view.findViewById<TextView>(R.id.txtGastos)

        val txtSinTransacciones =
            view.findViewById<TextView>(R.id.txtSinTransacciones)

        val layoutLista =
            view.findViewById<LinearLayout>(R.id.layoutListaTransacciones)

        val pieChart =
            view.findViewById<PieChart>(R.id.pieChart)

        val uid =
            auth.currentUser?.uid ?: return

        database
            .child("usuarios")
            .child(uid)
            .get()
            .addOnSuccessListener { usuarioSnapshot ->

                val nombre =
                    usuarioSnapshot
                        .child("nombre")
                        .getValue(String::class.java)
                        ?: "Usuario"

                val simbolo =
                    usuarioSnapshot
                        .child("divisaSimbolo")
                        .getValue(String::class.java)
                        ?: "€"

                txtSaludo.text =
                    "Hola, $nombre 👋"

                database
                    .child("transacciones")
                    .child(uid)
                    .addListenerForSingleValueEvent(object :
                        ValueEventListener {

                        override fun onDataChange(snapshot: DataSnapshot) {

                            layoutLista.removeAllViews()

                            var ingresos = 0.0
                            var gastos = 0.0

                            val lista =
                                mutableListOf<JSONObject>()

                            for (transaccionSnapshot in snapshot.children) {

                                val categoria =
                                    transaccionSnapshot
                                        .child("categoria")
                                        .getValue(String::class.java)
                                        ?: ""

                                val tipo =
                                    transaccionSnapshot
                                        .child("tipo")
                                        .getValue(String::class.java)
                                        ?: ""

                                val fecha =
                                    transaccionSnapshot
                                        .child("fecha")
                                        .getValue(String::class.java)
                                        ?: ""

                                val cantidad =
                                    transaccionSnapshot
                                        .child("cantidad")
                                        .getValue(Double::class.java)
                                        ?: 0.0

                                val json =
                                    JSONObject()

                                json.put("categoria", categoria)
                                json.put("tipo", tipo)
                                json.put("fecha", fecha)
                                json.put("cantidad", cantidad)

                                lista.add(json)

                                if (tipo == "Ingreso") {
                                    ingresos += cantidad
                                }

                                if (tipo == "Gasto") {
                                    gastos += cantidad
                                }
                            }

                            val saldo =
                                ingresos - gastos

                            txtSaldo.text =
                                formatearDinero(
                                    saldo,
                                    simbolo
                                )

                            if (saldo >= 0) {

                                txtSaldo.setTextColor(
                                    Color.parseColor("#4CAF50")
                                )

                            } else {

                                txtSaldo.setTextColor(
                                    Color.parseColor("#E96A9A")
                                )
                            }

                            txtIngresos.text =
                                formatearDinero(
                                    ingresos,
                                    simbolo
                                )

                            txtGastos.text =
                                formatearDinero(
                                    gastos,
                                    simbolo
                                )

                            // GRAFICO

                            val entries =
                                arrayListOf<PieEntry>()

                            if (ingresos > 0) {

                                entries.add(
                                    PieEntry(
                                        ingresos.toFloat(),
                                        "Ingresos"
                                    )
                                )
                            }

                            if (gastos > 0) {

                                entries.add(
                                    PieEntry(
                                        gastos.toFloat(),
                                        "Gastos"
                                    )
                                )
                            }

                            val dataSet =
                                PieDataSet(
                                    entries,
                                    ""
                                )

                            dataSet.colors =
                                listOf(
                                    Color.parseColor("#4CAF50"),
                                    Color.parseColor("#E96A9A")
                                )

                            dataSet.valueTextSize =
                                13f

                            val data =
                                PieData(dataSet)

                            pieChart.data =
                                data

                            pieChart.description.isEnabled =
                                false

                            pieChart.centerText =
                                "MiHucha"

                            pieChart.setCenterTextSize(18f)

                            pieChart.legend.isEnabled =
                                false

                            pieChart.animateY(1400)

                            pieChart.invalidate()

                            // TRANSACCIONES

                            if (lista.isEmpty()) {

                                txtSinTransacciones.visibility =
                                    View.VISIBLE

                                layoutLista.visibility =
                                    View.GONE

                            } else {

                                txtSinTransacciones.visibility =
                                    View.GONE

                                layoutLista.visibility =
                                    View.VISIBLE

                                val ultimas =
                                    lista.takeLast(5).reversed()

                                for (item in ultimas) {

                                    val categoria =
                                        item.getString("categoria")

                                    val cantidad =
                                        item.getDouble("cantidad")

                                    val tipo =
                                        item.getString("tipo")

                                    val fecha =
                                        item.getString("fecha")

                                    val card =
                                        LinearLayout(requireContext())

                                    card.orientation =
                                        LinearLayout.HORIZONTAL

                                    card.gravity =
                                        Gravity.CENTER_VERTICAL

                                    card.setPadding(
                                        dp(14),
                                        0,
                                        dp(14),
                                        0
                                    )

                                    card.setBackgroundResource(
                                        R.drawable.card_white
                                    )

                                    card.elevation =
                                        dp(4).toFloat()

                                    val paramsCard =
                                        LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            dp(65)
                                        )

                                    paramsCard.setMargins(
                                        0,
                                        0,
                                        0,
                                        dp(12)
                                    )

                                    card.layoutParams =
                                        paramsCard

                                    // ANIMACIÓN

                                    card.alpha = 0f

                                    card.animate()
                                        .alpha(1f)
                                        .setDuration(600)
                                        .start()

                                    val txtCategoria =
                                        TextView(requireContext())

                                    txtCategoria.text =
                                        categoria

                                    txtCategoria.textSize =
                                        15f

                                    txtCategoria.setTextColor(
                                        Color.parseColor("#2B2B2B")
                                    )

                                    txtCategoria.typeface =
                                        resources.getFont(R.font.poppins_regular)

                                    val txtCantidad =
                                        TextView(requireContext())

                                    txtCantidad.textSize =
                                        15f

                                    txtCantidad.typeface =
                                        resources.getFont(R.font.poppins_bold)

                                    if (tipo == "Gasto") {

                                        txtCantidad.text =
                                            "-${formatearDinero(cantidad, simbolo)}"

                                        txtCantidad.setTextColor(
                                            Color.parseColor("#E96A9A")
                                        )

                                    } else {

                                        txtCantidad.text =
                                            "+${formatearDinero(cantidad, simbolo)}"

                                        txtCantidad.setTextColor(
                                            Color.parseColor("#4CAF50")
                                        )
                                    }

                                    val layoutInfo =
                                        LinearLayout(requireContext())

                                    layoutInfo.orientation =
                                        LinearLayout.VERTICAL

                                    layoutInfo.layoutParams =
                                        LinearLayout.LayoutParams(
                                            0,
                                            LinearLayout.LayoutParams.WRAP_CONTENT,
                                            1f
                                        )

                                    val txtFecha =
                                        TextView(requireContext())

                                    txtFecha.text =
                                        fecha

                                    txtFecha.textSize =
                                        12f

                                    txtFecha.setTextColor(
                                        Color.parseColor("#888888")
                                    )

                                    txtFecha.typeface =
                                        resources.getFont(R.font.poppins_regular)

                                    layoutInfo.addView(txtCategoria)
                                    layoutInfo.addView(txtFecha)

                                    card.addView(layoutInfo)
                                    card.addView(txtCantidad)

                                    layoutLista.addView(card)
                                }
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {

                        }
                    })
            }
    }
}