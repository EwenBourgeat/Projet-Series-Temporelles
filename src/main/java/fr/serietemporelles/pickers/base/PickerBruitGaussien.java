package fr.serietemporelles.pickers.base;

import ca.uqac.lif.synthia.Picker;
import ca.uqac.lif.synthia.random.GaussianFloat;

// Picker qui genere du bruit gaussien centre sur 0
public class PickerBruitGaussien implements Picker<Double> {

    private double ecartType;
    private GaussianFloat generateur;

    public PickerBruitGaussien(double ecartType) {
        this.ecartType = ecartType;
        this.generateur = new GaussianFloat();
    }

    @Override
    public Double pick() {
        // GaussianFloat retourne une valeur suivant N(0,1), on la scale par ecartType
        float valeurBrute = generateur.pick();
        return (double) valeurBrute * ecartType;
    }

    @Override
    public void reset() {
        generateur.reset();
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerBruitGaussien copie = new PickerBruitGaussien(ecartType);
        if (avecEtat) {
            copie.generateur = (GaussianFloat) generateur.duplicate(true);
        }
        return copie;
    }

    public double getEcartType() { return ecartType; }
}
