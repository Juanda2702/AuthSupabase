package com.example.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.network.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val supabase = SupabaseClient.client

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Ingresa tu correo y contraseña.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email
                    this.password = pass
                }
                _authState.value = AuthState.LoginSuccess("¡Bienvenido!") // Actualizado
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error al iniciar sesión")
            }
        }
    }

    fun register(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Llena todos los datos.")
            return
        }
        if (pass.length < 6) {
            _authState.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                supabase.auth.signUpWith(Email) {
                    this.email = email
                    this.password = pass
                }
                _authState.value = AuthState.RegisterSuccess("Registro exitoso") // Actualizado
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error en el registro")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    fun resetPassword(email: String) {
        // Validación de seguridad: Evitar enviar correos en blanco
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Por favor, escribe tu correo para recuperarlo.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                supabase.auth.resetPasswordForEmail(email)
                _authState.value = AuthState.Error("¡Correo enviado! Revisa tu bandeja de entrada.")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Fallo al enviar: ${e.message}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                supabase.auth.signOut()
                _authState.value = AuthState.Idle
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }
}

// Estados sellados para manejar la UI limpiamente
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class LoginSuccess(val message: String) : AuthState()    // Nuevo: Éxito al loguear
    data class RegisterSuccess(val message: String) : AuthState() // Nuevo: Éxito al registrar
    data class Error(val error: String) : AuthState()
}