package br.com.antoniodev.registroeventos

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.antoniodev.model.Evento
import br.com.antoniodev.registroeventos.databinding.ActivityCadastroEventosBinding
import br.com.antoniodev.registroeventos.databinding.ActivityEventosBinding
import br.com.antoniodev.util.DataAtual
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.getValue



class CadastroEventosActivity : AppCompatActivity() {
    private val binding by lazy{ ActivityCadastroEventosBinding.inflate( layoutInflater )}

    private val firebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.btnCadastroProduto.setOnClickListener {
                cadastrarEvento()
        }


    }

    private fun cadastrarEvento(){
        val titulo = binding.editItuloEvento.text.toString()
        val conteudo = binding.editConteudoEvento.text.toString()
        val dataAtual = DataAtual.getDataHoraAtual()

//        if(titulo.isNotEmpty() && conteudo.isNotEmpty() && dataAtual.isNotEmpty()){
//               val evento = Evento(titulo = titulo, data = dataAtual, conteudo = conteudo)
//
//               firebaseFirestore.collection("eventos").add(evento).addOnSuccessListener {
//                       showMessage("Evento cadastrado com sucesso!")
//                       direcionarTelaEventos()
//                       finish()
//                   }
//                   .addOnFailureListener { erro ->
//                       showMessage("Erro ao cadastrar evento: ${erro.message}")
//                   }
//
//        }else{
//                showMessage("Existem campos vazios!")
//        }


        if(titulo.isNotEmpty() && conteudo.isNotEmpty() && dataAtual.isNotEmpty()){
               val evento = Evento(titulo = titulo, data = dataAtual, conteudo = conteudo)
               val idUsuarioLogado = firebaseAuth.currentUser?.uid.toString()

               firebaseFirestore.collection("usuarios").document(idUsuarioLogado).collection("eventos")
                    .document(evento.id).set(evento).addOnSuccessListener {
                       showMessage("Evento cadastrado com sucesso!")
                       direcionarTelaEventos()
                       finish()
                    }.addOnFailureListener {

                   }
        }
        else{
            showMessage("Existem campos vazios!")
        }


    }

    private fun showMessage(mensagem: String){
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }

    private fun direcionarTelaEventos(){
        val intent = Intent(this, EventosActivity::class.java)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity( intent )
    }



}