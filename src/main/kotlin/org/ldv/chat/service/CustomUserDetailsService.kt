
package org.ldv.chat.service

import org.ldv.chat.model.dao.UtilisateurDAO
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val utilisateurDAO: UtilisateurDAO
) : UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {

        println("Tentative de connexion avec : $email")

        val utilisateur = utilisateurDAO
            .findByEmailIgnoreCase(email = email)
            ?: throw UsernameNotFoundException(
                "Utilisateur introuvable : $email"
            )

        println("Utilisateur trouvé : ${utilisateur.email}")
        println("Compte actif : ${utilisateur.actif}")
        println("Rôle : ${utilisateur.role.nomLogique}")

        return User.builder()
            .username(utilisateur.email)
            .password(utilisateur.motDePasse)
            .authorities(utilisateur.role.nomLogique)
            .disabled(!utilisateur.actif)
            .build()
    }
}
