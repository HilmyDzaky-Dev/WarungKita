package com.example.warungkita.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.warungkita.R
import com.example.warungkita.data.local.room.AppDatabase
import com.example.warungkita.data.repository.AppRepository
import com.example.warungkita.databinding.FragmentLoginBinding
import com.example.warungkita.ui.MainViewModel
import com.example.warungkita.ui.MainViewModelFactory

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var binding: FragmentLoginBinding
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            AppRepository(
                AppDatabase.Companion.getDatabase(requireContext()).appDao()
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentLoginBinding.bind(view)

        // Load Logo using Glide
        Glide.with(this)
            .load("https://i.pinimg.com/1200x/95/3d/6f/953d6f462eff7b351fc224489896a216.jpg")
            .circleCrop() // Opsional: jika ingin logo berbentuk bulat
            .into(binding.ivLogo)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            viewModel.login(email, pass)
        }

        binding.btnRegister.setOnClickListener {
            // Navigasi ke Fragment Register
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        viewModel.loginStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                findNavController().navigate(R.id.action_loginFragment_to_catalogFragment)
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.clearErrorMessage()
            }
        }
    }
}