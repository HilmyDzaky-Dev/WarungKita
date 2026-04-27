package com.example.warungkita.ui

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.warungkita.R
import com.example.warungkita.data.local.entity.Product
import com.example.warungkita.data.local.room.AppDatabase
import com.example.warungkita.data.repository.AppRepository
import com.example.warungkita.databinding.FragmentAddEditProductBinding
import java.io.File
import java.io.FileOutputStream

class AddEditProductFragment : Fragment(R.layout.fragment_add_edit_product) {

    private lateinit var binding: FragmentAddEditProductBinding
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(AppRepository(AppDatabase.getDatabase(requireContext()).appDao()))
    }

    private var productId: Int = 0
    private var selectedImageUri: Uri? = null

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).into(binding.ivProductPreview)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentAddEditProductBinding.bind(view)

        productId = arguments?.getInt("productId", 0) ?: 0

        if (productId != 0) {
            viewModel.allProducts.observe(viewLifecycleOwner) { products ->
                val product = products.find { it.id == productId }
                product?.let {
                    binding.etProductName.setText(it.name)
                    binding.etProductDesc.setText(it.description)
                    binding.etProductPrice.setText(it.price.toString())
                    
                    if (it.imageUrl.isNotEmpty()) {
                        selectedImageUri = Uri.parse(it.imageUrl)
                        Glide.with(this)
                            .load(it.imageUrl)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .into(binding.ivProductPreview)
                    }
                }
            }
        }

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etProductName.text.toString()
            val desc = binding.etProductDesc.text.toString()
            val priceStr = binding.etProductPrice.text.toString()

            if (name.isBlank() || priceStr.isBlank()) {
                Toast.makeText(context, "Nama dan Harga wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simpan gambar ke internal storage jika itu dari galeri (content://)
            val finalImageUrl = if (selectedImageUri != null && selectedImageUri.toString().startsWith("content://")) {
                saveImageToInternalStorage(selectedImageUri!!)
            } else {
                selectedImageUri?.toString() ?: ""
            }

            val product = Product(
                id = productId,
                name = name,
                description = desc,
                price = priceStr.toDoubleOrNull() ?: 0.0,
                imageUrl = finalImageUrl
            )

            viewModel.addProduct(product)
            Toast.makeText(context, "Produk berhasil disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    // untuk menyimpan gambar ke internal storage
    private fun saveImageToInternalStorage(uri: Uri): String {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val fileName = "product_${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, fileName)
            val outputStream = FileOutputStream(file)
            
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
