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
import com.example.mall_navigation.utils.SessionManager
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.api
    private val sessionManager = SessionManager(application)

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _isSuccess = MutableLiveData(false)
    val isSuccess: LiveData<Boolean> = _isSuccess

    // Регистрация
    fun register(login: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.register(RegisterRequest(login, password))
                println("Register success: $response")
                sessionManager.saveUserId(response.userId)  // сохраняем userId
                _isSuccess.value = true
                _error.value = null
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    _error.value = "Логин уже занят"
                } else {
                    _error.value = "Ошибка сервера: ${e.message()}"
                }
            } catch (e: Exception) {
                println("Register error: ${e.message}")
                e.printStackTrace()
                _error.value = "Ошибка сети: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Вход
    fun login(login: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.login(LoginRequest(login, password))
                sessionManager.saveUserId(response.userId)
                _isSuccess.value = true
                _error.value = null
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _error.value = "Неверный логин или пароль"
                } else {
                    _error.value = "Ошибка сервера: ${e.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Ошибка сети: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSuccess() {
        _isSuccess.value = false
    }

    fun clearError() {
        _error.value = null
    }
}