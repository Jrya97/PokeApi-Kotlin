package proyecto.pokedex.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import proyecto.pokedex.R
import proyecto.pokedex.data.model.PokemonType
import proyecto.pokedex.databinding.ItemPokemonTypeBinding

class PokemonTypeAdapter : RecyclerView.Adapter<PokemonTypeAdapter.TypeViewHolder>() {
    
    private var types: MutableList<PokemonType> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TypeViewHolder {
        val binding = ItemPokemonTypeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TypeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TypeViewHolder, position: Int) {
        holder.bind(types[position])
    }

    override fun getItemCount(): Int = types.size
    
    fun updateTypes(newTypes: List<PokemonType>) {
        types.clear()
        types.addAll(newTypes)
        notifyDataSetChanged()
    }

    inner class TypeViewHolder(private val binding: ItemPokemonTypeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(type: PokemonType) {
            binding.tvTypeName.text = type.type.name.replaceFirstChar { it.uppercase() }
            
            // Establecer color de fondo según el tipo
            val colorRes = getTypeColor(type.type.name)
            val color = ContextCompat.getColor(binding.root.context, colorRes)
            binding.tvTypeName.setBackgroundColor(color)
        }

        private fun getTypeColor(typeName: String): Int {
            return when (typeName.lowercase()) {
                "normal" -> R.color.type_normal
                "fire" -> R.color.type_fire
                "water" -> R.color.type_water
                "electric" -> R.color.type_electric
                "grass" -> R.color.type_grass
                "ice" -> R.color.type_ice
                "fighting" -> R.color.type_fighting
                "poison" -> R.color.type_poison
                "ground" -> R.color.type_ground
                "flying" -> R.color.type_flying
                "psychic" -> R.color.type_psychic
                "bug" -> R.color.type_bug
                "rock" -> R.color.type_rock
                "ghost" -> R.color.type_ghost
                "dragon" -> R.color.type_dragon
                "dark" -> R.color.type_dark
                "steel" -> R.color.type_steel
                "fairy" -> R.color.type_fairy
                else -> R.color.type_normal
            }
        }
    }
}