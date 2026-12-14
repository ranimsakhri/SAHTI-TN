package tn.rnu.isetr.sahtitn_mobile.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemPlanBinding
import tn.rnu.isetr.sahtitn_mobile.models.PlanResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

// Affiche un plan alimentaire (BF19) ou un programme sportif (BF20)
class PlanAdapter : ListAdapter<PlanResponse, PlanAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemPlanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPlanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val plan = getItem(position)
        val b = holder.binding
        val ctx = b.root.context

        b.tvTitrePlan.text = plan.titre

        val periode = if (!plan.dateDebut.isNullOrBlank() && !plan.dateFin.isNullOrBlank()) {
            " • du ${FormatUtils.date(plan.dateDebut)} au ${FormatUtils.date(plan.dateFin)}"
        } else ""
        b.tvAuteurPlan.text = "Par ${plan.auteurNom ?: "votre professionnel"}$periode"

        b.layoutLignesPlan.removeAllViews()
        plan.lignes.forEach { ligne ->
            val entete = listOfNotNull(ligne.jour, ligne.titre).filter { it.isNotBlank() }.joinToString(" — ")
            val vue = TextView(ctx).apply {
                text = buildString {
                    if (entete.isNotEmpty()) append(entete)
                    if (!ligne.detail.isNullOrBlank()) {
                        if (isNotEmpty()) append("\n")
                        append(ligne.detail)
                    }
                }
                setTextColor("#263B2B".toColorInt())
                textSize = 14f
                setPadding(0, 6, 0, 6)
            }
            b.layoutLignesPlan.addView(vue)
        }

        b.tvConseilsPlan.text = "💡 ${plan.conseils}"
        b.tvConseilsPlan.visibility = if (plan.conseils.isNullOrBlank()) View.GONE else View.VISIBLE
    }

    private object Diff : DiffUtil.ItemCallback<PlanResponse>() {
        override fun areItemsTheSame(a: PlanResponse, b: PlanResponse) = a.id == b.id
        override fun areContentsTheSame(a: PlanResponse, b: PlanResponse) = a == b
    }
}
