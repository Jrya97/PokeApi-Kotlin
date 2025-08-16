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
import proyecto.pokedex.utils.NetworkUtils

class PokemonListViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = PokemonRepository()
    
    private val _pokemonList = MutableLiveData<List<Pokemon>>()
    val pokemonList: LiveData<List<Pokemon>> = _pokemonList
    
    private val _filteredPokemonList = MutableLiveData<List<Pokemon>>()
    val filteredPokemonList: LiveData<List<Pokemon>> = _filteredPokemonList
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _isRetryable = MutableLiveData<Boolean>()
    val isRetryable: LiveData<Boolean> = _isRetryable
    
    private var currentOffset = 0
    private val limit = 20
    private var isLoadingMore = false
    
    init {
        loadPokemonList()
    }
    
    fun loadPokemonList() {
        if (isLoadingMore) return
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                isLoadingMore = true
                
                val apiResponse = repository.getPokemonList(limit, currentOffset)
                if (!apiResponse.isSuccessful || apiResponse.body() == null) {
                    throw Exception("Error al obtener la lista de Pokémon")
                }
                
                val response = apiResponse.body()!!
                val pokemonDetails = mutableListOf<Pokemon>()
                
                // Obtener detalles de cada Pokémon
                response.results.forEach { pokemonItem ->
                    try {
                        val pokemonResponse = repository.getPokemonById(pokemonItem.id)
                        if (pokemonResponse.isSuccessful && pokemonResponse.body() != null) {
                            pokemonDetails.add(pokemonResponse.body()!!)
                        }
                    } catch (e: Exception) {
                        // Si falla obtener un Pokémon específico, continuar con los demás
                    }
                }
                
                val currentList = _pokemonList.value ?: emptyList()
                val updatedList = currentList + pokemonDetails
                
                _pokemonList.value = updatedList
                _filteredPokemonList.value = updatedList
                
                currentOffset += limit
                
            } catch (e: Exception) {
                val errorMessage = ErrorHandler.getErrorMessage(getApplication(), e)
                _error.value = errorMessage
                _isRetryable.value = ErrorHandler.isRetryableError(e)
            } finally {
                _isLoading.value = false
                isLoadingMore = false
            }
        }
    }
    
    fun searchPokemon(query: String) {
        val allPokemon = _pokemonList.value ?: emptyList()
        
        if (query.isBlank()) {
            _filteredPokemonList.value = allPokemon
        } else {
            val filtered = allPokemon.filter { pokemon ->
                pokemon.name.contains(query, ignoreCase = true) ||
                pokemon.id.toString().contains(query)
            }
            _filteredPokemonList.value = filtered
        }
    }
    
    fun searchPokemonByName(name: String) {
        if (name.isBlank()) return
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                val pokemonResponse = repository.getPokemonByName(name.lowercase())
                if (pokemonResponse.isSuccessful && pokemonResponse.body() != null) {
                    _filteredPokemonList.value = listOf(pokemonResponse.body()!!)
                } else {
                    _filteredPokemonList.value = emptyList()
                    _error.value = "Pokémon no encontrado"
                }
                
            } catch (e: Exception) {
                val errorMessage = ErrorHandler.getErrorMessage(getApplication(), e)
                _error.value = errorMessage
                _isRetryable.value = ErrorHandler.isRetryableError(e)
                _filteredPokemonList.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun resetSearch() {
        _filteredPokemonList.value = _pokemonList.value ?: emptyList()
        _error.value = null
        _isRetryable.value = false
    }
    
    fun clearError() {
        _error.value = null
        _isRetryable.value = false
    }
    
    fun retryLastOperation() {
        if (_isRetryable.value == true) {
            if (NetworkUtils.isNetworkAvailable(getApplication())) {
                loadPokemonList()
            } else {
                _error.value = NetworkUtils.getNetworkErrorMessage(getApplication())
            }
        }
    }
    
    fun loadMorePokemon() {
        loadPokemonList()
    }
}