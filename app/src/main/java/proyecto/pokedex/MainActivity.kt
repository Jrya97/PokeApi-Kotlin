package proyecto.pokedex

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import proyecto.pokedex.data.model.Pokemon
import proyecto.pokedex.databinding.ActivityMainBinding
import proyecto.pokedex.ui.adapter.PokemonListAdapter
import proyecto.pokedex.ui.activity.PokemonDetailActivity
import proyecto.pokedex.ui.auth.LoginActivity
import proyecto.pokedex.ui.viewmodel.PokemonListViewModel

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: PokemonListViewModel
    private lateinit var pokemonAdapter: PokemonListAdapter
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        auth = FirebaseAuth.getInstance()
        
        setupViews()
        setupViewModel()
        setupObservers()
        setupListeners()
    }
    
    private fun setupViews() {
        // Configurar RecyclerView
        pokemonAdapter = PokemonListAdapter { pokemon ->
            onPokemonClick(pokemon)
        }
        
        binding.rvPokemonList.apply {
            adapter = pokemonAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            
            // Scroll listener para cargar más Pokémon
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                    
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0) {
                        viewModel.loadMorePokemon()
                    }
                }
            })
        }
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[PokemonListViewModel::class.java]
    }
    
    private fun setupObservers() {
        viewModel.filteredPokemonList.observe(this) { pokemonList ->
            pokemonAdapter.submitList(pokemonList)
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(this) { error ->
            if (error != null) {
                binding.tvError.text = error
                binding.tvError.visibility = View.VISIBLE
                binding.rvPokemonList.visibility = View.GONE
            } else {
                binding.tvError.visibility = View.GONE
                binding.rvPokemonList.visibility = View.VISIBLE
            }
        }
        
        viewModel.isRetryable.observe(this) { isRetryable ->
            if (isRetryable && viewModel.error.value != null) {
                showRetrySnackbar()
            }
        }
    }
    
    private fun setupListeners() {
        // Búsqueda de Pokémon
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.length >= 3) {
                    viewModel.searchPokemonByName(query)
                } else if (query.isEmpty()) {
                    viewModel.resetSearch()
                } else {
                    viewModel.searchPokemon(query)
                }
            }
            
            override fun afterTextChanged(s: Editable?) {}
        })
        
        // Botón de logout
        binding.fabLogout.setOnClickListener {
            logout()
        }
    }
    
    private fun onPokemonClick(pokemon: Pokemon) {
        val intent = Intent(this, PokemonDetailActivity::class.java)
        intent.putExtra(PokemonDetailActivity.EXTRA_POKEMON_ID, pokemon.id)
        startActivity(intent)
    }
    
    private fun logout() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun showRetrySnackbar() {
        Snackbar.make(binding.root, "Error de conexión", Snackbar.LENGTH_INDEFINITE)
            .setAction("Reintentar") {
                viewModel.retryLastOperation()
            }
            .show()
    }
}