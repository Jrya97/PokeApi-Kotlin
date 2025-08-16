package proyecto.pokedex.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import proyecto.pokedex.R
import proyecto.pokedex.data.model.Pokemon
import proyecto.pokedex.databinding.ItemPokemonBinding

class PokemonListAdapter(
    private val onPokemonClick: (Pokemon) -> Unit
) : ListAdapter<Pokemon, PokemonListAdapter.PokemonViewHolder>(PokemonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PokemonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PokemonViewHolder(private val binding: ItemPokemonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pokemon: Pokemon) {
            binding.apply {
                // Nombre del Pokémon
                tvPokemonName.text = pokemon.name.replaceFirstChar { it.uppercase() }
                
                // ID del Pokémon
                tvPokemonId.text = "#${pokemon.id.toString().padStart(3, '0')}"
                
                // Imagen del Pokémon
                val imageUrl = pokemon.sprites.other?.officialArtwork?.frontDefault
                    ?: pokemon.sprites.frontDefault
                
                Glide.with(ivPokemonImage.context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_pokeball)
                    .error(R.drawable.ic_pokeball)
                    .into(ivPokemonImage)
                
                // Tipos del Pokémon
                val typeAdapter = PokemonTypeAdapter()
                typeAdapter.updateTypes(pokemon.types)
                rvPokemonTypes.adapter = typeAdapter
                
                // Click listener
                root.setOnClickListener {
                    onPokemonClick(pokemon)
                }
            }
        }
    }

    private class PokemonDiffCallback : DiffUtil.ItemCallback<Pokemon>() {
        override fun areItemsTheSame(oldItem: Pokemon, newItem: Pokemon): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Pokemon, newItem: Pokemon): Boolean {
            return oldItem == newItem
        }
    }
}