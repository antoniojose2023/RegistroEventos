package br.com.antoniodev.registroeventos

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.antoniodev.registroeventos.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val firebaseAuth by lazy{ FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvCriarConta.setOnClickListener {
               val intent = Intent(this, CadastroUsuarioActivity::class.java)
               overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
               startActivity( intent )
        }

        binding.btnEnter.setOnClickListener {
                fazerLoginUsuario()
        }

    }

    override fun onStart() {
        super.onStart()
        verificarUsuarioLogado()
    }


    private fun verificarUsuarioLogado(){
        val usuarioAtual = firebaseAuth.currentUser
        if(usuarioAtual != null){
            direcionarTelaEventos()
        }
    }

    private fun direcionarTelaEventos(){
        val intent = Intent(this, EventosActivity::class.java)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity( intent )
    }

    private fun fazerLoginUsuario(){
        val email = binding.editEmailLogin.text.toString()
        val senha = binding.editSenhaLogin.text.toString()

        if(email.isNotEmpty() && senha.isNotEmpty()){
                firebaseAuth.signInWithEmailAndPassword(email, senha).addOnCompleteListener { result ->
                    if(result.isSuccessful){
                          direcionarTelaEventos()
                    }
                }.addOnFailureListener { erro ->
                    showMessage("Erro ao fazer login: ${erro.message}")
                }

        }else{
            showMessage("Por favor, preencha todos os campos.")
        }

    }

    private fun showMessage(mensagem: String){
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }

}