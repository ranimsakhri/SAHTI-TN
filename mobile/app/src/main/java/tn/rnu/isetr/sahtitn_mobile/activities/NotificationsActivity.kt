package tn.rnu.isetr.sahtitn_mobile.activities

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.NotificationAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityListeBinding
import tn.rnu.isetr.sahtitn_mobile.viewmodels.NotificationViewModel

// BF21 : notifications de l'utilisateur
class NotificationsActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityListeBinding
    private val notificationViewModel: NotificationViewModel by viewModels { viewModelFactory }

    private val adapter = NotificationAdapter { notification ->
        if (!notification.lue) notificationViewModel.marquerLue(notification.id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Notifications"
        binding.toolbar.btnBack.setOnClickListener { finish() }
        binding.tvVide.text = "Aucune notification pour le moment."

        binding.btnAction.visibility = View.VISIBLE
        binding.btnAction.text = "Tout marquer comme lu"
        binding.btnAction.setOnClickListener { notificationViewModel.toutMarquerLu() }

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        notificationViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        notificationViewModel.notificationsResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
                binding.btnAction.visibility =
                    if (liste.any { !it.lue }) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        notificationViewModel.charger()
    }
}
