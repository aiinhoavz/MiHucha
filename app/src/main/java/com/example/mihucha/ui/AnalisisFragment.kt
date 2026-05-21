package com.example.mihucha.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mihucha.R
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Calendar
import com.example.mihucha.utils.PdfHelper

class AnalisisFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_analisis,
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

        cargarAnalisis()
    }

    private fun cargarAnalisis() {

        val view = view ?: return

        val txtIngresos =
            view.findViewById<TextView>(R.id.txtIngresosAnalisis)

        val txtGastos =
            view.findViewById<TextView>(R.id.txtGastosAnalisis)

        val txtBalance =
            view.findViewById<TextView>(R.id.txtBalance)

        val txtTotalTransacciones =
            view.findViewById<TextView>(R.id.txtTotalTransacciones)

        val txtMayorCategoria =
            view.findViewById<TextView>(R.id.txtMayorCategoria)

        val txtConsejoIA =
            view.findViewById<TextView>(R.id.txtConsejoIA)

        val btnExportarPDF =
            view.findViewById<TextView>(R.id.btnExportarPDF)

        val pieChart =
            view.findViewById<PieChart>(R.id.pieChart)

        val barChart =
            view.findViewById<BarChart>(R.id.barChart)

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

                            val mesActual =
                                Calendar.getInstance().get(Calendar.MONTH) + 1

                            val añoActual =
                                Calendar.getInstance().get(Calendar.YEAR)

                            var ingresos = 0.0
                            var gastos = 0.0
                            var total = 0

                            val categorias =
                                mutableMapOf<String, Double>()

                            for (item in snapshot.children) {

                                val tipo =
                                    item.child("tipo")
                                        .getValue(String::class.java)
                                        ?: ""

                                val categoria =
                                    item.child("categoria")
                                        .getValue(String::class.java)
                                        ?: ""

                                val cantidad =
                                    item.child("cantidad")
                                        .getValue(Double::class.java)
                                        ?: 0.0

                                val fecha =
                                    item.child("fecha")
                                        .getValue(String::class.java)
                                        ?: ""

                                val partes =
                                    fecha.split("/")

                                if (partes.size == 3) {

                                    val mes =
                                        partes[1].toIntOrNull()

                                    val año =
                                        partes[2].toIntOrNull()

                                    if (
                                        mes == mesActual &&
                                        año == añoActual
                                    ) {

                                        total++

                                        if (tipo == "Ingreso") {
                                            ingresos += cantidad
                                        }

                                        if (tipo == "Gasto") {

                                            gastos += cantidad

                                            categorias[categoria] =
                                                (categorias[categoria] ?: 0.0) + cantidad
                                        }
                                    }
                                }
                            }

                            val balance =
                                ingresos - gastos

                            txtIngresos.text =
                                "%.2f %s".format(
                                    ingresos,
                                    simbolo
                                )

                            txtGastos.text =
                                "%.2f %s".format(
                                    gastos,
                                    simbolo
                                )

                            txtBalance.text =
                                "%.2f %s".format(
                                    balance,
                                    simbolo
                                )
                            if (balance >= 0) {

                                txtBalance.setTextColor(
                                    Color.parseColor("#4CAF50")
                                )

                            } else {

                                txtBalance.setTextColor(
                                    Color.parseColor("#E96A9A")
                                )
                            }

                            txtTotalTransacciones.text =
                                "$total transacciones"

                            btnExportarPDF.setOnClickListener {

                                PdfHelper.generarPDF(
                                    requireContext(),
                                    txtIngresos.text.toString(),
                                    txtGastos.text.toString(),
                                    txtBalance.text.toString(),
                                    txtTotalTransacciones.text.toString(),
                                    txtMayorCategoria.text.toString()
                                )
                            }

                            if (categorias.isNotEmpty()) {

                                val mayor =
                                    categorias.maxByOrNull { it.value }

                                txtMayorCategoria.text =
                                    "Mayor gasto: ${mayor?.key}"

                                val categoriaTop =
                                    mayor?.key ?: ""

                                val consejo = when (categoriaTop) {

                                    "Restaurante" ->
                                        "✨ Estás gastando bastante en restaurantes 🍴"

                                    "Gasolina" ->
                                        "✨ Tus gastos en transporte son elevados 🚗"

                                    "Vivienda" ->
                                        "✨ La vivienda es tu gasto principal 🏠"

                                    "Viajes" ->
                                        "✨ Has invertido mucho en viajes ✈"

                                    else ->
                                        "✨ Sigue cuidando tus finanzas poco a poco"
                                }

                                txtConsejoIA.text = consejo

                                val entries =
                                    ArrayList<PieEntry>()

                                for ((categoria, totalCategoria) in categorias) {

                                    entries.add(
                                        PieEntry(
                                            totalCategoria.toFloat(),
                                            categoria
                                        )
                                    )
                                }

                                val dataSet =
                                    PieDataSet(entries, "")

                                dataSet.colors =
                                    listOf(
                                        Color.parseColor("#E96A9A"),
                                        Color.parseColor("#C58BFF"),
                                        Color.parseColor("#5FBBD3"),
                                        Color.parseColor("#F5B66A"),
                                        Color.parseColor("#5FD39A")
                                    )

                                dataSet.valueTextColor =
                                    Color.BLACK

                                dataSet.valueTextSize =
                                    10f

                                pieChart.setEntryLabelTextSize(10f)

                                pieChart.setUsePercentValues(true)

                                val data =
                                    PieData(dataSet)

                                pieChart.data =
                                    data

                                pieChart.description.isEnabled =
                                    false

                                pieChart.centerText =
                                    "Gastos"
                                pieChart.setHoleColor(Color.WHITE)

                                pieChart.setEntryLabelColor(Color.BLACK)

                                pieChart.legend.isEnabled = false

                                pieChart.setCenterTextSize(18f)

                                pieChart.animateY(1000)

                                pieChart.invalidate()

                            } else {

                                txtMayorCategoria.text =
                                    "Mayor gasto: -"
                            }

                            val barEntries =
                                ArrayList<BarEntry>()

                            barEntries.add(
                                BarEntry(
                                    0f,
                                    ingresos.toFloat()
                                )
                            )

                            barEntries.add(
                                BarEntry(
                                    1f,
                                    gastos.toFloat()
                                )
                            )

                            val barDataSet =
                                BarDataSet(
                                    barEntries,
                                    "Resumen"
                                )

                            barDataSet.colors =
                                listOf(
                                    Color.parseColor("#4CAF50"),
                                    Color.parseColor("#E96A9A")
                                )

                            barDataSet.valueTextSize =
                                14f

                            barDataSet.valueTextColor =
                                Color.BLACK

                            val barData =
                                BarData(barDataSet)

                            barChart.data =
                                barData

                            barChart.description.isEnabled =
                                false

                            barChart.axisRight.isEnabled =
                                false

                            barChart.xAxis.valueFormatter =
                                com.github.mikephil.charting.formatter.IndexAxisValueFormatter(
                                    listOf("Ingresos", "Gastos")
                                )

                            barChart.xAxis.granularity = 1f
                            barChart.description.isEnabled = false

                            barChart.legend.isEnabled = false

                            barChart.xAxis.setDrawGridLines(false)

                            barChart.axisLeft.setDrawGridLines(false)

                            barChart.axisRight.setDrawGridLines(false)

                            barChart.animateY(1000)

                            barChart.invalidate()
                        }

                        override fun onCancelled(error: DatabaseError) {

                        }
                    })
            }
    }
}