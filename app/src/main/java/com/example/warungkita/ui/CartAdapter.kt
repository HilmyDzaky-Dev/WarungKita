package com.example.warungkita.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.warungkita.data.local.entity.CartItem
import com.example.warungkita.databinding.ItemCartBinding
import java.io.File

class CartAdapter(private val onRemoveClick: (CartItem) -> Unit) :
    ListAdapter<CartItem, CartAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItem, onRemoveClick: (CartItem) -> Unit) {
            binding.tvProductName.text = item.productName
            binding.tvProductPrice.text = "Rp ${item.productPrice}"
            binding.tvQuantity.text = "x${item.quantity}"
            
            // Logika memuat gambar: Cek apakah ini URL web atau Path lokal
            val imageSource: Any = if (item.imageUrl.startsWith("http")) {
                item.imageUrl
            } else {
                File(item.imageUrl)
            }

            Glide.with(binding.ivProduct.context)
                .load(imageSource)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(binding.ivProduct)

            binding.btnRemove.setOnClickListener { onRemoveClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onRemoveClick)
    }

    companion object DiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem == newItem
    }
}
