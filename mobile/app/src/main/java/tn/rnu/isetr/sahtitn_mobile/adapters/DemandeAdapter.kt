package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemDemandeBinding
import tn.rnu.isetr.sahtitn_mobile.models.DemandeResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.StatutUi

class DemandeAdapter(
    private val onAnnuler: (DemandeResponse) -> Unit,
    private val onOuvrirConversation: (DemandeResponse) -> Unit
) : ListAdapter<DemandeResponse, DemandeAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemDemandeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDemandeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val demande = getItem(position)
        val b = holder.binding

        b.tvProfessionnel.text = demande.professionnelNom
        b.tvType.text = FormatUtils.libelleType(demande.professionnelType)
        StatutUi.appliquerDemande(b.tvStatut, demande.statut)

        b.tvObjectif.text = demande.objectif ?: ""
        b.tvObjectif.visibility = if (demande.objectif.isNullOrBlank()) View.GONE else View.VISIBLE
        b.tvMessage.text = demande.message ?: ""
        b.tvDate.text = "Envoyée le " + FormatUtils.date(demande.dateCreation)

        if (demande.reponse.isNullOrBlank()) {
            b.tvReponse.visibility = View.GONE
        } else {
            b.tvReponse.visibility = View.VISIBLE
            b.tvReponse.text = "Réponse du professionnel : " + demande.reponse
        }

        val enAttente = demande.statut == AccompagnementConstants.DEMANDE_EN_ATTENTE
        val acceptee = demande.statut == AccompagnementConstants.DEMANDE_ACCEPTEE && demande.conversationId != null

        b.btnAnnuler.visibility = if (enAttente) View.VISIBLE else View.GONE
        b.btnConversation.visibility = if (acceptee) View.VISIBLE else View.GONE

        b.btnAnnuler.setOnClickListener { onAnnuler(demande) }
        b.btnConversation.setOnClickListener { onOuvrirConversation(demande) }
    }

    private object Diff : DiffUtil.ItemCallback<DemandeResponse>() {
        override fun areItemsTheSame(a: DemandeResponse, b: DemandeResponse) = a.id == b.id
        override fun areContentsTheSame(a: DemandeResponse, b: DemandeResponse) = a == b
    }
}
