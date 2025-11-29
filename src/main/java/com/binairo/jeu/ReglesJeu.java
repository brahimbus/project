package com.binairo.jeu;

/**
 * Implémente les règles du jeu Binairo.
 */
public class ReglesJeu {

    // Règle 1: Maximum deux chiffres identiques côte à côte
    public static boolean verifierAdjacence(Grille grille, int ligne, int col, int valeur) {
        // Vérification horizontale
        if (col >= 2 && grille.getCellule(ligne, col - 1) == valeur && grille.getCellule(ligne, col - 2) == valeur) return false;
        if (col + 2 < grille.getTaille() && grille.getCellule(ligne, col + 1) == valeur && grille.getCellule(ligne, col + 2) == valeur) return false;
        if (col >= 1 && col + 1 < grille.getTaille() && grille.getCellule(ligne, col - 1) == valeur && grille.getCellule(ligne, col + 1) == valeur) return false;

        // Vérification verticale
        if (ligne >= 2 && grille.getCellule(ligne - 1, col) == valeur && grille.getCellule(ligne - 2, col) == valeur) return false;
        if (ligne + 2 < grille.getTaille() && grille.getCellule(ligne + 1, col) == valeur && grille.getCellule(ligne + 2, col) == valeur) return false;
        if (ligne >= 1 && ligne + 1 < grille.getTaille() && grille.getCellule(ligne - 1, col) == valeur && grille.getCellule(ligne + 1, col) == valeur) return false;

        return true;
    }

    // Règle 2: Même nombre de 0 et de 1 (ou équilibré pour les impairs)
    public static boolean verifierEquilibre(Grille grille, int ligne, int col, int valeur) {
        int taille = grille.getTaille();
        int maxCompte = (int) Math.ceil(taille / 2.0);

        // Vérification Ligne
        int compteLigne = 0;
        for (int c = 0; c < taille; c++) {
            if (c == col) {
                if (valeur == valeur) compteLigne++; // Compte la valeur proposée
            } else if (grille.getCellule(ligne, c) == valeur) {
                compteLigne++;
            }
        }
        if (compteLigne > maxCompte) return false;

        // Vérification Colonne
        int compteCol = 0;
        for (int l = 0; l < taille; l++) {
            if (l == ligne) {
                if (valeur == valeur) compteCol++;
            } else if (grille.getCellule(l, col) == valeur) {
                compteCol++;
            }
        }
        if (compteCol > maxCompte) return false;

        return true;
    }

    // Règle 3: Lignes et colonnes uniques
    public static boolean verifierUnicite(Grille grille, int ligne, int col, int valeur) {
        int taille = grille.getTaille();
        
        // Vérifier si la ligne devient identique à une autre ligne complète
        if (estLignePleine(grille, ligne, col)) {
             int[] ligneCourante = new int[taille];
             for(int c=0; c<taille; c++) {
                 ligneCourante[c] = (c == col) ? valeur : grille.getCellule(ligne, c);
             }
             
             for (int l = 0; l < taille; l++) {
                 if (l == ligne) continue;
                 if (estLignePleine(grille, l, -1)) { 
                     boolean identique = true;
                     for(int c=0; c<taille; c++) {
                         if (grille.getCellule(l, c) != ligneCourante[c]) {
                             identique = false;
                             break;
                         }
                     }
                     if (identique) return false;
                 }
             }
        }

        // Vérifier si la colonne devient identique à une autre colonne complète
        if (estColPleine(grille, col, ligne)) {
            int[] colCourante = new int[taille];
            for(int l=0; l<taille; l++) {
                colCourante[l] = (l == ligne) ? valeur : grille.getCellule(l, col);
            }

            for (int c = 0; c < taille; c++) {
                if (c == col) continue;
                if (estColPleine(grille, c, -1)) {
                    boolean identique = true;
                    for(int l=0; l<taille; l++) {
                        if (grille.getCellule(l, c) != colCourante[l]) {
                            identique = false;
                            break;
                        }
                    }
                    if (identique) return false;
                }
            }
        }

        return true;
    }

    private static boolean estLignePleine(Grille grille, int ligne, int skipCol) {
        for (int c = 0; c < grille.getTaille(); c++) {
            if (c == skipCol) continue;
            if (grille.estVide(ligne, c)) return false;
        }
        return true;
    }

    private static boolean estColPleine(Grille grille, int col, int skipLigne) {
        for (int l = 0; l < grille.getTaille(); l++) {
            if (l == skipLigne) continue;
            if (grille.estVide(l, col)) return false;
        }
        return true;
    }

    public static boolean coupValide(Grille grille, int ligne, int col, int valeur) {
        return verifierAdjacence(grille, ligne, col, valeur) &&
               verifierEquilibre(grille, ligne, col, valeur) &&
               verifierUnicite(grille, ligne, col, valeur);
    }
    
    // Vérifier si toute la grille est valide
    public static boolean estGrilleValide(Grille grille) {
        int taille = grille.getTaille();
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                int val = grille.getCellule(l, c);
                if (val != Grille.VIDE) {
                   // Adjacence Horizontale
                   if (c + 2 < taille && val == grille.getCellule(l, c+1) && val == grille.getCellule(l, c+2)) return false;
                   // Adjacence Verticale
                   if (l + 2 < taille && val == grille.getCellule(l+1, c) && val == grille.getCellule(l+2, c)) return false;
                }
            }
        }
        
        // Vérification Équilibre (Global)
        for (int l = 0; l < taille; l++) {
            int zeros = 0, uns = 0;
            for (int c = 0; c < taille; c++) {
                int val = grille.getCellule(l, c);
                if (val == Grille.ZERO) zeros++;
                if (val == Grille.UN) uns++;
            }
            if (zeros > Math.ceil(taille/2.0) || uns > Math.ceil(taille/2.0)) return false;
        }
        for (int c = 0; c < taille; c++) {
            int zeros = 0, uns = 0;
            for (int l = 0; l < taille; l++) {
                int val = grille.getCellule(l, c);
                if (val == Grille.ZERO) zeros++;
                if (val == Grille.UN) uns++;
            }
            if (zeros > Math.ceil(taille/2.0) || uns > Math.ceil(taille/2.0)) return false;
        }
        
        return true;
    }
}
