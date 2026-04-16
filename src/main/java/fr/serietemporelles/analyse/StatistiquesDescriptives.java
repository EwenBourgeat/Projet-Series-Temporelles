package fr.serietemporelles.analyse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Calcule les principales statistiques descriptives d'une serie temporelle
public class StatistiquesDescriptives {

    public static class ResultatStatistiques {
        public final double moyenne;
        public final double variance;
        public final double ecartType;
        public final double minimum;
        public final double maximum;
        public final double mediane;
        public final double autocorrelationLag1;

        public ResultatStatistiques(double moyenne, double variance, double ecartType,
                                    double minimum, double maximum, double mediane,
                                    double autocorrelationLag1) {
            this.moyenne = moyenne;
            this.variance = variance;
            this.ecartType = ecartType;
            this.minimum = minimum;
            this.maximum = maximum;
            this.mediane = mediane;
            this.autocorrelationLag1 = autocorrelationLag1;
        }
    }

    public static ResultatStatistiques calculer(List<Double> serie) {
        if (serie == null || serie.isEmpty()) {
            throw new IllegalArgumentException("La serie ne peut pas etre vide");
        }
        double moyenne = calculerMoyenne(serie);
        double variance = calculerVariance(serie, moyenne);
        double ecartType = Math.sqrt(variance);
        double minimum = Collections.min(serie);
        double maximum = Collections.max(serie);
        double mediane = calculerMediane(serie);
        double autocorrelation = calculerAutocorrelationLag1(serie, moyenne);
        return new ResultatStatistiques(moyenne, variance, ecartType, minimum, maximum, mediane, autocorrelation);
    }

    public static double calculerMoyenne(List<Double> serie) {
        double somme = 0;
        for (double v : serie) somme += v;
        return somme / serie.size();
    }

    public static double calculerVariance(List<Double> serie, double moyenne) {
        double somme = 0;
        for (double v : serie) somme += (v - moyenne) * (v - moyenne);
        return somme / serie.size();
    }

    public static double calculerMediane(List<Double> serie) {
        List<Double> copie = new ArrayList<>(serie);
        Collections.sort(copie);
        int n = copie.size();
        if (n % 2 == 0) {
            return (copie.get(n / 2 - 1) + copie.get(n / 2)) / 2.0;
        } else {
            return copie.get(n / 2);
        }
    }

    public static double calculerAutocorrelationLag1(List<Double> serie, double moyenne) {
        int n = serie.size();
        if (n < 2) return 0;
        double numerateur = 0;
        for (int i = 0; i < n - 1; i++) {
            numerateur += (serie.get(i) - moyenne) * (serie.get(i + 1) - moyenne);
        }
        double denominateur = 0;
        for (double v : serie) {
            denominateur += (v - moyenne) * (v - moyenne);
        }
        if (denominateur == 0) return 0;
        return numerateur / denominateur;
    }
}
