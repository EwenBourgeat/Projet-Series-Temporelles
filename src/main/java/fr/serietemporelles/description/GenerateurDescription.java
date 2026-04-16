package fr.serietemporelles.description;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

// Construit la description textuelle et JSON d'un signal a partir de ses composants
public class GenerateurDescription {

    private List<String> partiesTexte;
    private JSONArray composantsJson;

    public GenerateurDescription() {
        this.partiesTexte = new ArrayList<>();
        this.composantsJson = new JSONArray();
    }

    public void ajouterLineaire(double pente, double valeurInitiale) {
        partiesTexte.add(String.format("tendance lineaire (pente=%.2f, valeur initiale=%.2f)", pente, valeurInitiale));
        JSONObject obj = new JSONObject();
        obj.put("type", "lineaire");
        obj.put("pente", pente);
        obj.put("valeur_initiale", valeurInitiale);
        composantsJson.put(obj);
    }

    public void ajouterSinusoide(double amplitude, double frequence, double phase) {
        partiesTexte.add(String.format("sinusoide (amplitude=%.2f, frequence=%.2fHz, phase=%.2f)", amplitude, frequence, phase));
        JSONObject obj = new JSONObject();
        obj.put("type", "sinusoide");
        obj.put("amplitude", amplitude);
        obj.put("frequence", frequence);
        obj.put("phase", phase);
        composantsJson.put(obj);
    }

    public void ajouterBruitGaussien(double ecartType) {
        partiesTexte.add(String.format("bruit gaussien (ecart-type=%.2f)", ecartType));
        JSONObject obj = new JSONObject();
        obj.put("type", "bruit_gaussien");
        obj.put("ecart_type", ecartType);
        composantsJson.put(obj);
    }

    public void ajouterSaut(int instant, double amplitude) {
        partiesTexte.add(String.format("saut de %+.2f a t=%d", amplitude, instant));
        JSONObject obj = new JSONObject();
        obj.put("type", "saut");
        obj.put("instant", instant);
        obj.put("amplitude", amplitude);
        composantsJson.put(obj);
    }

    public void ajouterInterruption(int debut, int fin) {
        partiesTexte.add(String.format("interruption de t=%d a t=%d", debut, fin));
        JSONObject obj = new JSONObject();
        obj.put("type", "interruption");
        obj.put("debut", debut);
        obj.put("fin", fin);
        composantsJson.put(obj);
    }

    public void ajouterChangementRegime(int instant, double nouvellePente) {
        partiesTexte.add(String.format("changement de regime a t=%d (nouvelle pente=%.2f)", instant, nouvellePente));
        JSONObject obj = new JSONObject();
        obj.put("type", "changement_regime");
        obj.put("instant", instant);
        obj.put("nouvelle_pente", nouvellePente);
        composantsJson.put(obj);
    }

    public DescriptionScenario generer() {
        StringBuilder sb = new StringBuilder("Signal compose de : ");
        for (int i = 0; i < partiesTexte.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(partiesTexte.get(i));
        }
        sb.append(".");

        JSONObject racine = new JSONObject();
        racine.put("type", "composition");
        racine.put("composants", composantsJson);

        return new DescriptionScenario(sb.toString(), racine.toString(2));
    }
}
