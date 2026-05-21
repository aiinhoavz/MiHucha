package com.example.mihucha.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.android.material.textfield.TextInputEditText

class DivisaFragment : Fragment() {

    private val divisas = mapOf(
        "EUR" to "€",
        "USD" to "$",
        "GBP" to "£",
        "JPY" to "¥",
        "ARS" to "$",
        "BRL" to "R$",
        "MXN" to "$",
        "CHF" to "CHF",
        "CAD" to "$",
        "AUD" to "$",
        "CNY" to "¥",
        "COP" to "$",
        "CLP" to "$",
        "PEN" to "S/"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_divisa, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnSiguiente = view.findViewById<Button>(R.id.btnSiguiente)
        val editBuscar = view.findViewById<TextInputEditText>(R.id.editBuscar)
        val grupoDivisas = view.findViewById<RadioGroup>(R.id.grupoDivisas)

        val radios = mutableListOf<RadioButton>()

        for (i in 0 until grupoDivisas.childCount) {
            val radio = grupoDivisas.getChildAt(i)
            if (radio is RadioButton) {
                radios.add(radio)
            }
        }

        editBuscar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val texto = s.toString().lowercase().trim()

                radios.forEach { radio ->
                    radio.visibility =
                        if (radio.text.toString().lowercase().contains(texto)) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnSiguiente.setOnClickListener {
            val radioSeleccionadoId = grupoDivisas.checkedRadioButtonId

            if (radioSeleccionadoId == -1) {
                Toast.makeText(requireContext(), "Selecciona una divisa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val radioSeleccionado = view.findViewById<RadioButton>(radioSeleccionadoId)
            val texto = radioSeleccionado.text.toString()

            val codigo = texto.substringAfterLast(" ").trim()
            val simbolo = divisas[codigo] ?: "€"

            requireContext()
                .getSharedPreferences("mihucha_prefs", 0)
                .edit()
                .putString("divisaCodigo", codigo)
                .putString("divisaSimbolo", simbolo)
                .apply()

            findNavController().navigate(R.id.action_divisaFragment_to_authFragment)
        }
    }
}