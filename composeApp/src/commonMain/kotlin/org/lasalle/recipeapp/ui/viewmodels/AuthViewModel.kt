package org.lasalle.recipeapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.lasalle.recipeapp.data.services.KtorfitFactory
import org.lasalle.recipeapp.models.LoginBody
import org.lasalle.recipeapp.models.RegisterBody

class AuthViewModel() : ViewModel(){

    var message by mutableStateOf("")
    var isLoading by mutableStateOf(false)

    private val authService = KtorfitFactory.getAuthService()

    fun register(name:String, email: String, password: String, onRegisterSuccess: () -> Unit){
        viewModelScope.launch {
            isLoading = true
            try {
                val register = RegisterBody(
                    name = name,
                    email = email,
                    password = password
                )

                val result = authService.register(register)
                if (result.isLogged){
                    onRegisterSuccess()
                }
                else {
                    message = result.message
                }
                println(result.toString())

            }
            catch (e : Exception){
                message = "No se pudo registrar el usuario"
                println(e.toString())
            }
            finally {
                isLoading = false
            }
        }
    }

    fun login(email:String, password : String, onLoginSuccess: () -> Unit){
        viewModelScope.launch {
            isLoading = true
            try {
                val request = LoginBody(
                    email = email,
                    password = password
                )
                val response = authService.login(request)
                if(response.isLogged){
                   onLoginSuccess()
                }
                else {
                    message = response.message
                }
            }
            catch (e:Exception){
                println(e.toString())
            }
            finally {
                isLoading = false
            }
        }
    }
}