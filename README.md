# Generateur de series temporelles synthetiques

Projet realise dans le cadre du cours **8INF206** a l'UQAC (hiver 2026).  
Equipe : **Ewen Bourgeat, Nathan Poireault, Alexis Pailhe**

---

## Prerequis

| Outil | Version minimale | Verification |
|-------|-----------------|--------------|
| Java (JDK) | 21 | `java -version` |
| Maven | 3.6+ | `mvn -version` |

> Les fichiers `.jar` de Synthia sont inclus dans le dossier `libs/` — aucun telechargement supplementaire n'est necessaire.

---

## Installation et lancement

```bash
# 1. Cloner le depot
git clone https://github.com/EwenBourgeat/Projet-Series-Temporelles.git
cd Projet-Series-Temporelles

# 2. Compiler
mvn clean compile

# 3. Lancer l'interface graphique
mvn javafx:run
```

---

## Utilisation

Au lancement, une interface graphique s'ouvre.

1. **Choisir un type de signal** dans le menu deroulant (lineaire, sinusoidal, bruit gaussien)
2. **Regler les parametres** (amplitude, frequence, pente, etc.)
3. **Ajouter des evenements** : saut de valeur, interruption, changement de regime
4. **Generer** : le signal s'affiche avec son spectre FFT et ses statistiques
5. **Exporter** en CSV via le bouton dedié

Des **scenarios preconfigures** sont disponibles directement depuis l'interface pour une demonstration rapide.

---

## Structure du projet

```
src/main/java/fr/serietemporelles/
├── pickers/
│   ├── base/          # Signaux fondamentaux (lineaire, sinusoide, bruit)
│   ├── evenements/    # Saut, interruption, changement de regime
│   └── combinaison/   # Superposition et enchainement de signaux
├── analyse/           # Statistiques, FFT, detection d'anomalies
├── description/       # Generation de description textuelle et JSON
├── export/            # Export CSV
└── interface_graphique/  # Interface JavaFX
```

---

## Repartition des tracks

| Track | Membre | Contenu |
|-------|--------|---------|
| Track 1 | Nathan Poireault | Signaux de base : tendance lineaire, sinusoide, bruit gaussien |
| Track 2 | Alexis Pailhe | Evenements : saut de valeur, interruption, changement de pente |
| Track 3 | Ewen Bourgeat | Combinaison de signaux, description automatique, scenarios |

---

## Format du CSV exporte

```
# Signal compose de : sinusoide (amplitude=2.00, frequence=0.05Hz), saut de +5.00 a t=100.
# {"type": "composition", "composants": [...]}
temps,valeur
0,0.0000
1,0.3141
...
```

Les lignes `#` contiennent la description du signal en texte et en JSON.
