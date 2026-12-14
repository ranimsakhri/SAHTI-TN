package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemMessageEnvoyeBinding
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemMessageRecuBinding
import tn.rnu.isetr.sahtitn_mobile.models.MessageResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

// Deux types de bulles : messages envoyés par le client / reçus du professionnel
class MessageAdapter : ListAdapter<MessageResponse, RecyclerView.ViewHolder>(Diff) {

    companion object {
        private const val TYPE_ENVOYE = 1
        private const val TYPE_RECU = 2
    }

    class EnvoyeViewHolder(val binding: ItemMessageEnvoyeBinding) : RecyclerView.ViewHolder(binding.root)
    class RecuViewHolder(val binding: ItemMessageRecuBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).estEnvoyeParClient) TYPE_ENVOYE else TYPE_RECU
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_ENVOYE) {
            EnvoyeViewHolder(ItemMessageEnvoyeBinding.inflate(inflater, parent, false))
        } else {
            RecuViewHolder(ItemMessageRecuBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)

        when (holder) {
            is EnvoyeViewHolder -> {
                holder.binding.tvContenu.text = message.contenu
                holder.binding.tvHeure.text = FormatUtils.heureMessage(message.dateEnvoi)
            }
            is RecuViewHolder -> {
                holder.binding.tvContenu.text = message.contenu
                holder.binding.tvHeure.text = FormatUtils.heureMessage(message.dateEnvoi)
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<MessageResponse>() {
        override fun areItemsTheSame(a: MessageResponse, b: MessageResponse) = a.id == b.id
        override fun areContentsTheSame(a: MessageResponse, b: MessageResponse) = a == b
    }
}
