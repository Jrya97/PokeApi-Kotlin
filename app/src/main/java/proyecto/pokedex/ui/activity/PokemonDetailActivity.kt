package proyecto.pokedex.ui.activity

import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.material.snackbar.Snackbar
import proyecto.pokedex.R
import proyecto.pokedex.data.model.Pokemon
import proyecto.pokedex.databinding.ActivityPokemonDetailBinding
import proyecto.pokedex.ui.adapter.PokemonAbilityAdapter
import proyecto.pokedex.ui.adapter.PokemonStatAdapter
import proyecto.pokedex.ui.adapter.PokemonTypeAdapter
import proyecto.pokedex.ui.viewmodel.PokemonDetailViewModel

class PokemonDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPokemonDetailBinding
    private lateinit var viewModel: PokemonDetailViewModel
    
    private lateinit var typeAdapter: PokemonTypeAdapter
    private lateinit var statAdapter: PokemonStatAdapter
    private lateinit var abilityAdapter: PokemonAbilityAdapter

    companion object {
        const val EXTRA_POKEMON_ID = "pokemon_id"
        const val EXTRA_POKEMON_NAME = "pokemon_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPokemonDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewModel()
        setupRecyclerViews()
        setupObservers()
        loadPokemonData()
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[PokemonDetailViewModel::class.java]
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = ""
        }
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupRecyclerViews() {
        // Types RecyclerView
        typeAdapter = PokemonTypeAdapter()
        binding.rvPokemonTypes.apply {
            layoutManager = FlexboxLayoutManager(this@PokemonDetailActivity).apply {
                flexDirection = FlexDirection.ROW
                flexWrap = FlexWrap.WRAP
            }
            adapter = typeAdapter
        }

        // Stats RecyclerView
        statAdapter = PokemonStatAdapter()
        binding.rvPokemonStats.apply {
            layoutManager = LinearLayoutManager(this@PokemonDetailActivity)
            adapter = statAdapter
        }

        // Abilities RecyclerView
        abilityAdapter = PokemonAbilityAdapter()
        val abilityLayoutManager = FlexboxLayoutManager(this@PokemonDetailActivity).apply {
            flexDirection = FlexDirection.ROW
            flexWrap = FlexWrap.WRAP
        }
        binding.rvPokemonAbilities.apply {
            layoutManager = abilityLayoutManager
            adapter = abilityAdapter
        }
    }

    private fun setupObservers() {
        viewModel.pokemon.observe(this) { pokemon ->
            pokemon?.let { displayPokemonData(it) }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.nestedScrollView.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun loadPokemonData() {
        val pokemonId = intent.getIntExtra(EXTRA_POKEMON_ID, -1)
        val pokemonName = intent.getStringExtra(EXTRA_POKEMON_NAME)

        when {
            pokemonId != -1 -> viewModel.loadPokemon(pokemonId)
            !pokemonName.isNullOrEmpty() -> viewModel.loadPokemonByName(pokemonName)
            else -> {
                Snackbar.make(binding.root, "Error: No se proporcionó información del Pokémon", Snackbar.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun displayPokemonData(pokemon: Pokemon) {
        binding.apply {
            // Set title
            collapsingToolbar.title = pokemon.name.replaceFirstChar { it.uppercase() }
            
            // Load Pokemon image
            val imageUrl = pokemon.sprites.other?.officialArtwork?.frontDefault
                ?: pokemon.sprites.frontDefault
            
            Glide.with(this@PokemonDetailActivity)
                .load(imageUrl)
                .placeholder(R.drawable.ic_pokeball)
                .error(R.drawable.ic_pokeball)
                .into(ivPokemonImage)

            // Basic info
            tvPokemonName.text = pokemon.name.replaceFirstChar { it.uppercase() }
            tvPokemonId.text = String.format("#%03d", pokemon.id)
            tvHeight.text = String.format("%.1f m", pokemon.height / 10.0)
            tvWeight.text = String.format("%.1f kg", pokemon.weight / 10.0)

            // Update adapters
            typeAdapter.updateTypes(pokemon.types)
            statAdapter.updateStats(pokemon.stats)
            abilityAdapter.updateAbilities(pokemon.abilities)

            // Set primary type color
            if (pokemon.types.isNotEmpty()) {
                val primaryType = pokemon.types[0].type.name
                val colorResId = getTypeColor(primaryType)
                val color = ContextCompat.getColor(this@PokemonDetailActivity, colorResId)
                
                collapsingToolbar.setContentScrimColor(color)
                collapsingToolbar.setStatusBarScrimColor(color)
            }
        }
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