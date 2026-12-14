package tn.rnu.isetr.sahtitn_mobile.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tn.rnu.isetr.sahtitn_mobile.adapters.ConversationAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityListeBinding
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.viewmodels.MessagerieViewModel

// BF17 : liste des conversations avec les professionnels
class ConversationsActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityListeBinding

    private val messagerieViewModel: MessagerieViewModel by viewModels { viewModelFactory }

    private val adapter = ConversationAdapter { conversation ->
        val intent = Intent(this, ChatActivity::class.java)
        intent.putExtra(AccompagnementConstants.EXTRA_CONVERSATION_ID, conversation.id)
        intent.putExtra(AccompagnementConstants.EXTRA_CONVERSATION_NOM, conversation.professionnelNom)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvTitreToolbar.text = "Messagerie"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.tvVide.text =
            "Aucune conversation pour le moment.\nElles apparaissent dès qu'un professionnel accepte votre demande."

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        messagerieViewModel.isLoading.observe(this) { chargement ->
            binding.progress.visibility = if (chargement) View.VISIBLE else View.GONE
        }

        messagerieViewModel.conversationsResult.observe(this) { result ->
            result.onSuccess { liste ->
                adapter.submitList(liste)
                binding.tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
            }
            result.onFailure { gererErreur(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        messagerieViewModel.chargerConversations()
    }
}
