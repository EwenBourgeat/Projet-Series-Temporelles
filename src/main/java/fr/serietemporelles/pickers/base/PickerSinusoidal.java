package fr.serietemporelles.pickers.base;

import ca.uqac.lif.synthia.Picker;

// Picker qui genere une sinusoide : amplitude * sin(2*pi*frequence*t + phase)
public class PickerSinusoidal implements Picker<Double> {

    private double amplitude;
    private double frequence;
    private double phase;
    private int tempsActuel;

    public PickerSinusoidal(double amplitude, double frequence, double phase) {
        this.amplitude = amplitude;
        this.frequence = frequence;
        this.phase = phase;
        this.tempsActuel = 0;
    }

    @Override
    public Double pick() {
        double valeur = amplitude * Math.sin(2 * Math.PI * frequence * tempsActuel + phase);
        tempsActuel++;
        return valeur;
    }

    @Override
    public void reset() {
        tempsActuel = 0;
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerSinusoidal copie = new PickerSinusoidal(amplitude, frequence, phase);
        if (avecEtat) {
            copie.tempsActuel = this.tempsActuel;
        }
        return copie;
    }

    public double getAmplitude() { return amplitude; }
    public double getFrequence() { return frequence; }
    public double getPhase() { return phase; }
}
