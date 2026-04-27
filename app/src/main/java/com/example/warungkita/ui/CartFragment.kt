package com.example.warungkita.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.warungkita.R
import com.example.warungkita.data.local.room.AppDatabase
import com.example.warungkita.data.repository.AppRepository
import com.example.warungkita.databinding.FragmentCartBinding

class CartFragment : Fragment(R.layout.fragment_cart) {

    private lateinit var binding: FragmentCartBinding
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(AppRepository(AppDatabase.getDatabase(requireContext()).appDao()))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentCartBinding.bind(view)

        val adapter = CartAdapter { item ->
            viewModel.removeFromCart(item)
        }

        binding.rvCart.layoutManager = LinearLayoutManager(context)
        binding.rvCart.adapter = adapter

        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val total = items.sumOf { it.productPrice * it.quantity }
            binding.tvTotalPrice.text = "Rp $total"
        }

        binding.btnCheckout.setOnClickListener {
            showCheckoutDialog()
        }
    }

    private fun showCheckoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pesanan")
            .setMessage("Pesanan berhasil dibuat, Mohon tunggu pesanan anda sedang diproses")
            .setPositiveButton("Oke") { _, _ ->
                viewModel.checkout()
                Toast.makeText(context, "Keranjang telah dikosongkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
