package proyecto.pokedex.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import proyecto.pokedex.MainActivity
import proyecto.pokedex.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        auth = FirebaseAuth.getInstance()
        
        // Verificar si el usuario ya está logueado
        if (auth.currentUser != null) {
            navigateToMain()
            return
        }
        
        // Crear usuario de prueba automáticamente si no existe
        createTestUserIfNeeded()
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateInput(email, password)) {
                loginUser(email, password)
            }
        }
        
        binding.tvRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateInput(email, password)) {
                registerUser(email, password)
            }
        }
    }
    
    private fun validateInput(email: String, password: String): Boolean {
        var isValid = true
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "El email es requerido"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email inválido"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }
        
        if (password.isEmpty()) {
            binding.tilPassword.error = "La contraseña es requerida"
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "La contraseña debe tener al menos 6 caracteres"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        
        return isValid
    }
    
    private fun loginUser(email: String, password: String) {
        showLoading(true)
        
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(
                        this,
                        "Error en el login: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
    
    private fun registerUser(email: String, password: String) {
        showLoading(true)
        
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(
                        this,
                        "Error en el registro: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.tvRegister.isEnabled = !show
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun createTestUserIfNeeded() {
        val testEmail = "test@pokedex.com"
        val testPassword = "123456"
        
        // Intentar hacer login con el usuario de prueba
        auth.signInWithEmailAndPassword(testEmail, testPassword)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    // Si el login falla, crear el usuario de prueba
                    auth.createUserWithEmailAndPassword(testEmail, testPassword)
                        .addOnCompleteListener { createTask ->
                            if (createTask.isSuccessful) {
                                Toast.makeText(
                                    this,
                                    "Usuario de prueba creado: $testEmail / $testPassword",
                                    Toast.LENGTH_LONG
                                ).show()
                                // Pre-llenar los campos con las credenciales de prueba
                                binding.etEmail.setText(testEmail)
                                binding.etPassword.setText(testPassword)
                            }
                        }
                } else {
                    // Si el usuario ya existe, pre-llenar los campos
                    binding.etEmail.setText(testEmail)
                    binding.etPassword.setText(testPassword)
                    Toast.makeText(
                        this,
                        "Credenciales de prueba: $testEmail / $testPassword",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}