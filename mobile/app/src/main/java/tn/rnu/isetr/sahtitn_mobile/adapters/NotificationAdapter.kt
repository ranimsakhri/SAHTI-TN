package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemNotificationBinding
import tn.rnu.isetr.sahtitn_mobile.models.NotificationResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

class NotificationAdapter(
    private val onClick: (NotificationResponse) -> Unit
) : ListAdapter<NotificationResponse, NotificationAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val n = getItem(position)
        val b = holder.binding

        b.tvIconeNotif.text = when (n.type) {
            "ABONNEMENT" -> "💳"
            "MESSAGE" -> "💬"
            "RENDEZ_VOUS" -> "📅"
            "DEMANDE" -> "🤝"
            "PLAN_ALIMENTAIRE" -> "🥗"
            "PROGRAMME_SPORTIF" -> "🏃"
            else -> "🔔"
        }
        b.tvTitreNotif.text = n.titre
        b.tvMessageNotif.text = n.message ?: ""
        b.tvMessageNotif.visibility = if (n.message.isNullOrBlank()) View.GONE else View.VISIBLE
        b.tvDateNotif.text = FormatUtils.date(n.dateCreation)
        b.pointNonLue.visibility = if (n.lue) View.INVISIBLE else View.VISIBLE
        b.root.setOnClickListener { onClick(n) }
    }

    private object Diff : DiffUtil.ItemCallback<NotificationResponse>() {
        override fun areItemsTheSame(a: NotificationResponse, b: NotificationResponse) = a.id == b.id
        override fun areContentsTheSame(a: NotificationResponse, b: NotificationResponse) = a == b
    }
}
