package com.example.warungkita.data.repository

import com.example.warungkita.data.local.entity.CartItem
import com.example.warungkita.data.local.entity.Product
import com.example.warungkita.data.local.entity.User
import com.example.warungkita.data.local.room.AppDao
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    // User operations
    suspend fun insertUser(user: User) = appDao.insertUser(user)
    suspend fun getUserByEmail(email: String) = appDao.getUserByEmail(email)

    // Product operations
    suspend fun insertProduct(product: Product) = appDao.insertProduct(product)
    fun getAllProducts(): Flow<List<Product>> = appDao.getAllProducts()

    // Cart operations
    suspend fun addToCart(product: Product) {
        val existingItem = appDao.getCartItemByProductId(product.id)
        if (existingItem != null) {
            // untuk mengupdate kuantitas jika produk sudah ada di keranjang
            val updatedItem = existingItem.copy(
                quantity = existingItem.quantity + 1,
                imageUrl = product.imageUrl // Sync imageUrl
            )
            appDao.updateCartItem(updatedItem)
        } else {
            val newItem = CartItem(
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                quantity = 1,
                imageUrl = product.imageUrl
            )
            appDao.insertCartItem(newItem)
        }
    }

    fun getCartItems(): Flow<List<CartItem>> = appDao.getCartItems()
    suspend fun deleteCartItem(cartItem: CartItem) = appDao.deleteCartItem(cartItem)
    suspend fun clearCart() = appDao.clearCart()
}
