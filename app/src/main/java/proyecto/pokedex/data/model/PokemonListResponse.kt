package proyecto.pokedex.data.model

import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    @SerializedName("count")
    val count: Int,
    @SerializedName("next")
    val next: String?,
    @SerializedName("previous")
    val previous: String?,
    @SerializedName("results")
    val results: List<PokemonListItem>
)

data class PokemonListItem(
    @SerializedName("name")
    val name: String,
    @SerializedName("url")
    val url: String
) {
    // Extraer el ID del Pokémon desde la URL
    val id: Int
        get() {
            val segments = url.trimEnd('/').split('/')
            return segments.last().toIntOrNull() ?: 0
        }
}