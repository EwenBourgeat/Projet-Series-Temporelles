package fr.serietemporelles.analyse;

import java.util.ArrayList;
import java.util.List;

// Detection d'anomalies par fenetre glissante (compare chaque point a son contexte local)
public class DetecteurAnomalies {

    // Methode 1 : fenetre glissante, seuil a 3 sigma
    public static List<Integer> detecterParFenetreGlissante(List<Double> serie) {
        List<Integer> anomalies = new ArrayList<>();
        int n = serie.size();

        for (int i = 1; i < n; i++) {
            int debut = Math.max(0, i - 20);
            List<Double> fenetre = serie.subList(debut, i);

            if (fenetre.size() < 2) continue;

            double moyenne = StatistiquesDescriptives.calculerMoyenne(fenetre);
            double variance = StatistiquesDescriptives.calculerVariance(fenetre, moyenne);
            double ecartType = Math.sqrt(variance);

            if (ecartType == 0) continue;

            double ecart = Math.abs(serie.get(i) - moyenne) / ecartType;
            if (ecart > 3.0) {
                anomalies.add(i);
            }
        }
        return anomalies;
    }

    // Methode 2 : IQR glissant, seuil a 1.5*IQR
    public static List<Integer> detecterParIQR(List<Double> serie) {
        List<Integer> anomalies = new ArrayList<>();
        int n = serie.size();

        for (int i = 1; i < n; i++) {
            int debut = Math.max(0, i - 20);
            List<Double> fenetre = new ArrayList<>(serie.subList(debut, i));

            if (fenetre.size() < 4) continue;

            fenetre.sort(null);

            double q1 = calculerQuantile(fenetre, 0.25);
            double q3 = calculerQuantile(fenetre, 0.75);
            double iqr = q3 - q1;

            if (iqr == 0) continue;

            double v = serie.get(i);
            if (v < q1 - 1.5 * iqr || v > q3 + 1.5 * iqr) {
                anomalies.add(i);
            }
        }
        return anomalies;
    }

    private static double calculerQuantile(List<Double> serieTriee, double p) {
        int n = serieTriee.size();
        double index = p * (n - 1);
        int inf = (int) Math.floor(index);
        int sup = (int) Math.ceil(index);
        if (inf == sup) return serieTriee.get(inf);
        return serieTriee.get(inf) * (sup - index) + serieTriee.get(sup) * (index - inf);
    }
}
