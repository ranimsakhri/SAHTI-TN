package tn.rnu.isetr.sahtitn_mobile.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import tn.rnu.isetr.sahtitn_mobile.databinding.ItemCreneauBinding
import tn.rnu.isetr.sahtitn_mobile.models.CreneauResponse
import tn.rnu.isetr.sahtitn_mobile.utils.FormatUtils

// Liste de créneaux avec sélection unique
class CreneauAdapter(
    private val onSelection: (CreneauResponse) -> Unit
) : ListAdapter<CreneauResponse, CreneauAdapter.ViewHolder>(Diff) {

    private var idSelectionne: Long? = null

    class ViewHolder(val binding: ItemCreneauBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCreneauBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val creneau = getItem(position)
        val b = holder.binding
        val selectionne = creneau.id == idSelectionne

        b.tvJour.text = FormatUtils.jourComplet(creneau.date)
        b.tvHoraire.text = FormatUtils.heure(creneau.heureDebut) + " – " + FormatUtils.heure(creneau.heureFin)

        val epaisseur = (3 * b.root.resources.displayMetrics.density).toInt()
        b.cardCreneau.strokeWidth = if (selectionne) epaisseur else 0
        b.tvCoche.visibility = if (selectionne) View.VISIBLE else View.GONE

        b.cardCreneau.alpha = if (creneau.disponible) 1f else 0.5f
        b.cardCreneau.isEnabled = creneau.disponible

        b.cardCreneau.setOnClickListener {
            if (!creneau.disponible) return@setOnClickListener
            idSelectionne = creneau.id
            onSelection(creneau)
            notifyDataSetChanged()
        }
    }

    private object Diff : DiffUtil.ItemCallback<CreneauResponse>() {
        override fun areItemsTheSame(a: CreneauResponse, b: CreneauResponse) = a.id == b.id
        override fun areContentsTheSame(a: CreneauResponse, b: CreneauResponse) = a == b
    }
}
