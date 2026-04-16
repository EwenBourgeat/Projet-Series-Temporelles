package fr.serietemporelles.interface_graphique;

import ca.uqac.lif.synthia.Picker;
import fr.serietemporelles.description.DescriptionScenario;
import fr.serietemporelles.description.GenerateurDescription;
import fr.serietemporelles.pickers.base.*;
import fr.serietemporelles.pickers.combinaison.*;
import fr.serietemporelles.pickers.evenements.*;

// Trois scenarios preconfigures pour la demonstration
public class ScenariosDemo {

    public static class Scenario {
        public final String nom;
        public final Picker<Double> picker;
        public final DescriptionScenario description;
        public final int nombrePoints;

        public Scenario(String nom, Picker<Double> picker, DescriptionScenario description, int nombrePoints) {
            this.nom = nom;
            this.picker = picker;
            this.description = description;
            this.nombrePoints = nombrePoints;
        }
    }

    public static Scenario signalIndustrielSimple() {
        GenerateurDescription gen = new GenerateurDescription();
        gen.ajouterLineaire(0.02, 1.0);
        gen.ajouterBruitGaussien(0.3);

        Picker<Double> picker = new PickerSuperposition(
            new PickerLineaire(0.02, 1.0),
            new PickerBruitGaussien(0.3)
        );

        return new Scenario("Signal industriel simple", picker, gen.generer(), 200);
    }

    public static Scenario signalAvecPanne() {
        GenerateurDescription gen = new GenerateurDescription();
        gen.ajouterSinusoide(2.0, 0.05, 0.0);
        gen.ajouterBruitGaussien(0.1);
        gen.ajouterSaut(100, 5.0);

        Picker<Double> base = new PickerSuperposition(
            new PickerSinusoidal(2.0, 0.05, 0.0),
            new PickerBruitGaussien(0.1)
        );
        Picker<Double> picker = new PickerSaut(base, 100, 5.0);

        return new Scenario("Signal avec panne", picker, gen.generer(), 200);
    }

    public static Scenario signalComplexe() {
        GenerateurDescription gen = new GenerateurDescription();
        gen.ajouterSinusoide(1.5, 0.1, 0.0);
        gen.ajouterLineaire(0.05, 0.0);
        gen.ajouterSinusoide(2.0, 0.08, 0.0);
        gen.ajouterSaut(50, 3.0);

        PickerEnchainement enchainement = new PickerEnchainement();
        enchainement.ajouterSegment(new PickerSinusoidal(1.5, 0.1, 0.0), 100);
        enchainement.ajouterSegment(new PickerLineaire(0.05, 0.0), 100);
        enchainement.ajouterSegment(
            new PickerSaut(new PickerSinusoidal(2.0, 0.08, 0.0), 50, 3.0), 100);

        return new Scenario("Signal complexe", enchainement, gen.generer(), 300);
    }
}
