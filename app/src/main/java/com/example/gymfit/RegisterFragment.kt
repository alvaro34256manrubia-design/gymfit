package com.example.gymfit

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.gymfit.databinding.FragmentRegisterBinding
import com.google.firebase.auth.FirebaseAuth

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnRegister.setOnClickListener { register() }
        binding.tvLogin.setOnClickListener { findNavController().popBackStack() }
    }

    private fun register() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirm.text.toString()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email"
            return
        }
        if (password.length < 6) {
            binding.etPassword.error = "At least 6 characters"
            return
        }
        if (password != confirm) {
            binding.etConfirm.error = "Passwords do not match"
            return
        }

        binding.btnRegister.isEnabled = false
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                findNavController().navigate(R.id.homeFragment, null, navOptions {
                    popUpTo(R.id.loginFragment) { inclusive = true }
                })
            }
            .addOnFailureListener {
                binding.btnRegister.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    it.localizedMessage ?: "Registration failed",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}