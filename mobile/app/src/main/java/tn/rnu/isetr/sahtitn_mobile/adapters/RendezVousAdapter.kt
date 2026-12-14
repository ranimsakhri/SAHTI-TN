package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemRendezVousBinding
import tn.rnu.isetr.sahtitn_mobile.models.RendezVousResponse
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.StatutUi

class RendezVousAdapter(
    private val onAnnuler: (RendezVousResponse) -> Unit
) : ListAdapter<RendezVousResponse, RendezVousAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemRendezVousBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRendezVousBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val rdv = getItem(position)
        val b = holder.binding

        b.tvJour.text = FormatUtils.jourComplet(rdv.date)
        b.tvHoraire.text = FormatUtils.heure(rdv.heureDebut) + " – " + FormatUtils.heure(rdv.heureFin)
        b.tvProfessionnel.text = rdv.professionnelNom + " • " + FormatUtils.libelleType(rdv.professionnelType)
        StatutUi.appliquerRendezVous(b.tvStatut, rdv.statut)

        if (rdv.motif.isNullOrBlank()) {
            b.tvMotif.visibility = View.GONE
        } else {
            b.tvMotif.visibility = View.VISIBLE
            b.tvMotif.text = "Motif : " + rdv.motif
        }

        val annulable = rdv.statut == AccompagnementConstants.RDV_EN_ATTENTE ||
                rdv.statut == AccompagnementConstants.RDV_CONFIRME
        b.btnAnnuler.visibility = if (annulable) View.VISIBLE else View.GONE
        b.btnAnnuler.setOnClickListener { onAnnuler(rdv) }
    }

    private object Diff : DiffUtil.ItemCallback<RendezVousResponse>() {
        override fun areItemsTheSame(a: RendezVousResponse, b: RendezVousResponse) = a.id == b.id
        override fun areContentsTheSame(a: RendezVousResponse, b: RendezVousResponse) = a == b
    }
}
