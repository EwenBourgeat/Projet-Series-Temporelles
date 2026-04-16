package fr.serietemporelles.pickers.combinaison;

import ca.uqac.lif.synthia.Picker;
import java.util.ArrayList;
import java.util.List;

// Additionne les valeurs de plusieurs Pickers a chaque pas de temps
public class PickerSuperposition implements Picker<Double> {

    private List<Picker<Double>> listePickers;

    @SafeVarargs
    public PickerSuperposition(Picker<Double>... pickers) {
        this.listePickers = new ArrayList<>();
        for (Picker<Double> p : pickers) {
            listePickers.add(p);
        }
    }

    @Override
    public Double pick() {
        double somme = 0;
        for (Picker<Double> p : listePickers) {
            somme += p.pick();
        }
        return somme;
    }

    @Override
    public void reset() {
        for (Picker<Double> p : listePickers) {
            p.reset();
        }
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        @SuppressWarnings("unchecked")
        Picker<Double>[] copies = new Picker[listePickers.size()];
        for (int i = 0; i < listePickers.size(); i++) {
            copies[i] = listePickers.get(i).duplicate(avecEtat);
        }
        return new PickerSuperposition(copies);
    }

    public List<Picker<Double>> getListePickers() { return listePickers; }
}
