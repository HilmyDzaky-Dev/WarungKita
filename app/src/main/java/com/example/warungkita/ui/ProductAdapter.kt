package com.example.warungkita.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.warungkita.R
import com.example.warungkita.data.local.entity.Product
import com.example.warungkita.databinding.ItemProductBinding
import java.io.File

class ProductAdapter(
    private val onAddClick: (Product) -> Unit,
    private val onItemClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product, onAddClick: (Product) -> Unit, onItemClick: (Product) -> Unit) {
            val context = binding.root.context
            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = context.getString(R.string.price_format, product.price.toString())
            binding.tvProductDesc.text = product.description
            
            binding.btnAddToCart.setOnClickListener { onAddClick(product) }
            
            // Klik pada item untuk edit
            binding.root.setOnClickListener { onItemClick (product) }

            // Logika memuat gambar: Cek apakah ini URL web atau Path lokal
            val imageSource: Any = if (product.imageUrl.startsWith("http")) {
                product.imageUrl
            } else {
                File(product.imageUrl)
            }

            // Menggunakan Glide untuk memuat gambar
            Glide.with(binding.ivProduct.context)
                .load(imageSource)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(binding.ivProduct)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onAddClick, onItemClick)
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}
