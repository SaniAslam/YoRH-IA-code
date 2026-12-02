package org.ldv.chat.controller.admin

import org.ldv.chat.model.dao.ModeleIADAO
import org.ldv.chat.model.dao.FournisseurIADAO
import org.ldv.chat.model.entity.ModeleIA
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/admin/modeles-ia")
class ModeleIAController(
    private val modeleIADAO: ModeleIADAO,
    private val fournisseurIADAO: FournisseurIADAO
) {

    // GET /admin/modeles-ia
    // Liste des modèles
    @GetMapping
    fun index(model: Model): String {
        model.addAttribute("modeles", modeleIADAO.findAll())
        return "admin/modeleIA/index"
    }

    // GET /admin/modeles-ia/create
    // Formulaire de création
    @GetMapping("/create")
    fun create(model: Model): String {
        model.addAttribute("fournisseurs", fournisseurIADAO.findAll())
        return "admin/modeleIA/create"
    }

    // POST /admin/modeles-ia
    // Enregistrement d'un modèle
    @PostMapping
    fun store(
        @RequestParam nom: String,
        @RequestParam urlAPI: String,
        @RequestParam description: String,
        @RequestParam cheminLogo: String,
        @RequestParam fournisseurId: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        val fournisseur = fournisseurIADAO.findById(fournisseurId)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Fournisseur introuvable"
                )
            }

        val modele = ModeleIA(
            nom = nom,
            urlAPI = urlAPI,
            description = description,
            cheminLogo = cheminLogo,
            fourniseurIA = fournisseur
        )

        modeleIADAO.save(modele)

        redirectAttributes.addFlashAttribute(
            "success",
            "Le modèle IA a été créé avec succès."
        )

        return "redirect:/admin/modeles-ia"
    }

    // GET /admin/modeles-ia/{id}
    // Détails d'un modèle
    @GetMapping("/{id}")
    fun show(
        @PathVariable id: Long,
        model: Model
    ): String {

        val modele = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        model.addAttribute("modele", modele)

        return "admin/modeleIA/show"
    }

    // GET /admin/modeles-ia/{id}/edit
    // Formulaire de modification
    @GetMapping("/{id}/edit")
    fun edit(
        @PathVariable id: Long,
        model: Model
    ): String {

        val modele = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        model.addAttribute("modele", modele)
        model.addAttribute("fournisseurs", fournisseurIADAO.findAll())

        return "admin/modeleIA/edit"
    }

    // PUT /admin/modeles-ia/{id}
    // Enregistrement des modifications
    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestParam nom: String,
        @RequestParam urlAPI: String,
        @RequestParam description: String,
        @RequestParam cheminLogo: String,
        @RequestParam fournisseurId: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        val modele = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        val fournisseur = fournisseurIADAO.findById(fournisseurId)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Fournisseur introuvable"
                )
            }

        modele.nom = nom
        modele.urlAPI = urlAPI
        modele.description = description
        modele.cheminLogo = cheminLogo
        modele.fourniseurIA = fournisseur

        modeleIADAO.save(modele)

        redirectAttributes.addFlashAttribute(
            "success",
            "Le modèle IA a été modifié avec succès."
        )

        return "redirect:/admin/modeles-ia"
    }

    // DELETE /admin/modeles-ia/{id}
    // Suppression d'un modèle
    @DeleteMapping("/{id}")
    fun destroy(
        @PathVariable id: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        val modele = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        if (modele.conversations.isNotEmpty()) {
            redirectAttributes.addFlashAttribute(
                "error",
                "Impossible de supprimer ce modèle : il est utilisé par une ou plusieurs conversations."
            )

            return "redirect:/admin/modeles-ia"
        }

        modeleIADAO.delete(modele)

        redirectAttributes.addFlashAttribute(
            "success",
            "Le modèle IA a été supprimé avec succès."
        )

        return "redirect:/admin/modeles-ia"
    }
}
