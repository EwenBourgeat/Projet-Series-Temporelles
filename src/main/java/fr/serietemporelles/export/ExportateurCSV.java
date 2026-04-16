package fr.serietemporelles.export;

import ca.uqac.lif.synthia.Picker;
import fr.serietemporelles.description.DescriptionScenario;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

// Exporte une serie temporelle dans un fichier CSV
public class ExportateurCSV {

    public static void exporter(Picker<Double> picker, int nombrePoints, String cheminFichier,
                                DescriptionScenario description) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(cheminFichier))) {
            if (description != null) {
                writer.println("# " + description.getDescriptionTexte());
                for (String ligne : description.getDescriptionJson().split("\n")) {
                    writer.println("# " + ligne);
                }
            }
            writer.println("temps,valeur");
            picker.reset();
            for (int t = 0; t < nombrePoints; t++) {
                double valeur = picker.pick();
                writer.println(t + "," + String.format(Locale.US, "%.4f", valeur));
            }
        }
    }

    public static void exporter(Picker<Double> picker, int nombrePoints, String cheminFichier) throws IOException {
        exporter(picker, nombrePoints, cheminFichier, null);
    }

    // Genere les donnees en memoire sans ecrire de fichier (utilise par le graphique)
    public static double[] genererDonnees(Picker<Double> picker, int nombrePoints) {
        double[] donnees = new double[nombrePoints];
        picker.reset();
        for (int t = 0; t < nombrePoints; t++) {
            donnees[t] = picker.pick();
        }
        return donnees;
    }
}
