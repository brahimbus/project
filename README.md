# Binairo (Takuzu) - Application Java

Ce projet est une implémentation du jeu de logique Binairo (aussi connu sous le nom de Takuzu ou Binero) en Java. Il intègre un solveur basé sur la Satisfaction de Contraintes (CSP) avec plusieurs algorithmes et heuristiques.

## Fonctionnalités

*   **Jeu Manuel** : Interface graphique pour jouer (clic gauche pour 0, clic droit pour 1).
*   **Génération Aléatoire** : Création de grilles de tailles 6x6, 8x8, 10x10.
*   **Vérification** : Détection des erreurs selon les règles du jeu.
*   **Résolution Automatique** : Utilisation d'algorithmes IA pour résoudre la grille.
*   **Aide / Indice** : Suggestion d'un coup valide si le joueur est bloqué.
*   **Sauvegarde / Chargement** : Possibilité de sauvegarder la partie et de la reprendre.

## Hiérarchie des Classes

Le projet est structuré selon le modèle MVC et sépare clairement la logique du jeu, le framework CSP et l'interface utilisateur.

### 1. Package `com.binairo.jeu` (Logique Métier)
*   **`Grille`** : Représente la matrice du jeu. Gère les cellules (0, 1, Vide).
*   **`ReglesJeu`** : Contient les méthodes statiques pour valider les 3 règles du Binairo :
    1.  Pas plus de deux chiffres identiques adjacents.
    2.  Autant de 0 que de 1 sur chaque ligne/colonne.
    3.  Lignes et colonnes uniques.
*   **`GenerateurGrille`** : Crée des grilles aléatoires ou charge des exemples.

### 2. Package `com.binairo.csp` (Framework CSP)
*   **`Variable`** : Représente une case de la grille avec son domaine.
*   **`Domaine`** : Ensemble des valeurs possibles pour une variable ({0, 1}).
*   **`Contrainte`** : Interface pour les règles.
*   **`CSP`** : Classe générique gérant l'ensemble des variables et contraintes.
*   **`BinairoCSP`** : Spécialisation de CSP pour le Binairo. Transforme la grille en variables et applique les contraintes (Adjacence, Équilibre, Unicité).

### 3. Package `com.binairo.resolution` (Algorithmes)
*   **`SolveurCSP`** : Moteur de résolution. Implémente :
    *   **Backtracking** : Recherche en profondeur.
    *   **Heuristiques** :
        *   *MRV (Minimum Remaining Values)* : Choisir la variable la plus contrainte.
        *   *Degré* : Choisir la variable impliquée dans le plus de contraintes.
        *   *LCV (Least Constraining Value)* : Choisir la valeur qui contraint le moins les voisins.
    *   **Inférence** :
        *   *Forward Checking (FC)* : Anticipation des échecs.
*   **`AC3`** : Algorithme de consistance d'arc pour réduire les domaines avant/pendant la recherche.
*   **`AC4`** : Implémentation (simplifiée/wrapper) pour la consistance d'arc.

### 4. Package `com.binairo.ui` (Interface Graphique)
*   **`FenetrePrincipale`** : Fenêtre principale Swing. Gère les événements (boutons, menus).
*   **`PanneauGrille`** : Composant personnalisé pour dessiner la grille et gérer les clics souris.

### 5. Package `com.binairo`
*   **`Main`** : Point d'entrée de l'application.

## Compilation et Exécution

Le projet utilise Maven.

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.binairo.Main"
```

## Auteurs
Groupe de travail sur les systèmes IA.
