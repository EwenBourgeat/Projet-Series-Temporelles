package fr.serietemporelles.pickers.evenements;

import ca.uqac.lif.synthia.Picker;

// Change la pente du signal a partir d'un instant donne
public class PickerChangementRegime implements Picker<Double> {

    private Picker<Double> source;
    private int instantChangement;
    private double nouvellePente;
    private int tempsActuel;
    private double valeurAuChangement;
    private boolean changementAtteint;

    public PickerChangementRegime(Picker<Double> source, int instantChangement, double nouvellePente) {
        this.source = source;
        this.instantChangement = instantChangement;
        this.nouvellePente = nouvellePente;
        this.tempsActuel = 0;
        this.valeurAuChangement = 0;
        this.changementAtteint = false;
    }

    @Override
    public Double pick() {
        double valeur;
        if (tempsActuel < instantChangement) {
            valeur = source.pick();
            if (tempsActuel == instantChangement - 1) {
                valeurAuChangement = valeur;
                changementAtteint = true;
            }
        } else {
            source.pick(); // consomme la source pour rester synchronise
            if (!changementAtteint) {
                valeurAuChangement = 0;
                changementAtteint = true;
            }
            int delta = tempsActuel - instantChangement;
            valeur = valeurAuChangement + nouvellePente * delta;
        }
        tempsActuel++;
        return valeur;
    }

    @Override
    public void reset() {
        source.reset();
        tempsActuel = 0;
        valeurAuChangement = 0;
        changementAtteint = false;
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerChangementRegime copie = new PickerChangementRegime(
            source.duplicate(avecEtat), instantChangement, nouvellePente);
        if (avecEtat) {
            copie.tempsActuel = this.tempsActuel;
            copie.valeurAuChangement = this.valeurAuChangement;
            copie.changementAtteint = this.changementAtteint;
        }
        return copie;
    }

    public int getInstantChangement() { return instantChangement; }
    public double getNouvellePente() { return nouvellePente; }
}
