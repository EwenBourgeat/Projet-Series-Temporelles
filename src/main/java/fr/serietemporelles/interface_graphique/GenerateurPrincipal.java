package fr.serietemporelles.interface_graphique;

import fr.serietemporelles.export.ExportateurCSV;

// Genere les 3 scenarios de demo en CSV depuis la ligne de commande
public class GenerateurPrincipal {

    public static void main(String[] args) {
        System.out.println("=== Generateur de series temporelles ===");
        System.out.println();

        ScenariosDemo.Scenario[] scenarios = {
            ScenariosDemo.signalIndustrielSimple(),
            ScenariosDemo.signalAvecPanne(),
            ScenariosDemo.signalComplexe()
        };

        for (ScenariosDemo.Scenario scenario : scenarios) {
            String fichier = scenario.nom.replace(" ", "_").toLowerCase() + ".csv";
            try {
                ExportateurCSV.exporter(scenario.picker, scenario.nombrePoints, fichier, scenario.description);
                System.out.println("Genere : " + fichier + " (" + scenario.nombrePoints + " points)");
                System.out.println("  " + scenario.description.getDescriptionTexte());
            } catch (Exception e) {
                System.err.println("Erreur pour " + scenario.nom + " : " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("Termine.");
    }
}
