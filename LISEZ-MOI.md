# Generateur de series temporelles synthetiques

Projet realise dans le cadre du cours 8INF206 a l'UQAC.
Genere des series temporelles artificielles a partir de briques de base (pickers) issues de la librairie Synthia.

---

## Prerequis

- Java 21
- Maven 3.x
- Les fichiers `.jar` dans le dossier `libs/` doivent etre presents (Synthia et ses dependances)

---

## Compilation et lancement

```bash
# Compiler
mvn clean compile

# Lancer l'interface graphique
mvn javafx:run
```

---

## Ce que fait chaque track

**Track 1 (Nathan)** — signaux de base : tendance lineaire, sinusoide, bruit gaussien.
Ces trois types de signaux sont les briques fondamentales du generateur.

**Track 2 (Alexis)** — evenements et ruptures : saut de valeur, interruption (signal a 0),
changement de pente. Chaque evenement s'applique par-dessus un signal existant.

**Track 3 (Ewen)** — combinaison et scenarios : superposition (somme de plusieurs signaux),
enchainement temporel (segments les uns apres les autres), generation automatique
d'une description textuelle et JSON du signal construit.

---

## Fonctionnalites d'analyse

- **Statistiques** : moyenne, variance, ecart-type, min, max, mediane, autocorrelation lag 1
- **FFT** : spectre frequentiel par l'algorithme de Cooley-Tukey (visible sous le graphique)
- **Detection d'anomalies** : deux methodes par fenetre glissante (3-sigma et IQR),
  anomalies affichees en rouge sur le graphique

---

## Format des fichiers CSV generes

```
# Signal compose de : sinusoide (amplitude=2.00, frequence=0.05Hz, phase=0.00), saut de +5.00 a t=100.
# {
#   "type": "composition",
#   "composants": [...]
# }
temps,valeur
0,0.0000
1,0.3141
...
```

Les lignes commencant par `#` contiennent la description du signal (texte et JSON).

---

## Auteurs

Ewen Bourgeat, Nathan Poireault, Alexis Pailhe — UQAC, hiver 2026
