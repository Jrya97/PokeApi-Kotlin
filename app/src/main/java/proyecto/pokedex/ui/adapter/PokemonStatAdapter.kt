package proyecto.pokedex.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import proyecto.pokedex.data.model.PokemonStat
import proyecto.pokedex.databinding.ItemPokemonStatBinding

class PokemonStatAdapter : RecyclerView.Adapter<PokemonStatAdapter.StatViewHolder>() {

    private var stats = listOf<PokemonStat>()

    fun updateStats(newStats: List<PokemonStat>) {
        stats = newStats
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatViewHolder {
        val binding = ItemPokemonStatBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StatViewHolder, position: Int) {
        holder.bind(stats[position])
    }

    override fun getItemCount(): Int = stats.size

    class StatViewHolder(private val binding: ItemPokemonStatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(stat: PokemonStat) {
            binding.apply {
                tvStatName.text = getStatDisplayName(stat.stat.name)
                tvStatValue.text = stat.baseStat.toString()
                progressBarStat.progress = stat.baseStat
            }
        }

        private fun getStatDisplayName(statName: String): String {
            return when (statName) {
                "hp" -> "HP"
                "attack" -> "Attack"
                "defense" -> "Defense"
                "special-attack" -> "Sp. Attack"
                "special-defense" -> "Sp. Defense"
                "speed" -> "Speed"
                else -> statName.replaceFirstChar { it.uppercase() }
            }
        }
    }
}