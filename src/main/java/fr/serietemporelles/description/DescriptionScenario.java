package fr.serietemporelles.description;

// Contient la description d'un signal en deux formats : texte lisible et JSON
public class DescriptionScenario {

    private String descriptionTexte;
    private String descriptionJson;

    public DescriptionScenario(String descriptionTexte, String descriptionJson) {
        this.descriptionTexte = descriptionTexte;
        this.descriptionJson = descriptionJson;
    }

    public String getDescriptionTexte() { return descriptionTexte; }
    public String getDescriptionJson() { return descriptionJson; }
}
