package proyecto.pokedex.utils

import android.content.Context
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {
    
    fun getErrorMessage(context: Context, throwable: Throwable): String {
        return when (throwable) {
            is UnknownHostException -> {
                "No se pudo conectar al servidor. Verifica tu conexión a internet."
            }
            is SocketTimeoutException -> {
                "La conexión tardó demasiado tiempo. Inténtalo de nuevo."
            }
            is IOException -> {
                NetworkUtils.getNetworkErrorMessage(context)
            }
            is HttpException -> {
                when (throwable.code()) {
                    404 -> "Pokémon no encontrado."
                    500 -> "Error del servidor. Inténtalo más tarde."
                    503 -> "Servicio no disponible. Inténtalo más tarde."
                    else -> "Error de conexión (${throwable.code()}). Inténtalo de nuevo."
                }
            }
            else -> {
                "Error inesperado: ${throwable.message ?: "Algo salió mal"}"
            }
        }
    }
    
    fun isNetworkError(throwable: Throwable): Boolean {
        return throwable is UnknownHostException ||
               throwable is SocketTimeoutException ||
               throwable is IOException
    }
    
    fun isRetryableError(throwable: Throwable): Boolean {
        return when (throwable) {
            is UnknownHostException,
            is SocketTimeoutException,
            is IOException -> true
            is HttpException -> throwable.code() in 500..599
            else -> false
        }
    }
}