package com.duoc.loginapp.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.loginapp.data.local.AppDatabase
import com.duoc.loginapp.model.Rol
import com.duoc.loginapp.model.Usuario
import com.duoc.loginapp.model.UsuarioErrores
import com.duoc.loginapp.repository.FirebaseAuthRepository
import com.duoc.loginapp.ui.state.RegistroErrores
import com.duoc.loginapp.ui.state.RegistroUiState
import com.duoc.loginapp.ui.state.UsuarioUiState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioDao = AppDatabase.getDatabase(application).usuarioDao()
    private val firebaseRepo = FirebaseAuthRepository()

    private val _uiState = MutableStateFlow(UsuarioUiState())
    val uiState: StateFlow<UsuarioUiState> = _uiState.asStateFlow()

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            if (usuarioDao.contarUsuarios() == 0) {
                usuarioDao.insertarUsuario(Usuario(nombre = "Admin Principal", correo = "admin@modoguardian.cl", contrasena = "admin123", rol = Rol.ADMINISTRADOR))
                usuarioDao.insertarUsuario(Usuario(nombre = "Super Visor", correo = "supervisor@modoguardian.cl", contrasena = "super123", rol = Rol.SUPERVISOR))
                usuarioDao.insertarUsuario(Usuario(nombre = "Operador Turno", correo = "operador@modoguardian.cl", contrasena = "op123", rol = Rol.OPERADOR))
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        if (correo.isBlank() || contrasena.isBlank()) {
            _uiState.update { it.copy(errorMessage = UsuarioErrores.CAMPOS_VACIOS) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val usuario = usuarioDao.login(correo.trim(), contrasena)

            if (usuario != null) {
                _uiState.update {
                    it.copy(isLoggedIn = true, usuarioActual = usuario, isLoading = false, errorMessage = null)
                }
            } else {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = UsuarioErrores.CREDENCIALES_INCORRECTAS)
                }
            }
        }
    }

    fun registrarUsuario() {
        val reg = _estado.value

        val errores = RegistroErrores(
            nombre = if (reg.nombre.isBlank()) "El nombre es obligatorio" else null,
            correo = when {
                reg.correo.isBlank() -> "El correo es obligatorio"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(reg.correo).matches() -> "Formato de correo inválido"
                else -> null
            },
            clave = if (reg.clave.length < 6) "Mínimo 6 caracteres" else null,
            direccion = if (reg.direccion.isBlank()) "La dirección es obligatoria" else null
        )

        val hayErrores = errores.nombre != null || errores.correo != null ||
                errores.clave != null || errores.direccion != null

        _estado.update { it.copy(errores = errores) }
        if (hayErrores) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val existente = usuarioDao.buscarPorCorreo(reg.correo.trim())
            if (existente != null) {
                _estado.update {
                    it.copy(errores = it.errores.copy(correo = "Este correo ya está registrado"))
                }
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val nuevoUsuario = Usuario(
                nombre = reg.nombre.trim(),
                correo = reg.correo.trim(),
                contrasena = reg.clave,
                rol = Rol.OPERADOR
            )
            val idGenerado = usuarioDao.insertarUsuario(nuevoUsuario).toInt()

            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    usuarioActual = nuevoUsuario.copy(id = idGenerado),
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
    }

    fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        _uiState.update { UsuarioUiState() }
        _estado.update { RegistroUiState() }
    }

    fun limpiarError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onNombreChange(nombre: String) { _estado.update { it.copy(nombre = nombre) } }
    fun onCorreoChange(correo: String) { _estado.update { it.copy(correo = correo) } }
    fun onClaveChange(clave: String) { _estado.update { it.copy(clave = clave) } }
    fun onDireccionChange(direccion: String) { _estado.update { it.copy(direccion = direccion) } }

    fun iniciarSesionConGoogle(activity: Activity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            firebaseRepo.signInWithGoogle(activity, esRegistro = false)
                .onSuccess { (firebaseUser, _, googleEmail) ->
                    val correo = obtenerCorreoGoogle(firebaseUser, googleEmail)
                    val usuarioDb = if (correo.isNotBlank()) usuarioDao.buscarPorCorreo(correo) else null

                    if (usuarioDb != null) {
                        _uiState.update {
                            it.copy(
                                isLoggedIn = true,
                                usuarioActual = usuarioDb,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        FirebaseAuth.getInstance().signOut()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Cuenta no registrada. Regístrate primero."
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Error de inicio de sesión con Google"
                        )
                    }
                }
        }
    }

    fun registrarConGoogle(activity: Activity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            firebaseRepo.signInWithGoogle(activity, esRegistro = true)
                .onSuccess { (firebaseUser, _, googleEmail) ->
                    val nombre = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Usuario Google"
                    val correo = obtenerCorreoGoogle(firebaseUser, googleEmail).ifBlank { "sin_correo@gmail.com" }

                    val usuarioDb = usuarioDao.buscarPorCorreo(correo) ?: run {
                        val nuevo = Usuario(
                            nombre = nombre,
                            correo = correo,
                            contrasena = "GOOGLE_OAUTH",
                            rol = Rol.OPERADOR
                        )
                        val id = usuarioDao.insertarUsuario(nuevo).toInt()
                        nuevo.copy(id = id)
                    }

                    _uiState.update {
                        it.copy(
                            isLoggedIn = true,
                            usuarioActual = usuarioDb,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Error al registrar con Google"
                        )
                    }
                }
        }
    }

    private fun obtenerCorreoGoogle(firebaseUser: FirebaseUser, googleEmail: String): String {
        return googleEmail.trim().takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.trim()?.takeIf { it.isNotBlank() }
            ?: firebaseUser.providerData.firstNotNullOfOrNull { it.email?.trim()?.takeIf { mail -> mail.isNotBlank() } }
            ?: ""
    }
}