
package org.ldv.chat.controller

import org.ldv.chat.model.dao.ConversationDAO
import org.ldv.chat.model.dao.MessageDAO
import org.ldv.chat.model.dao.ModeleIADAO
import org.ldv.chat.model.dao.UtilisateurDAO
import org.ldv.chat.model.entity.*
import org.ldv.chat.service.IAServiceFactory
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.server.ResponseStatusException
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Controller
class ChatController(
    private val iaServiceFactory: IAServiceFactory,
    private val conversationDAO: ConversationDAO,
    private val messageDAO: MessageDAO,
    private val modeleIADAO: ModeleIADAO,
    private val utilisateurDAO: UtilisateurDAO
) {

    // Récupération de l'utilisateur connecté
    private fun getUtilisateurConnecte(authentication: Authentication): Utilisateur {
        return utilisateurDAO.findByEmailIgnoreCase(authentication.name)
            ?: throw UsernameNotFoundException("Utilisateur introuvable")
    }

    // Redirection de la page d'accueil vers la connexion
    @GetMapping("/")
    fun accueilPrincipal(): String {
        return "redirect:/login"
    }

    // Page de connexion
    @GetMapping("/login")
    fun login(model: Model): String {
        model.addAttribute("pageConnexion", true)
        return "auth/connexion"
    }

    // Page d'accueil : liste des conversations de l'utilisateur connecté
    @GetMapping("/chat")
    fun accueil(
        model: Model,
        authentication: Authentication
    ): String {

        val utilisateur = getUtilisateurConnecte(authentication)

        model.addAttribute("conversation", null)
        model.addAttribute("utilisateur", utilisateur)
        model.addAttribute("modeles", modeleIADAO.findAll())
        model.addAttribute("messages", emptyList<Message>())
        model.addAttribute(
            "conversations",
            conversationDAO.findAllByUtilisateurOrderByDateDerniereModificationDesc(utilisateur)
        )

        return "utilisateur/chat"
    }

    // Création d'une nouvelle conversation
    @PostMapping("/conversations")
    fun creerConversation(
        @RequestParam prompt: String,
        @RequestParam idModele: Long,
        authentication: Authentication
    ): String {

        val utilisateur = getUtilisateurConnecte(authentication)

        val modele = modeleIADAO.findById(idModele)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Modèle IA introuvable"
                )
            }

        val conversation = Conversation(
            titre = prompt.take(50),
            dateCreation = LocalDateTime.now(),
            modeleIA = modele,
            utilisateur = utilisateur
        )

        val conversationEnregistree = conversationDAO.save(conversation)

        val messageUtilisateur = Message(
            contenu = prompt,
            dateCreation = LocalDateTime.now(),
            typeMessage = TypeMessage.UTILISATEUR,
            conversation = conversationEnregistree
        )

        messageDAO.save(messageUtilisateur)

        try {
            val iaService = iaServiceFactory.getService(modele)
            val reponse = iaService.envoyerPrompt(prompt, modele)

            val messageAssistant = Message(
                contenu = reponse,
                dateCreation = LocalDateTime.now(),
                typeMessage = TypeMessage.ASSISTANT,
                conversation = conversationEnregistree
            )

            messageDAO.save(messageAssistant)

        } catch (e: Exception) {
            println("Erreur lors de l’appel au modèle ${modele.nom} : ${e.message}")
        }

        conversationEnregistree.dateDerniereModification = LocalDateTime.now()
        conversationDAO.save(conversationEnregistree)

        return "redirect:/conversations/${conversationEnregistree.id}"
    }

    // Affichage d'une conversation appartenant à l'utilisateur connecté
    @GetMapping("/conversations/{id}")
    fun afficherConversation(
        @PathVariable id: Long,
        model: Model,
        authentication: Authentication
    ): String {

        val utilisateur = getUtilisateurConnecte(authentication)

        val conversation = conversationDAO.findByIdAndUtilisateur(id, utilisateur)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

        model.addAttribute("utilisateur", utilisateur)
        model.addAttribute("modeles", modeleIADAO.findAll())
        model.addAttribute(
            "conversations",
            conversationDAO.findAllByUtilisateurOrderByDateDerniereModificationDesc(utilisateur)
        )

        model.addAttribute("conversation", conversation)
        model.addAttribute(
            "messages",
            conversation.messages.sortedBy { it.dateCreation }
        )

        return "utilisateur/chat"
    }

    // Envoi d'un message dans une conversation appartenant à l'utilisateur connecté
    @PostMapping("/conversations/{id}/messages")
    fun envoyerMessage(
        @PathVariable id: Long,
        @RequestParam prompt: String,
        authentication: Authentication
    ): String {

        val utilisateur = getUtilisateurConnecte(authentication)

        val conversation = conversationDAO.findByIdAndUtilisateur(id, utilisateur)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

        val messageUtilisateur = Message(
            contenu = prompt,
            dateCreation = LocalDateTime.now(),
            typeMessage = TypeMessage.UTILISATEUR,
            conversation = conversation
        )

        messageDAO.save(messageUtilisateur)

        try {
            val modele = conversation.modeleIA!!
            val iaService = iaServiceFactory.getService(modele)
            val reponse = iaService.envoyerPrompt(prompt, modele)

            val messageAssistant = Message(
                contenu = reponse,
                dateCreation = LocalDateTime.now(),
                typeMessage = TypeMessage.ASSISTANT,
                conversation = conversation
            )

            messageDAO.save(messageAssistant)

        } catch (e: Exception) {
            println("Erreur lors de l'appel à ${conversation.modeleIA!!.nom} : ${e.message}")
        }

        conversation.dateDerniereModification = LocalDateTime.now()
        conversationDAO.save(conversation)

        return "redirect:/conversations/$id"
    }

    // Suppression d'une conversation appartenant à l'utilisateur connecté
    @PostMapping("/conversations/{id}/supprimer")
    @Transactional
    fun supprimerConversation(
        @PathVariable id: Long,
        authentication: Authentication
    ): String {

        val utilisateur = getUtilisateurConnecte(authentication)

        val conversation = conversationDAO.findByIdAndUtilisateur(id, utilisateur)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

        messageDAO.deleteAllByConversation_Id(id)
        conversationDAO.delete(conversation)

        return "redirect:/chat"
    }
}
