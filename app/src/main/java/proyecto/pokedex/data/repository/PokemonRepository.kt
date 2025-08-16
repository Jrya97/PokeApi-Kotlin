package proyecto.pokedex.data.repository

import proyecto.pokedex.data.api.ApiClient
import proyecto.pokedex.data.model.Pokemon
import proyecto.pokedex.data.model.PokemonListResponse
import retrofit2.Response

class PokemonRepository {
    
    private val apiService = ApiClient.pokeApiService
    
    suspend fun getPokemonList(limit: Int = 20, offset: Int = 0): Response<PokemonListResponse> {
        return try {
            apiService.getPokemonList(limit, offset)
        } catch (e: Exception) {
            throw e
        }
    }
    
    suspend fun getPokemonById(id: Int): Response<Pokemon> {
        return try {
            apiService.getPokemonById(id)
        } catch (e: Exception) {
            throw e
        }
    }
    
    suspend fun getPokemonByName(name: String): Response<Pokemon> {
        return try {
            apiService.getPokemonByName(name)
        } catch (e: Exception) {
            throw e
        }
    }
}