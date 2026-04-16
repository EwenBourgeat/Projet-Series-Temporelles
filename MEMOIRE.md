# Notes techniques — Generateur de series temporelles

Projet 8INF206, UQAC, hiver 2026.
Equipe : Ewen Bourgeat, Nathan Poireault, Alexis Pailhe.

---

## Stack

- Java 21, Maven 3.x, JavaFX 21
- Librairie Synthia 0.3.3 (libs/synthia-core-0.3.3.jar)
- Dependances Synthia : petitpoucet-core-2.3.2.jar, petitpoucet-functions-2.3.2.jar
- JSON : org.json 20231013
- Modules Java (module-info.java), package racine : fr.serietemporelles

---

## Classes

### pickers/base
- **PickerLineaire** : f(t) = pente * t + valeurInitiale
- **PickerSinusoidal** : f(t) = amplitude * sin(2*pi*frequence*t + phase)
- **PickerBruitGaussien** : bruit aleatoire gaussien via GaussianFloat de Synthia

### pickers/evenements
- **PickerSaut** : ajoute une valeur constante au signal a partir d'un instant
- **PickerInterruption** : force le signal a 0 entre deux instants
- **PickerChangementRegime** : remplace la pente du signal a partir d'un instant

### pickers/combinaison
- **PickerSuperposition** : somme plusieurs pickers a chaque pas de temps
- **PickerEnchainement** : fait tourner les pickers en sequence (N points chacun)

### description
- **DescriptionScenario** : stocke description texte + JSON d'un signal
- **GenerateurDescription** : construit la description a partir des composants ajoutes

### export
- **ExportateurCSV** : ecrit temps,valeur dans un CSV, avec description en commentaire

### analyse
- **StatistiquesDescriptives** : moyenne, variance, ecart-type, min, max, mediane, autocorr. lag 1
- **AnalyseurFFT** : FFT de Cooley-Tukey, zero-padding automatique a la puissance de 2 superieure
- **DetecteurAnomalies** : detection par fenetre glissante de 20 points (3-sigma ou IQR)

### interface_graphique
- **ApplicationPrincipale** : main JavaFX
- **FenetrePrincipale** : interface (config, graphique, FFT, stats, export)
- **GenerateurPrincipal** : main CLI, genere 3 CSV de demo
- **ScenariosDemo** : 3 scenarios preconfigures

---

## Commandes

```bash
mvn clean compile       # compiler
mvn javafx:run          # interface graphique
mvn clean package       # fat JAR
```

---

## GitHub

https://github.com/EwenBourgeat/SeriesTemporelles
