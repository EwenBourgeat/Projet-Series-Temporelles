package fr.serietemporelles.pickers.evenements;

import ca.uqac.lif.synthia.Picker;

// Ajoute un saut de valeur a partir d'un instant donne
public class PickerSaut implements Picker<Double> {

    private Picker<Double> source;
    private int instantSaut;
    private double amplitudeSaut;
    private int tempsActuel;

    public PickerSaut(Picker<Double> source, int instantSaut, double amplitudeSaut) {
        this.source = source;
        this.instantSaut = instantSaut;
        this.amplitudeSaut = amplitudeSaut;
        this.tempsActuel = 0;
    }

    @Override
    public Double pick() {
        double valeur = source.pick();
        if (tempsActuel >= instantSaut) {
            valeur += amplitudeSaut;
        }
        tempsActuel++;
        return valeur;
    }

    @Override
    public void reset() {
        source.reset();
        tempsActuel = 0;
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerSaut copie = new PickerSaut(source.duplicate(avecEtat), instantSaut, amplitudeSaut);
        if (avecEtat) {
            copie.tempsActuel = this.tempsActuel;
        }
        return copie;
    }

    public int getInstantSaut() { return instantSaut; }
    public double getAmplitudeSaut() { return amplitudeSaut; }
}
