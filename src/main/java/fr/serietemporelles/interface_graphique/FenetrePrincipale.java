package fr.serietemporelles.interface_graphique;

import ca.uqac.lif.synthia.Picker;
import fr.serietemporelles.analyse.AnalyseurFFT;
import fr.serietemporelles.analyse.DetecteurAnomalies;
import fr.serietemporelles.analyse.StatistiquesDescriptives;
import fr.serietemporelles.description.DescriptionScenario;
import fr.serietemporelles.description.GenerateurDescription;
import fr.serietemporelles.export.ExportateurCSV;
import fr.serietemporelles.pickers.base.*;
import fr.serietemporelles.pickers.combinaison.*;
import fr.serietemporelles.pickers.evenements.*;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

// Interface graphique principale : configuration, graphique, FFT, stats, export
public class FenetrePrincipale {

    private Stage stage;

    // Composants de configuration
    private ComboBox<String> typeSignal;
    private TextField champPente, champValeurInitiale;
    private TextField champAmplitude, champFrequence, champPhase;
    private CheckBox checkBruit;
    private TextField champEcartType;
    private CheckBox checkSaut, checkInterruption, checkChangementRegime;
    private TextField champInstantSaut, champAmplitudeSaut;
    private TextField champDebutInterruption, champFinInterruption;
    private TextField champInstantChangement, champNouvellePente;
    private TextField champNombrePoints;

    // Composants de visualisation
    private LineChart<Number, Number> graphique;
    private LineChart<Number, Number> graphiqueFFT;
    private TextArea zoneTexte, zoneJson;

    // Composants d'analyse
    private ComboBox<String> methodeAnomalies;
    private Label lblNombreAnomalies;
    private Label[] valeursStats;

    // Donnees courantes
    private Picker<Double> pickerCourant;
    private DescriptionScenario descriptionCourante;
    private double[] donneesCourantes;
    private XYChart.Series<Number, Number> serieAnomaliesCourante;

    public FenetrePrincipale(Stage stage) {
        this.stage = stage;
    }

    public void afficher() {
        stage.setTitle("Generateur de Series Temporelles");

        BorderPane racine = new BorderPane();

        ScrollPane scrollConfig = new ScrollPane(creerPanneauConfig());
        scrollConfig.setFitToWidth(true);
        scrollConfig.setPrefWidth(330);
        racine.setLeft(scrollConfig);

        racine.setCenter(creerPanneauGraphiques());
        racine.setBottom(creerPanneauBas());

        Scene scene = new Scene(racine, 1200, 900);
        stage.setScene(scene);
        stage.show();
    }

    private VBox creerPanneauConfig() {
        VBox panneau = new VBox(8);
        panneau.setPadding(new Insets(10));

        Label lblType = new Label("Type de signal :");
        typeSignal = new ComboBox<>();
        typeSignal.getItems().addAll("Lineaire", "Sinusoidal", "Combine");
        typeSignal.setValue("Sinusoidal");
        typeSignal.setMaxWidth(Double.MAX_VALUE);

        Label lblLineaire = new Label("-- Lineaire --");
        champPente = creerChampTexte("0.05");
        champValeurInitiale = creerChampTexte("0.0");

        Label lblSinusoidal = new Label("-- Sinusoidal --");
        champAmplitude = creerChampTexte("2.0");
        champFrequence = creerChampTexte("0.05");
        champPhase = creerChampTexte("0.0");

        Label lblBruit = new Label("-- Bruit --");
        checkBruit = new CheckBox("Ajouter du bruit gaussien");
        champEcartType = creerChampTexte("0.3");

        Label lblEvenements = new Label("-- Evenements --");

        checkSaut = new CheckBox("Saut");
        champInstantSaut = creerChampTexte("100");
        champAmplitudeSaut = creerChampTexte("5.0");

        checkInterruption = new CheckBox("Interruption");
        champDebutInterruption = creerChampTexte("80");
        champFinInterruption = creerChampTexte("120");

        checkChangementRegime = new CheckBox("Changement de regime");
        champInstantChangement = creerChampTexte("100");
        champNouvellePente = creerChampTexte("0.1");

        Label lblPoints = new Label("Nombre de points :");
        champNombrePoints = creerChampTexte("200");

        Button btnGenerer = new Button("Generer");
        btnGenerer.setMaxWidth(Double.MAX_VALUE);
        btnGenerer.setStyle("-fx-font-weight: bold;");
        btnGenerer.setOnAction(e -> generer());

        Button btnExporter = new Button("Exporter CSV");
        btnExporter.setMaxWidth(Double.MAX_VALUE);
        btnExporter.setOnAction(e -> exporterCSV());

        Label lblScenarios = new Label("-- Scenarios demo --");
        Button btnScenario1 = new Button("Signal industriel simple");
        btnScenario1.setMaxWidth(Double.MAX_VALUE);
        btnScenario1.setOnAction(e -> chargerScenario(ScenariosDemo.signalIndustrielSimple()));

        Button btnScenario2 = new Button("Signal avec panne");
        btnScenario2.setMaxWidth(Double.MAX_VALUE);
        btnScenario2.setOnAction(e -> chargerScenario(ScenariosDemo.signalAvecPanne()));

        Button btnScenario3 = new Button("Signal complexe");
        btnScenario3.setMaxWidth(Double.MAX_VALUE);
        btnScenario3.setOnAction(e -> chargerScenario(ScenariosDemo.signalComplexe()));

        Label lblAnomalies = new Label("-- Detection d'anomalies --");
        methodeAnomalies = new ComboBox<>();
        methodeAnomalies.getItems().addAll("Fenetre glissante", "IQR");
        methodeAnomalies.setValue("Fenetre glissante");
        methodeAnomalies.setMaxWidth(Double.MAX_VALUE);
        methodeAnomalies.setOnAction(e -> {
            if (donneesCourantes != null) mettreAJourAnomalies(donneesCourantes);
        });

        lblNombreAnomalies = new Label("Anomalies detectees : -");
        lblNombreAnomalies.setStyle("-fx-font-style: italic; -fx-text-fill: #cc0000;");

        panneau.getChildren().addAll(
            lblType, typeSignal,
            new Separator(),
            lblLineaire,
            new Label("Pente :"), champPente,
            new Label("Valeur initiale :"), champValeurInitiale,
            new Separator(),
            lblSinusoidal,
            new Label("Amplitude :"), champAmplitude,
            new Label("Frequence :"), champFrequence,
            new Label("Phase :"), champPhase,
            new Separator(),
            lblBruit, checkBruit,
            new Label("Ecart-type :"), champEcartType,
            new Separator(),
            lblEvenements,
            checkSaut,
            new Label("  Instant :"), champInstantSaut,
            new Label("  Amplitude :"), champAmplitudeSaut,
            checkInterruption,
            new Label("  Debut :"), champDebutInterruption,
            new Label("  Fin :"), champFinInterruption,
            checkChangementRegime,
            new Label("  Instant :"), champInstantChangement,
            new Label("  Nouvelle pente :"), champNouvellePente,
            new Separator(),
            lblPoints, champNombrePoints,
            btnGenerer, btnExporter,
            new Separator(),
            lblScenarios, btnScenario1, btnScenario2, btnScenario3,
            new Separator(),
            lblAnomalies,
            new Label("Methode :"), methodeAnomalies,
            lblNombreAnomalies
        );

        return panneau;
    }

    private VBox creerPanneauGraphiques() {
        NumberAxis axeX = new NumberAxis();
        axeX.setLabel("Temps");
        NumberAxis axeY = new NumberAxis();
        axeY.setLabel("Valeur");

        graphique = new LineChart<>(axeX, axeY);
        graphique.setTitle("Serie temporelle");
        graphique.setCreateSymbols(true);
        graphique.setAnimated(false);
        VBox.setVgrow(graphique, Priority.ALWAYS);

        NumberAxis axeXFFT = new NumberAxis();
        axeXFFT.setLabel("Frequence normalisee");
        NumberAxis axeYFFT = new NumberAxis();
        axeYFFT.setLabel("Amplitude");

        graphiqueFFT = new LineChart<>(axeXFFT, axeYFFT);
        graphiqueFFT.setTitle("Spectre frequentiel (FFT)");
        graphiqueFFT.setCreateSymbols(false);
        graphiqueFFT.setAnimated(false);
        graphiqueFFT.setPrefHeight(220);
        graphiqueFFT.setMaxHeight(220);

        VBox panneau = new VBox(5, graphique, graphiqueFFT);
        return panneau;
    }

    private TabPane creerPanneauBas() {
        TabPane tabPane = new TabPane();
        tabPane.setPrefHeight(220);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabDesc = new Tab("Description");
        tabDesc.setContent(creerContenuDescription());

        Tab tabStats = new Tab("Statistiques");
        tabStats.setContent(creerContenuStats());

        tabPane.getTabs().addAll(tabDesc, tabStats);
        return tabPane;
    }

    private HBox creerContenuDescription() {
        HBox ligneDesc = new HBox(10);
        ligneDesc.setPadding(new Insets(8));

        VBox colonneTexte = new VBox(3);
        colonneTexte.getChildren().add(new Label("Description :"));
        zoneTexte = new TextArea();
        zoneTexte.setPrefHeight(150);
        zoneTexte.setEditable(false);
        zoneTexte.setWrapText(true);
        colonneTexte.getChildren().add(zoneTexte);
        HBox.setHgrow(colonneTexte, Priority.ALWAYS);

        VBox colonneJson = new VBox(3);
        HBox enteteJson = new HBox(5);
        enteteJson.setAlignment(Pos.CENTER_LEFT);
        enteteJson.getChildren().add(new Label("JSON :"));
        Button btnCopier = new Button("Copier JSON");
        btnCopier.setOnAction(e -> copierJson());
        enteteJson.getChildren().add(btnCopier);
        colonneJson.getChildren().add(enteteJson);
        zoneJson = new TextArea();
        zoneJson.setPrefHeight(150);
        zoneJson.setEditable(false);
        colonneJson.getChildren().add(zoneJson);
        HBox.setHgrow(colonneJson, Priority.ALWAYS);

        ligneDesc.getChildren().addAll(colonneTexte, colonneJson);
        return ligneDesc;
    }

    private ScrollPane creerContenuStats() {
        GridPane grille = new GridPane();
        grille.setHgap(20);
        grille.setVgap(6);
        grille.setPadding(new Insets(10));

        String[] noms = {"Moyenne", "Variance", "Ecart-type", "Minimum", "Maximum", "Mediane", "Autocorr. lag 1"};
        valeursStats = new Label[noms.length];

        for (int i = 0; i < noms.length; i++) {
            Label lblNom = new Label(noms[i] + " :");
            lblNom.setStyle("-fx-font-weight: bold;");
            valeursStats[i] = new Label("-");
            grille.add(lblNom, 0, i);
            grille.add(valeursStats[i], 1, i);
        }

        ScrollPane scroll = new ScrollPane(grille);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        return scroll;
    }

    private TextField creerChampTexte(String valeurDefaut) {
        TextField champ = new TextField(valeurDefaut);
        champ.setPrefWidth(120);
        return champ;
    }

    private void generer() {
        try {
            int nombrePoints = Integer.parseInt(champNombrePoints.getText().trim());
            GenerateurDescription genDesc = new GenerateurDescription();

            String type = typeSignal.getValue();
            Picker<Double> picker;

            if ("Lineaire".equals(type)) {
                double pente = Double.parseDouble(champPente.getText().trim());
                double valInit = Double.parseDouble(champValeurInitiale.getText().trim());
                picker = new PickerLineaire(pente, valInit);
                genDesc.ajouterLineaire(pente, valInit);

            } else if ("Sinusoidal".equals(type)) {
                double amp = Double.parseDouble(champAmplitude.getText().trim());
                double freq = Double.parseDouble(champFrequence.getText().trim());
                double ph = Double.parseDouble(champPhase.getText().trim());
                picker = new PickerSinusoidal(amp, freq, ph);
                genDesc.ajouterSinusoide(amp, freq, ph);

            } else {
                double amp = Double.parseDouble(champAmplitude.getText().trim());
                double freq = Double.parseDouble(champFrequence.getText().trim());
                double ph = Double.parseDouble(champPhase.getText().trim());
                double pente = Double.parseDouble(champPente.getText().trim());
                double valInit = Double.parseDouble(champValeurInitiale.getText().trim());

                picker = new PickerSuperposition(
                    new PickerSinusoidal(amp, freq, ph),
                    new PickerLineaire(pente, valInit)
                );
                genDesc.ajouterSinusoide(amp, freq, ph);
                genDesc.ajouterLineaire(pente, valInit);
            }

            if (checkBruit.isSelected()) {
                double ecart = Double.parseDouble(champEcartType.getText().trim());
                picker = new PickerSuperposition(picker, new PickerBruitGaussien(ecart));
                genDesc.ajouterBruitGaussien(ecart);
            }

            if (checkSaut.isSelected()) {
                int instant = Integer.parseInt(champInstantSaut.getText().trim());
                double ampSaut = Double.parseDouble(champAmplitudeSaut.getText().trim());
                picker = new PickerSaut(picker, instant, ampSaut);
                genDesc.ajouterSaut(instant, ampSaut);
            }

            if (checkInterruption.isSelected()) {
                int debut = Integer.parseInt(champDebutInterruption.getText().trim());
                int fin = Integer.parseInt(champFinInterruption.getText().trim());
                picker = new PickerInterruption(picker, debut, fin);
                genDesc.ajouterInterruption(debut, fin);
            }

            if (checkChangementRegime.isSelected()) {
                int instant = Integer.parseInt(champInstantChangement.getText().trim());
                double nvPente = Double.parseDouble(champNouvellePente.getText().trim());
                picker = new PickerChangementRegime(picker, instant, nvPente);
                genDesc.ajouterChangementRegime(instant, nvPente);
            }

            pickerCourant = picker;
            descriptionCourante = genDesc.generer();

            double[] donnees = ExportateurCSV.genererDonnees(picker, nombrePoints);
            donneesCourantes = donnees;

            mettreAJourGraphique(donnees);
            mettreAJourAnomalies(donnees);
            mettreAJourFFT(donnees);
            mettreAJourStats(donnees);

            zoneTexte.setText(descriptionCourante.getDescriptionTexte());
            zoneJson.setText(descriptionCourante.getDescriptionJson());

        } catch (NumberFormatException ex) {
            afficherErreur("Erreur de saisie", "Verifiez que tous les champs numeriques sont valides.");
        }
    }

    private void chargerScenario(ScenariosDemo.Scenario scenario) {
        pickerCourant = scenario.picker;
        descriptionCourante = scenario.description;
        champNombrePoints.setText(String.valueOf(scenario.nombrePoints));

        double[] donnees = ExportateurCSV.genererDonnees(scenario.picker, scenario.nombrePoints);
        donneesCourantes = donnees;

        mettreAJourGraphique(donnees);
        mettreAJourAnomalies(donnees);
        mettreAJourFFT(donnees);
        mettreAJourStats(donnees);

        zoneTexte.setText(descriptionCourante.getDescriptionTexte());
        zoneJson.setText(descriptionCourante.getDescriptionJson());
    }

    private void mettreAJourGraphique(double[] donnees) {
        graphique.getData().clear();
        serieAnomaliesCourante = null;

        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        serie.setName("Signal");
        for (int i = 0; i < donnees.length; i++) {
            serie.getData().add(new XYChart.Data<>(i, donnees[i]));
        }
        graphique.getData().add(serie);

        Platform.runLater(() -> {
            for (XYChart.Data<Number, Number> d : serie.getData()) {
                if (d.getNode() != null) d.getNode().setVisible(false);
            }
        });
    }

    private void mettreAJourAnomalies(double[] donnees) {
        if (serieAnomaliesCourante != null) {
            graphique.getData().remove(serieAnomaliesCourante);
            serieAnomaliesCourante = null;
        }

        List<Double> liste = new ArrayList<>();
        for (double d : donnees) liste.add(d);

        String methode = methodeAnomalies.getValue();
        List<Integer> indices;
        if ("Fenetre glissante".equals(methode)) {
            indices = DetecteurAnomalies.detecterParFenetreGlissante(liste);
        } else {
            indices = DetecteurAnomalies.detecterParIQR(liste);
        }

        lblNombreAnomalies.setText("Anomalies : " + indices.size() + " (" + methode + ")");

        if (indices.isEmpty()) return;

        serieAnomaliesCourante = new XYChart.Series<>();
        serieAnomaliesCourante.setName("Anomalies");
        for (int idx : indices) {
            serieAnomaliesCourante.getData().add(new XYChart.Data<>(idx, donnees[idx]));
        }
        graphique.getData().add(serieAnomaliesCourante);

        // Points rouges apres rendu JavaFX
        XYChart.Series<Number, Number> refSerie = serieAnomaliesCourante;
        Platform.runLater(() -> {
            if (refSerie.getNode() != null) {
                refSerie.getNode().setStyle("-fx-stroke: transparent;");
            }
            for (XYChart.Data<Number, Number> d : refSerie.getData()) {
                if (d.getNode() != null) {
                    d.getNode().setStyle(
                        "-fx-background-color: red, red;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-padding: 5px;"
                    );
                }
            }
        });
    }

    private void mettreAJourFFT(double[] donnees) {
        graphiqueFFT.getData().clear();

        List<Double> liste = new ArrayList<>();
        for (double d : donnees) liste.add(d);

        double[] spectre = AnalyseurFFT.calculerSpectreAmplitude(liste);
        double[] frequences = AnalyseurFFT.calculerFrequences(donnees.length);

        XYChart.Series<Number, Number> serieFFT = new XYChart.Series<>();
        serieFFT.setName("Spectre");
        for (int i = 0; i < spectre.length; i++) {
            serieFFT.getData().add(new XYChart.Data<>(frequences[i], spectre[i]));
        }
        graphiqueFFT.getData().add(serieFFT);
    }

    private void mettreAJourStats(double[] donnees) {
        if (valeursStats == null) return;

        List<Double> liste = new ArrayList<>();
        for (double d : donnees) liste.add(d);

        StatistiquesDescriptives.ResultatStatistiques res = StatistiquesDescriptives.calculer(liste);

        valeursStats[0].setText(String.format("%.4f", res.moyenne));
        valeursStats[1].setText(String.format("%.4f", res.variance));
        valeursStats[2].setText(String.format("%.4f", res.ecartType));
        valeursStats[3].setText(String.format("%.4f", res.minimum));
        valeursStats[4].setText(String.format("%.4f", res.maximum));
        valeursStats[5].setText(String.format("%.4f", res.mediane));
        valeursStats[6].setText(String.format("%.4f", res.autocorrelationLag1));
    }

    private void exporterCSV() {
        if (pickerCourant == null) {
            afficherErreur("Rien a exporter", "Generez d'abord un signal.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en CSV");
        fileChooser.setInitialFileName("serie_temporelle.csv");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV", "*.csv"));

        File fichier = fileChooser.showSaveDialog(stage);
        if (fichier != null) {
            try {
                int nombrePoints = Integer.parseInt(champNombrePoints.getText().trim());
                ExportateurCSV.exporter(pickerCourant, nombrePoints, fichier.getAbsolutePath(), descriptionCourante);
                afficherInfo("Export reussi", "Fichier enregistre : " + fichier.getName());
            } catch (Exception ex) {
                afficherErreur("Erreur d'export", ex.getMessage());
            }
        }
    }

    private void copierJson() {
        if (zoneJson.getText() != null && !zoneJson.getText().isEmpty()) {
            ClipboardContent contenu = new ClipboardContent();
            contenu.putString(zoneJson.getText());
            Clipboard.getSystemClipboard().setContent(contenu);
        }
    }

    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
