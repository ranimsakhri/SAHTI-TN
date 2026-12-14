package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemConversationBinding
import tn.rnu.isetr.sahtitn_mobile.models.ConversationResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

class ConversationAdapter(
    private val onClick: (ConversationResponse) -> Unit
) : ListAdapter<ConversationResponse, ConversationAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemConversationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemConversationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conversation = getItem(position)
        val b = holder.binding

        b.tvInitiales.text = FormatUtils.initiales(conversation.professionnelNom)
        b.tvNom.text = conversation.professionnelNom
        b.tvType.text = FormatUtils.libelleType(conversation.professionnelType)
        b.tvDernierMessage.text = conversation.dernierMessage ?: "Aucun message"
        b.tvDate.text = FormatUtils.date(conversation.dateDernierMessage)

        if (conversation.nonLus > 0) {
            b.tvNonLus.visibility = View.VISIBLE
            b.tvNonLus.text = conversation.nonLus.toString()
        } else {
            b.tvNonLus.visibility = View.GONE
        }

        b.root.setOnClickListener { onClick(conversation) }
    }

    private object Diff : DiffUtil.ItemCallback<ConversationResponse>() {
        override fun areItemsTheSame(a: ConversationResponse, b: ConversationResponse) = a.id == b.id
        override fun areContentsTheSame(a: ConversationResponse, b: ConversationResponse) = a == b
    }
}
