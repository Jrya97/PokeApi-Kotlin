package proyecto.pokedex.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import proyecto.pokedex.data.model.Pokemon
import proyecto.pokedex.data.repository.PokemonRepository
import proyecto.pokedex.utils.ErrorHandler

class PokemonDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PokemonRepository()

    private val _pokemon = MutableLiveData<Pokemon?>()
    val pokemon: LiveData<Pokemon?> = _pokemon

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPokemon(pokemonId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val pokemonResponse = repository.getPokemonById(pokemonId)
                if (pokemonResponse.isSuccessful && pokemonResponse.body() != null) {
                    _pokemon.value = pokemonResponse.body()
                } else {
                    _pokemon.value = null
                    _error.value = "Pokémon no encontrado"
                }
            } catch (e: Exception) {
                _error.value = ErrorHandler.getErrorMessage(getApplication(), e)
                _pokemon.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadPokemonByName(pokemonName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val pokemonResponse = repository.getPokemonByName(pokemonName)
                if (pokemonResponse.isSuccessful && pokemonResponse.body() != null) {
                    _pokemon.value = pokemonResponse.body()
                } else {
                    _pokemon.value = null
                    _error.value = "Pokémon no encontrado"
                }
            } catch (e: Exception) {
                _error.value = ErrorHandler.getErrorMessage(getApplication(), e)
                _pokemon.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}