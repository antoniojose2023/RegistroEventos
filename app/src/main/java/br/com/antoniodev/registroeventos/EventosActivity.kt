package br.com.antoniodev.registroeventos

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.antoniodev.AdapterEvento
import br.com.antoniodev.model.Evento
import br.com.antoniodev.registroeventos.databinding.ActivityEventosBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EventosActivity : AppCompatActivity() {

    private val binding by lazy{ ActivityEventosBinding.inflate( layoutInflater )}

    private val firebaseAuth by lazy{ FirebaseAuth.getInstance() }
    private val firebaseFirestore by lazy{ FirebaseFirestore.getInstance() }

    private val adapterEvento by lazy{ AdapterEvento() }

    var eventos: MutableList<Evento> = emptyList<Evento>().toMutableList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        //menu
//        addMenuProvider(object : MenuProvider{
//            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
//                menuInflater.inflate( R.menu.menu_principal, menu )
//            }
//
//            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
//                return true
//            }
//        })

        binding.ivSair.setOnClickListener {
              firebaseAuth.signOut()
              direcionarTelaLogin()
        }

        binding.floatingActionButton.setOnClickListener {
                direcionarTelaCadastroEvento()
        }


        // Configure SearchView to accept input and listen for text changes
        val searchView = binding.searchView as SearchView
        // Make sure it's not iconified so it's editable
        searchView.isIconified = false
        searchView.queryHint = "Pesquisar evento"

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                // Handle search action (e.g., filter RecyclerView, perform search)
                Log.d("EventosActivity", "Search submitted: ${'$'}query")
                // return true if handled
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Called for each character change; use this to filter list in real-time
                Log.d("EventosActivity", "Search text changed: ${'$'}newText")
                // TODO: filter your adapter here using newText
                return true
            }
        })

        //recuperarEventos()
        configurarRecyclerView()

    }


    private fun direcionarTelaLogin(){
        val intent = Intent(this, MainActivity::class.java)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity( intent )
    }

    private fun direcionarTelaCadastroEvento(){
        val intent = Intent(this, CadastroEventosActivity::class.java)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity( intent )
    }

    @SuppressLint("NotifyDataSetChanged")
    fun recuperarEventos(){

        val idUsuarioLogado = firebaseAuth.currentUser?.uid.toString()

//        firebaseFirestore.collection("usuarios").document(idUsuarioLogado).collection("eventos").get().addOnSuccessListener { resultado ->
//                   if(resultado != null){
//                        for(documento in resultado.documents) {
//                             val evento = documento.toObject(Evento::class.java)
//                             if(evento != null){
//                                   eventos.add(evento)
//                             }
//                        }
//
//                        adapterEvento.eventos = eventos
//                        adapterEvento.notifyDataSetChanged()
//                   }
//            }.addOnFailureListener {
//                showMessage("Erro ao recuperar eventos: ${it.message}")
//            }


        firebaseFirestore.collection("usuarios").document(idUsuarioLogado).collection("eventos").addSnapshotListener { values, erro ->
            if(erro == null){
                for(documento in values?.documents!!) {
                    val evento = documento.toObject(Evento::class.java)
                    if(evento != null){
                        eventos.add(evento)
                    }
                }

                adapterEvento.eventos = eventos
                adapterEvento.notifyDataSetChanged()
            }else{
                showMessage("Erro ao recuperar eventos: ${erro.message}")
            }
        }

    }

    fun configurarRecyclerView(){
          adapterEvento.onclickEvento = { item ->
                showMessage("Evento selecionado: ${item.titulo}")
                showDialogExclusaoEAtualizacaoEvento(item)
          }

          binding.rvEventos.adapter = adapterEvento
          binding.rvEventos.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

    }

    private fun showMessage(mensagem: String){
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }


    override fun onStart() {
        super.onStart()
        recuperarEventos()
    }

    fun showDialogExclusaoEAtualizacaoEvento(evento: Evento) {
           val dialog = AlertDialog.Builder(this)
           dialog.setTitle("Selecione uma ação")
           dialog.setMessage("Deseja excluir ou atualizar o evento? Caso não tenha solicitado, clique fora da caixa de dialogo.")
           dialog.setIcon(R.drawable.icon_dialog)
           dialog.setPositiveButton("Atualizar"){ dialogInterface, _ ->

           }
           dialog.setNegativeButton("Exlcuir"){ dialogInterface, _ ->
                dialogInterface.dismiss()
                excluirEvento(evento)
           }

           dialog.create()
           dialog.show()
    }


    fun excluirEvento(evento: Evento){
          val idUsuarioLogado = firebaseAuth.currentUser?.uid.toString()

           firebaseFirestore.collection("usuarios").document(idUsuarioLogado).collection("eventos").document(evento.id).delete()
                  .addOnSuccessListener {
                       showMessage("Evento excluido com sucesso!")
                       eventos.remove( evento )
                       adapterEvento.eventos = eventos
                       adapterEvento.notifyDataSetChanged()
                  }.addOnFailureListener {
                       showMessage("Erro ao excluir Evento!")
               }
    }

}