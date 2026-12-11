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
import com.example.gymfit.databinding.FragmentLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Postpone auto-login check to next frame to allow main window to gain focus (prevents ANR)
        view.post {
            if (isAdded && _binding != null) {
                try {
                    if (auth.currentUser != null) {
                        goHome()
                    }
                } catch (_: Exception) {
                }
            }
        }

        binding.btnLogin.setOnClickListener { login() }
        binding.tvRegister.setOnClickListener {
            try {
                findNavController().navigate(R.id.registerFragment)
            } catch (_: Exception) {
            }
        }
        binding.btnGoogle.setOnClickListener { toast("Google login comes next") }
        binding.btnFacebook.setOnClickListener { toast("Facebook login is optional") }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email"
            return
        }
        if (password.length < 6) {
            binding.etPassword.error = "At least 6 characters"
            return
        }

        binding.btnLogin.isEnabled = false
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { goHome() }
            .addOnFailureListener {
                binding.btnLogin.isEnabled = true
                toast(it.localizedMessage ?: "Login failed")
            }
    }

    private fun goHome() {
        try {
            findNavController().navigate(R.id.homeFragment, null, navOptions {
                popUpTo(R.id.loginFragment) { inclusive = true }
            })
        } catch (_: Exception) {
        }
    }

    private fun toast(message: String) {
        context?.let {
            Toast.makeText(it, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
