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
import com.example.warungkita.databinding.FragmentRegisterBinding
import com.example.warungkita.ui.MainViewModel
import com.example.warungkita.ui.MainViewModelFactory

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private lateinit var binding: FragmentRegisterBinding
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            AppRepository(
                AppDatabase.getDatabase(requireContext()).appDao()
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentRegisterBinding.bind(view)

        // Load Logo using Glide
        Glide.with(this)
            .load("https://i.pinimg.com/1200x/95/3d/6f/953d6f462eff7b351fc224489896a216.jpg")
            .circleCrop()
            .placeholder(android.R.drawable.ic_menu_gallery) 
            .error(android.R.drawable.ic_dialog_alert)
            .into(binding.ivLogo)

        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            val confirmPass = binding.etConfirmPassword.text.toString()

            if (pass == confirmPass) {
                viewModel.register(email, pass)
            } else {
                Toast.makeText(context, "Password tidak cocok", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogin.setOnClickListener {
            findNavController().navigateUp()
        }

        viewModel.registerStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(context, "Registrasi Berhasil! Silakan Login", Toast.LENGTH_SHORT).show()
                viewModel.resetRegisterStatus()
                findNavController().navigateUp() // Kembali ke halaman Login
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
