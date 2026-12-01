package fr.donetvous.commun.securite;

/** Un compte possède un seul rôle : un administrateur n'est pas un membre. */
public enum Role {
    MEMBRE,
    ADMIN;

    /** Nom de l'autorité Spring Security correspondante (ROLE_MEMBRE ou ROLE_ADMIN). */
    public String autorite() {
        return "ROLE_" + name();
    }
}
