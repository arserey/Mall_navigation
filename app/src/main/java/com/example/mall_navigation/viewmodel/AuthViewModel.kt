package com.example.mall_navigation.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mall_navigation.models.LoginRequest
import com.example.mall_navigation.models.RegisterRequest
import com.example.mall_navigation.network.RetrofitClient
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.api

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _isSuccess = MutableLiveData(false)
    val isSuccess: LiveData<Boolean> = _isSuccess

    fun register(username: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.register(RegisterRequest(username, password))
                if (response.isSuccessful) {
                    _isSuccess.value = true
                    _error.value = null
                } else {
                    _error.value = response.errorBody()?.string() ?: "Ошибка регистрации"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка сети: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.login(LoginRequest(username, password))
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    val let = authResponse?.let {
                        saveToken(it.token, it.username)
                        _isSuccess.value = true
                    }
                    _error.value = null
                } else {
                    _error.value = response.errorBody()?.string() ?: "Неверные учетные данные"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка сети: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun saveToken(token: String, username: String) {
        val prefs = getApplication<Application>().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("auth_token", token).apply()
        prefs.edit().putString("username", username).apply()
    }

    fun clearSuccess() {
        _isSuccess.value = false
    }

    fun clearError() {
        _error.value = null
    }
}