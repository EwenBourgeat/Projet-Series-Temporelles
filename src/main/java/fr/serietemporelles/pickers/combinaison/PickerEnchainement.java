package fr.serietemporelles.pickers.combinaison;

import ca.uqac.lif.synthia.Picker;
import java.util.ArrayList;
import java.util.List;

// Enchaine plusieurs Pickers en sequence, chacun actif pendant un nombre de points defini
public class PickerEnchainement implements Picker<Double> {

    private List<Picker<Double>> segments;
    private List<Integer> nombrePointsParSegment;
    private int indexSegmentActuel;
    private int pointsDansSegmentActuel;

    public PickerEnchainement() {
        this.segments = new ArrayList<>();
        this.nombrePointsParSegment = new ArrayList<>();
        this.indexSegmentActuel = 0;
        this.pointsDansSegmentActuel = 0;
    }

    public void ajouterSegment(Picker<Double> picker, int nombrePoints) {
        segments.add(picker);
        nombrePointsParSegment.add(nombrePoints);
    }

    @Override
    public Double pick() {
        if (segments.isEmpty()) return 0.0;

        if (indexSegmentActuel >= segments.size()) {
            indexSegmentActuel = segments.size() - 1;
        }

        while (indexSegmentActuel < segments.size() - 1
               && pointsDansSegmentActuel >= nombrePointsParSegment.get(indexSegmentActuel)) {
            indexSegmentActuel++;
            pointsDansSegmentActuel = 0;
        }

        double valeur = segments.get(indexSegmentActuel).pick();
        pointsDansSegmentActuel++;
        return valeur;
    }

    @Override
    public void reset() {
        for (Picker<Double> p : segments) {
            p.reset();
        }
        indexSegmentActuel = 0;
        pointsDansSegmentActuel = 0;
    }

    @Override
    public Picker<Double> duplicate(boolean avecEtat) {
        PickerEnchainement copie = new PickerEnchainement();
        for (int i = 0; i < segments.size(); i++) {
            copie.ajouterSegment(segments.get(i).duplicate(avecEtat), nombrePointsParSegment.get(i));
        }
        if (avecEtat) {
            copie.indexSegmentActuel = this.indexSegmentActuel;
            copie.pointsDansSegmentActuel = this.pointsDansSegmentActuel;
        }
        return copie;
    }

    public List<Picker<Double>> getSegments() { return segments; }
    public List<Integer> getNombrePointsParSegment() { return nombrePointsParSegment; }
}
