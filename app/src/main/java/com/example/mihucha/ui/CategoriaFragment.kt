package com.example.mihucha.ui

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import org.json.JSONArray
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError

class CategoriaFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private val database =  FirebaseDatabase.getInstance().reference
    private lateinit var gridCategorias: GridLayout
    private lateinit var editBuscarCategoria: EditText

    private val categoriasBase = mutableListOf(
        Categoria("€", "Salario", "#C58BFF"),
        Categoria("🛒", "Alimentación", "#5FBBD3"),
        Categoria("⛽", "Gasolina", "#E95A4F"),
        Categoria("⌂", "Vivienda", "#E96A9A"),
        Categoria("✚", "Gimnasio", "#5FD39A"),
        Categoria("🍴", "Restaurante", "#BFAFA0"),
        Categoria("✈", "Viajes", "#F5B66A"),
        Categoria("▣", "Regalo", "#B79B73"),
        Categoria("🐷", "Ahorro", "#E96A9A")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_categoria, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        val btnCerrarCategoria = view.findViewById<TextView>(R.id.btnCerrarCategoria)
        val btnNuevaCategoria = view.findViewById<TextView>(R.id.btnNuevaCategoria)

        gridCategorias = view.findViewById(R.id.gridCategorias)
        editBuscarCategoria = view.findViewById(R.id.editBuscarCategoria)

        btnCerrarCategoria.setOnClickListener {
            findNavController().popBackStack()
        }

        btnNuevaCategoria.setOnClickListener {
            mostrarDialogoNuevaCategoria()
        }

        editBuscarCategoria.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                cargarCategorias(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        cargarCategorias("")
    }

    private fun cargarCategorias(filtro: String) {

        gridCategorias.removeAllViews()

        val todas = mutableListOf<Categoria>()

        todas.addAll(categoriasBase)

        val uid =
            auth.currentUser?.uid ?: return

        database
            .child("categorias")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                for (item in snapshot.children) {

                    val nombre =
                        item.child("nombre")
                            .getValue(String::class.java)
                            ?: ""

                    val icono =
                        item.child("icono")
                            .getValue(String::class.java)
                            ?: "✦"

                    val color =
                        item.child("color")
                            .getValue(String::class.java)
                            ?: "#E96A9A"

                    todas.add(
                        Categoria(
                            icono,
                            nombre,
                            color
                        )
                    )
                }

                val categoriasFiltradas =
                    todas.filter {

                        it.nombre
                            .lowercase()
                            .contains(
                                filtro
                                    .lowercase()
                                    .trim()
                            )
                    }

                categoriasFiltradas.forEach { categoria ->

                    val item =
                        crearItemCategoria(categoria)

                    gridCategorias.addView(item)
                }
            }
    }

    private fun crearItemCategoria(categoria: Categoria): LinearLayout {
        val item = LinearLayout(requireContext())
        item.orientation = LinearLayout.VERTICAL
        item.gravity = Gravity.CENTER
        item.setPadding(4, 4, 4, 4)

        val paramsItem = GridLayout.LayoutParams()
        paramsItem.width = 0
        paramsItem.height = dp(115)
        paramsItem.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        paramsItem.setMargins(0, 0, 0, dp(8))
        item.layoutParams = paramsItem

        val txtIcono = TextView(requireContext())
        txtIcono.layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
        txtIcono.text = categoria.icono
        txtIcono.textSize = 38f
        txtIcono.gravity = Gravity.CENTER
        txtIcono.setTextColor(Color.parseColor(categoria.color))
        txtIcono.typeface = resources.getFont(R.font.poppins_bold)

        val txtNombre = TextView(requireContext())
        txtNombre.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        txtNombre.text = categoria.nombre
        txtNombre.textSize = 14f
        txtNombre.gravity = Gravity.CENTER
        txtNombre.setTextColor(Color.parseColor("#000000"))
        txtNombre.typeface = resources.getFont(R.font.poppins_regular)

        item.addView(txtIcono)
        item.addView(txtNombre)

        item.setOnClickListener {
            requireContext()
                .getSharedPreferences("mihucha_prefs", 0)
                .edit()
                .putString("categoriaSeleccionada", categoria.nombre)
                .apply()

            findNavController().popBackStack()
        }

        return item
    }

    private fun mostrarDialogoNuevaCategoria() {
        val input = EditText(requireContext())
        input.hint = "Nombre de la categoría"

        AlertDialog.Builder(requireContext())
            .setTitle("Nueva categoría")
            .setView(input)
            .setPositiveButton("Crear") { _, _ ->
                val nombre = input.text.toString().trim()

                if (nombre.isEmpty()) {
                    Toast.makeText(requireContext(), "Escribe un nombre", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                guardarCategoriaPersonalizada(nombre)

                requireContext()
                    .getSharedPreferences("mihucha_prefs", 0)
                    .edit()
                    .putString("categoriaSeleccionada", nombre)
                    .apply()

                Toast.makeText(
                    requireContext(),
                    "Categoría creada: $nombre",
                    Toast.LENGTH_SHORT
                ).show()

                cargarCategorias(editBuscarCategoria.text.toString())
                findNavController().popBackStack()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarCategoriaPersonalizada(nombre: String) {

        val uid =
            auth.currentUser?.uid ?: return

        val categoriaId =
            database
                .child("categorias")
                .child(uid)
                .push()
                .key ?: return

        val categoriaMap = hashMapOf(
            "id" to categoriaId,
            "nombre" to nombre,
            "icono" to "✦",
            "color" to "#E96A9A"
        )

        database
            .child("categorias")
            .child(uid)
            .child(categoriaId)
            .setValue(categoriaMap)
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    data class Categoria(
        val icono: String,
        val nombre: String,
        val color: String
    )
}