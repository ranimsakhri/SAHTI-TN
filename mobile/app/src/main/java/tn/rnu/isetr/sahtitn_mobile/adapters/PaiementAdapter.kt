package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemPaiementBinding
import tn.rnu.isetr.sahtitn_mobile.models.PaiementResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils
import tn.rnu.isetr.sahtitn_mobile.utils.StatutUi

class PaiementAdapter : ListAdapter<PaiementResponse, PaiementAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemPaiementBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPaiementBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val paiement = getItem(position)
        val b = holder.binding

        b.tvPlan.text = FormatUtils.libellePlan(paiement.plan)
        b.tvDate.text = FormatUtils.dateHeure(paiement.datePaiement)
        b.tvMontant.text = FormatUtils.montant(paiement.montant, paiement.devise)
        StatutUi.appliquerPaiement(b.tvStatut, paiement.statut)

        if (paiement.reference.isNullOrBlank()) {
            b.tvReference.visibility = View.GONE
        } else {
            b.tvReference.visibility = View.VISIBLE
            b.tvReference.text = "Réf. " + paiement.reference
        }
    }

    private object Diff : DiffUtil.ItemCallback<PaiementResponse>() {
        override fun areItemsTheSame(a: PaiementResponse, b: PaiementResponse) = a.id == b.id && a.reference == b.reference
        override fun areContentsTheSame(a: PaiementResponse, b: PaiementResponse) = a == b
    }
}
