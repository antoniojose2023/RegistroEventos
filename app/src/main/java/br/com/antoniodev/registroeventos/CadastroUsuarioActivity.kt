package br.com.antoniodev.registroeventos

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.antoniodev.registroeventos.databinding.ActivityCadastroBinding
import com.google.firebase.auth.FirebaseAuth




class CadastroUsuarioActivity : AppCompatActivity() {

    private val binding by lazy{ ActivityCadastroBinding.inflate( layoutInflater ) }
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


        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCadastro.setOnClickListener {
              cadastrarUsuario()
        }


    }


    private fun cadastrarUsuario(){
        val email = binding.editEmail.text.toString()
        val senha = binding.editSenha.text.toString()

        if(email.isNotEmpty() && senha.isNotEmpty()){
                firebaseAuth.createUserWithEmailAndPassword(email, senha).addOnSuccessListener { result ->
                       if(result.user != null){
                           showMessage("Usuário cadastrado com sucesso!")
                           finish()
                           direcionarTelaEventos()
                       }
                }.addOnFailureListener { erro ->
                    showMessage("Erro ao cadastrado ${erro.message}")
                }
        }else{
               showMessage("Existem campos vazios!")
        }

    }

    fun showMessage(message: String){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun direcionarTelaEventos(){
        val intent = Intent(this, EventosActivity::class.java)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity( intent )
    }


}