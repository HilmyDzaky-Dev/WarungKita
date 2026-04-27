package com.example.warungkita.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.warungkita.R
import com.example.warungkita.data.local.room.AppDatabase
import com.example.warungkita.data.repository.AppRepository
import com.example.warungkita.databinding.FragmentCatalogBinding
import com.example.warungkita.utils.NotificationHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    private lateinit var binding: FragmentCatalogBinding
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(AppRepository(AppDatabase.getDatabase(requireContext()).appDao()))
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted, nothing specific to do here as it will work on next click
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentCatalogBinding.bind(view)

        // Cek status login, jika belum login arahkan ke halaman Login
        viewModel.loginStatus.observe(viewLifecycleOwner) { isLoggedIn ->
            if (isLoggedIn != true) {
                findNavController().navigate(R.id.action_catalogFragment_to_loginFragment)
            }
        }

        // Tombol Logout dengan Dialog Konfirmasi
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        // Callback sekarang menangani Klik Add to Cart dan Klik Item untuk Edit
        val adapter = ProductAdapter(
            onAddClick = { product ->
                viewModel.addToCart(product)
                showNotification(product.name)
            },
            onItemClick = { product ->
                val bundle = Bundle().apply {
                    putInt("productId", product.id)
                }
                findNavController().navigate(R.id.action_catalogFragment_to_addEditProductFragment, bundle)
            }
        )

        binding.rvProducts.layoutManager = GridLayoutManager(context, 2)
        binding.rvProducts.adapter = adapter

        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }

        binding.btnGoToCart.setOnClickListener {
            findNavController().navigate(R.id.action_catalogFragment_to_cartFragment)
        }

        binding.fabAddProduct.setOnClickListener {
            findNavController().navigate(R.id.action_catalogFragment_to_addEditProductFragment)
        }
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah kamu yakin ingin keluar dari aplikasi?")
            .setPositiveButton("Ya") { _, _ ->
                viewModel.logout()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun showNotification(productName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationHelper.showCartNotification(requireContext(), productName)
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            NotificationHelper.showCartNotification(requireContext(), productName)
        }
    }
}
