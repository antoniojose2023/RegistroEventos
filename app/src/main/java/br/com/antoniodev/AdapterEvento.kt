package br.com.antoniodev

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.antoniodev.model.Evento
import br.com.antoniodev.registroeventos.databinding.ItemAgendamentoBinding

class AdapterEvento(var onclickEvento: (Evento) -> Unit = {}): RecyclerView.Adapter<AdapterEvento.ViewHolderEvento>()  {

    var eventos = mutableListOf<Evento>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderEvento {
          val layoutInflater = LayoutInflater.from(parent.context)
          val binding = ItemAgendamentoBinding.inflate( layoutInflater, parent, false )
          return ViewHolderEvento( binding )
    }

    override fun onBindViewHolder( holder: ViewHolderEvento, position: Int) {
            val evento = eventos[position]
            holder.bind( evento )
    }

    override fun getItemCount() = eventos.size

    inner class ViewHolderEvento(val binding: ItemAgendamentoBinding) : RecyclerView.ViewHolder(binding.root){
        fun bind(item: Evento){
             binding.tvTituloEvento.text = item.titulo
             binding.tvDataEvento.text = item.data
             binding.tvConteudoEvento.text = item.conteudo

             binding.itemCardView.setOnLongClickListener {
                    onclickEvento(item)
                    true
             }
        }


    }


}