package fr.serietemporelles.pickers.base;

import ca.uqac.lif.synthia.Picker;

// Picker qui genere une tendance lineaire : f(t) = pente * t + valeurInitiale
public class PickerLineaire implements Picker<Double> {

    private double pente;
    private double valeurInitiale;
    private int tempsActuel;

    public PickerLineaire(double pente, double valeurInitiale) {
        this.pente = pente;
        this.valeurInitiale = valeurInitiale;
        this.tempsActuel = 0;
    }

    @Override
    public Double pick() {
        double valeur = pente * tempsActuel + valeurInitiale;
        tempsActuel++;
        return valeur;
    }

    @Override
    public void reset() {
        tempsActuel = 0;
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerLineaire copie = new PickerLineaire(pente, valeurInitiale);
        if (avecEtat) {
            copie.tempsActuel = this.tempsActuel;
        }
        return copie;
    }

    public double getPente() { return pente; }
    public double getValeurInitiale() { return valeurInitiale; }
}
