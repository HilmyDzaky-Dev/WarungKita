package com.example.warungkita.ui

import android.util.Patterns
import androidx.lifecycle.*
import com.example.warungkita.data.local.entity.CartItem
import com.example.warungkita.data.local.entity.Product
import com.example.warungkita.data.local.entity.User
import com.example.warungkita.data.repository.AppRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // Livedata untuk Produk dan Keranjang (Caching Lokal)
    val allProducts: LiveData<List<Product>> = repository.getAllProducts().asLiveData()
    val cartItems: LiveData<List<CartItem>> = repository.getCartItems().asLiveData()

    private val _loginStatus = MutableLiveData<Boolean>()
    val loginStatus: LiveData<Boolean> = _loginStatus

    private val _registerStatus = MutableLiveData<Boolean>()
    val registerStatus: LiveData<Boolean> = _registerStatus

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Logic Registrasi dengan Validasi
    fun register(email: String, pass: String) {
        if (!validateInput(email, pass)) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val existingUser = repository.getUserByEmail(email)
                if (existingUser != null) {
                    _errorMessage.value = "Email sudah terdaftar"
                } else {
                    repository.insertUser(User(name = "Customer", email = email, password = pass))
                    _registerStatus.value = true
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error database: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Logic Login dengan Error Handling
    fun login(email: String, pass: String) {
        if (!validateInput(email, pass)) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = repository.getUserByEmail(email)
                if (user != null && user.password == pass) {
                    _loginStatus.value = true
                } else {
                    _errorMessage.value = "Email atau password salah"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan sistem"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        _loginStatus.value = false
    }

    private fun validateInput(email: String, pass: String): Boolean {
        return when {
            email.isBlank() || pass.isBlank() -> {
                _errorMessage.value = "Field tidak boleh kosong"
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _errorMessage.value = "Format email tidak valid"
                false
            }
            pass.length < 6 -> {
                _errorMessage.value = "Password minimal 6 karakter"
                false
            }
            else -> true
        }
    }

    // Menambahkan kembali fungsi addProduct yang hilang
    fun addProduct(product: Product) {
        viewModelScope.launch {
            try {
                repository.insertProduct(product)
            } catch (e: Exception) {
                _errorMessage.value = "Gagal menambah produk: ${e.message}"
            }
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            try {
                repository.addToCart(product)
            } catch (e: Exception) {
                _errorMessage.value = "Gagal menambah ke keranjang"
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            repository.deleteCartItem(cartItem)
        }
    }

    fun checkout() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    fun resetRegisterStatus() {
        _registerStatus.value = false
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
