package tn.rnu.isetr.sahtitn_mobile.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.rnu.isetr.sahtitn_mobile.adapters.MessageAdapter
import tn.rnu.isetr.sahtitn_mobile.databinding.ActivityChatBinding
import tn.rnu.isetr.sahtitn_mobile.utils.AccompagnementConstants
import tn.rnu.isetr.sahtitn_mobile.viewmodels.MessagerieViewModel

// BF17 : messagerie client <-> professionnel
class ChatActivity : BaseAccompagnementActivity() {

    private lateinit var binding: ActivityChatBinding

    private val messagerieViewModel: MessagerieViewModel by viewModels { viewModelFactory }

    private val adapter = MessageAdapter()

    private var conversationId: Long = -1L
    private var nombreMessages = 0

    companion object {
        // Rafraîchissement périodique des messages (toutes les 5 secondes)
        private const val INTERVALLE_RAFRAICHISSEMENT_MS = 5000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        conversationId = intent.getLongExtra(AccompagnementConstants.EXTRA_CONVERSATION_ID, -1L)
        if (conversationId == -1L) {
            finish()
            return
        }

        binding.toolbar.tvTitreToolbar.text =
            intent.getStringExtra(AccompagnementConstants.EXTRA_CONVERSATION_NOM) ?: "Conversation"
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        binding.recyclerMessages.layoutManager = layoutManager
        binding.recyclerMessages.adapter = adapter

        messagerieViewModel.messagesResult.observe(this) { result ->
            result.onSuccess { messages ->
                val nouveau = messages.size > nombreMessages
                nombreMessages = messages.size

                adapter.submitList(messages) {
                    if (nouveau && messages.isNotEmpty()) {
                        binding.recyclerMessages.scrollToPosition(messages.size - 1)
                    }
                }
                binding.tvVide.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
            }
            // Erreurs de rafraîchissement silencieuses, sauf accès Premium refusé
            result.onFailure {
                if (it is tn.rnu.isetr.sahtitn_mobile.utils.PremiumRequiredException) gererErreur(it)
            }
        }

        messagerieViewModel.envoiResult.observe(this) { result ->
            result.onSuccess { binding.etMessage.text?.clear() }
            result.onFailure { gererErreur(it) }
        }

        binding.btnEnvoyer.setOnClickListener {
            val contenu = binding.etMessage.text.toString().trim()
            if (contenu.isEmpty()) {
                Toast.makeText(this, "Écrivez un message", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            messagerieViewModel.envoyerMessage(conversationId, contenu)
        }

        // Chargement initial puis actualisation tant que l'écran est visible
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    messagerieViewModel.chargerMessages(conversationId)
                    delay(INTERVALLE_RAFRAICHISSEMENT_MS)
                }
            }
        }
    }
}
