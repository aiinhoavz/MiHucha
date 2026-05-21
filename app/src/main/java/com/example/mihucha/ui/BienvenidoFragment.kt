package com.example.mihucha.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mihucha.R
import com.google.firebase.auth.FirebaseAuth

class BienvenidoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_bienvenido,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val usuario =
            FirebaseAuth.getInstance().currentUser

        // AUTO LOGIN

        if (usuario != null) {

            findNavController().navigate(
                R.id.homeFragment
            )

            return
        }

        val btnContinuar =
            view.findViewById<Button>(R.id.btnContinuar)

        btnContinuar.setOnClickListener {

            findNavController().navigate(
                R.id.action_bienvenidoFragment_to_divisaFragment
            )
        }
    }
}