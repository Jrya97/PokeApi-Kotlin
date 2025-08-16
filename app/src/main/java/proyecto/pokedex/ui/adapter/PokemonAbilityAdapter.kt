package proyecto.pokedex.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import proyecto.pokedex.data.model.PokemonAbility
import proyecto.pokedex.databinding.ItemPokemonAbilityBinding

class PokemonAbilityAdapter : RecyclerView.Adapter<PokemonAbilityAdapter.AbilityViewHolder>() {

    private var abilities = listOf<PokemonAbility>()

    fun updateAbilities(newAbilities: List<PokemonAbility>) {
        abilities = newAbilities
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AbilityViewHolder {
        val binding = ItemPokemonAbilityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AbilityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AbilityViewHolder, position: Int) {
        holder.bind(abilities[position])
    }

    override fun getItemCount(): Int = abilities.size

    class AbilityViewHolder(private val binding: ItemPokemonAbilityBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(ability: PokemonAbility) {
            binding.tvAbilityName.text = ability.ability.name
                .split("-")
                .joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercase() }
                }
        }
    }
}