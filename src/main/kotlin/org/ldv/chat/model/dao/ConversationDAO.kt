package org.ldv.chat.model.dao

import org.ldv.chat.model.entity.Conversation
import org.ldv.chat.model.entity.Utilisateur
import org.springframework.data.jpa.repository.JpaRepository

interface ConversationDAO : JpaRepository<Conversation, Long > {
    fun findAllByOrderByDateDerniereModificationDesc(): List<Conversation>
    fun findAllByUtilisateurOrderByDateDerniereModificationDesc(
        utilisateur: Utilisateur
    ): List<Conversation>

    fun findByIdAndUtilisateur(
        id: Long,
        utilisateur: Utilisateur
    ): Conversation?
}

