package fr.serietemporelles.analyse;

import java.util.List;

// Analyse frequentielle par FFT (algorithme de Cooley-Tukey)
public class AnalyseurFFT {

    // Retourne le spectre d'amplitude (moitie positive). Zero-padding si necessaire.
    public static double[] calculerSpectreAmplitude(List<Double> serie) {
        int n = serie.size();
        int taille = prochainePuissanceDe2(n);

        double[] reel = new double[taille];
        double[] imaginaire = new double[taille];
        for (int i = 0; i < n; i++) {
            reel[i] = serie.get(i);
        }

        fft(reel, imaginaire, taille);

        int moitie = taille / 2 + 1;
        double[] spectre = new double[moitie];
        for (int i = 0; i < moitie; i++) {
            spectre[i] = Math.sqrt(reel[i] * reel[i] + imaginaire[i] * imaginaire[i]) / taille;
        }
        return spectre;
    }

    // Retourne les frequences normalisees correspondant au spectre (0 a 0.5)
    public static double[] calculerFrequences(int tailleSerie) {
        int taille = prochainePuissanceDe2(tailleSerie);
        int moitie = taille / 2 + 1;
        double[] freq = new double[moitie];
        for (int i = 0; i < moitie; i++) {
            freq[i] = (double) i / taille;
        }
        return freq;
    }

    // FFT iterative de Cooley-Tukey (in-place)
    private static void fft(double[] reel, double[] imaginaire, int n) {
        // bit-reversal permutation
        int j = 0;
        for (int i = 1; i < n; i++) {
            int bit = n >> 1;
            while (j >= bit) {
                j -= bit;
                bit >>= 1;
            }
            j += bit;
            if (i < j) {
                double tmpR = reel[i]; reel[i] = reel[j]; reel[j] = tmpR;
                double tmpI = imaginaire[i]; imaginaire[i] = imaginaire[j]; imaginaire[j] = tmpI;
            }
        }

        // papillons
        for (int len = 2; len <= n; len <<= 1) {
            double angle = -2.0 * Math.PI / len;
            double wR = Math.cos(angle);
            double wI = Math.sin(angle);

            for (int i = 0; i < n; i += len) {
                double curR = 1.0;
                double curI = 0.0;

                for (int k = 0; k < len / 2; k++) {
                    double uR = reel[i + k];
                    double uI = imaginaire[i + k];
                    double vR = reel[i + k + len / 2] * curR - imaginaire[i + k + len / 2] * curI;
                    double vI = reel[i + k + len / 2] * curI + imaginaire[i + k + len / 2] * curR;

                    reel[i + k] = uR + vR;
                    imaginaire[i + k] = uI + vI;
                    reel[i + k + len / 2] = uR - vR;
                    imaginaire[i + k + len / 2] = uI - vI;

                    double newCurR = curR * wR - curI * wI;
                    curI = curR * wI + curI * wR;
                    curR = newCurR;
                }
            }
        }
    }

    private static int prochainePuissanceDe2(int n) {
        int p = 1;
        while (p < n) p <<= 1;
        return p;
    }
}
