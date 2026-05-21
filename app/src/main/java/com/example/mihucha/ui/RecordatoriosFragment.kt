package com.example.mihucha.ui

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mihucha.R
import com.example.mihucha.receiver.RecordatorioReceiver
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Calendar

class RecordatoriosFragment : Fragment() {

    private lateinit var layoutLista: LinearLayout

    private lateinit var auth: FirebaseAuth

    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_recordatorios,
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

        database =
            FirebaseDatabase
                .getInstance()
                .reference

        layoutLista =
            view.findViewById(R.id.layoutListaRecordatorios)

        val btnNuevo =
            view.findViewById<TextView>(R.id.btnNuevoRecordatorio)

        btnNuevo.setOnClickListener {
            mostrarDialogo()
        }

        cargarRecordatorios()
    }

    private fun mostrarDialogo() {

        val layout =
            LinearLayout(requireContext())

        layout.orientation =
            LinearLayout.VERTICAL

        layout.setPadding(50, 30, 50, 10)

        val inputTitulo =
            EditText(requireContext())

        inputTitulo.hint =
            "Ej: Pagar Netflix"

        val txtFecha =
            TextView(requireContext())

        txtFecha.text =
            "Seleccionar fecha 📅"

        txtFecha.textSize =
            16f

        txtFecha.setPadding(0, 40, 0, 20)

        var fechaSeleccionada = ""

        txtFecha.setOnClickListener {

            val calendar =
                Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->

                    fechaSeleccionada =
                        "$day/${month + 1}/$year"

                    txtFecha.text =
                        fechaSeleccionada
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        layout.addView(inputTitulo)
        layout.addView(txtFecha)

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Nuevo recordatorio")
            .setView(layout)

            .setPositiveButton("Guardar") { _, _ ->

                val texto =
                    inputTitulo.text.toString().trim()

                if (
                    texto.isEmpty() ||
                    fechaSeleccionada.isEmpty()
                ) {

                    Toast.makeText(
                        requireContext(),
                        "Completa todos los campos",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setPositiveButton
                }

                guardarRecordatorio(
                    texto,
                    fechaSeleccionada
                )
            }

            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarRecordatorio(
        texto: String,
        fecha: String
    ) {

        val uid =
            auth.currentUser?.uid ?: return

        val id =
            database
                .child("recordatorios")
                .child(uid)
                .push()
                .key
                ?: return

        val recordatorio =
            hashMapOf(
                "id" to id,
                "texto" to texto,
                "fecha" to fecha
            )

        database
            .child("recordatorios")
            .child(uid)
            .child(id)
            .setValue(recordatorio)

        // NOTIFICACIÓN

        val calendar =
            Calendar.getInstance()

        // PARA PROBAR → 10 SEGUNDOS
        calendar.timeInMillis =
            System.currentTimeMillis() + 10000

        val intent =
            Intent(
                requireContext(),
                RecordatorioReceiver::class.java
            )

        intent.putExtra(
            "texto",
            texto
        )

        val pendingIntent =
            PendingIntent.getBroadcast(
                requireContext(),
                id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val alarmManager =
            requireContext().getSystemService(
                AlarmManager::class.java
            )

        @SuppressLint("ScheduleExactAlarm")
        alarmManager?.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )

        Toast.makeText(
            requireContext(),
            "Recordatorio guardado ⏰",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun cargarRecordatorios() {

        val uid =
            auth.currentUser?.uid ?: return

        database
            .child("recordatorios")
            .child(uid)
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    val txtSin =
                        view?.findViewById<TextView>(
                            R.id.txtSinRecordatorios
                        )

                    layoutLista.removeAllViews()

                    if (!snapshot.exists()) {

                        txtSin?.visibility = View.VISIBLE

                        return
                    }

                    txtSin?.visibility = View.GONE

                    for (item in snapshot.children) {

                        val id =
                            item.child("id")
                                .getValue(String::class.java)
                                ?: ""

                        val texto =
                            item.child("texto")
                                .getValue(String::class.java)
                                ?: ""

                        val fecha =
                            item.child("fecha")
                                .getValue(String::class.java)
                                ?: ""

                        crearCard(
                            id,
                            texto,
                            fecha
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }

    private fun crearCard(
        id: String,
        texto: String,
        fecha: String
    ) {

        val card =
            LinearLayout(requireContext())

        card.orientation =
            LinearLayout.VERTICAL

        card.setPadding(40, 35, 40, 35)

        card.setBackgroundResource(
            R.drawable.card_white
        )

        card.elevation = 6f

        val params =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        params.setMargins(0, 0, 0, 30)

        card.layoutParams = params

        val txtTitulo =
            TextView(requireContext())

        txtTitulo.text =
            "⏰ $texto"

        txtTitulo.textSize =
            17f

        txtTitulo.setTextColor(
            Color.parseColor("#2B2B2B")
        )

        txtTitulo.typeface =
            resources.getFont(R.font.poppins_bold)

        val txtFecha =
            TextView(requireContext())

        txtFecha.text =
            fecha

        txtFecha.textSize =
            14f

        txtFecha.setPadding(0, 10, 0, 0)

        txtFecha.setTextColor(
            Color.parseColor("#888888")
        )

        txtFecha.typeface =
            resources.getFont(R.font.poppins_regular)

        card.addView(txtTitulo)
        card.addView(txtFecha)

        card.setOnLongClickListener {

            database
                .child("recordatorios")
                .child(auth.currentUser!!.uid)
                .child(id)
                .removeValue()

            Toast.makeText(
                requireContext(),
                "Recordatorio eliminado 🗑",
                Toast.LENGTH_SHORT
            ).show()

            true
        }

        layoutLista.addView(card)
    }
}