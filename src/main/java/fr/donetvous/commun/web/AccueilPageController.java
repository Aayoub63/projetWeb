package fr.donetvous.commun.web;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Page d'accueil HTML : renvoie vers la liste des annonces. */
@Controller
@PageHtml
public class AccueilPageController {

    /** La page d'accueil est la liste des annonces. */
    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String accueil() {
        return "redirect:/annonces";
    }
}
