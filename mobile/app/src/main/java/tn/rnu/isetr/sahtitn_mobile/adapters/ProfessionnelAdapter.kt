package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemProfessionnelBinding
import tn.rnu.isetr.sahtitn_mobile.models.ProfessionnelResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

class ProfessionnelAdapter(
    private val onClick: (ProfessionnelResponse) -> Unit
) : ListAdapter<ProfessionnelResponse, ProfessionnelAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemProfessionnelBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProfessionnelBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pro = getItem(position)
        val b = holder.binding

        b.tvInitiales.text = FormatUtils.initiales(pro.nomComplet)
        b.tvNom.text = pro.nomComplet
        b.tvType.text = FormatUtils.libelleType(pro.type)
        b.tvSpecialites.text = pro.specialites ?: "Spécialités non renseignées"

        val infos = mutableListOf<String>()
        if (!pro.ville.isNullOrBlank()) infos.add("📍 ${pro.ville}")
        pro.anneesExperience?.let { infos.add("$it ans d'expérience") }
        pro.tarifConsultation?.let { infos.add(FormatUtils.montant(it) + " / séance") }
        b.tvInfos.text = infos.joinToString("  •  ")

        b.root.setOnClickListener { onClick(pro) }
    }

    private object Diff : DiffUtil.ItemCallback<ProfessionnelResponse>() {
        override fun areItemsTheSame(a: ProfessionnelResponse, b: ProfessionnelResponse) = a.id == b.id
        override fun areContentsTheSame(a: ProfessionnelResponse, b: ProfessionnelResponse) = a == b
    }
}
