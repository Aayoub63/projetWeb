package fr.donetvous.compte.web;

import fr.donetvous.commun.securite.Role;

/** Représentation du compte connecté (/moi). */
public record CompteVue(Long id, String email, String nomAffiche, Role role) {
}
