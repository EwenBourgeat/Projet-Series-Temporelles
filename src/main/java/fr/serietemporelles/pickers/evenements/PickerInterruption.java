package fr.serietemporelles.pickers.evenements;

import ca.uqac.lif.synthia.Picker;

// Remet le signal a 0 entre deux instants (simule une coupure)
public class PickerInterruption implements Picker<Double> {

    private Picker<Double> source;
    private int debutInterruption;
    private int finInterruption;
    private int tempsActuel;

    public PickerInterruption(Picker<Double> source, int debutInterruption, int finInterruption) {
        this.source = source;
        this.debutInterruption = debutInterruption;
        this.finInterruption = finInterruption;
        this.tempsActuel = 0;
    }

    @Override
    public Double pick() {
        double valeur = source.pick();
        if (tempsActuel >= debutInterruption && tempsActuel < finInterruption) {
            valeur = 0.0;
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
        PickerInterruption copie = new PickerInterruption(
            source.duplicate(avecEtat), debutInterruption, finInterruption);
        if (avecEtat) {
            copie.tempsActuel = this.tempsActuel;
        }
        return copie;
    }

    public int getDebutInterruption() { return debutInterruption; }
    public int getFinInterruption() { return finInterruption; }
}
