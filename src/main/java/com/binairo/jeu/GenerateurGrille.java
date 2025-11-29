package com.binairo.jeu;

import java.util.Random;

/**
 * Générateur de grilles pour le jeu Binairo.
 */
public class GenerateurGrille {
    private static final Random random = new Random();

    public static Grille genererAleatoire(int taille, int pourcentageRemplissage) {
        Grille grille = new Grille(taille);
        int cellulesARemplir = (int) (taille * taille * (pourcentageRemplissage / 100.0));
        
        for (int i = 0; i < cellulesARemplir; i++) {
            int l = random.nextInt(taille);
            int c = random.nextInt(taille);
            int val = random.nextInt(2); // 0 ou 1
            
            if (grille.estVide(l, c) && ReglesJeu.coupValide(grille, l, c, val)) {
                grille.setCellule(l, c, val);
            }
        }
        return grille;
    }
    
    public static Grille getExempleDebutant() {
        Grille g = new Grille(6);
        // Ligne 0: 1 . . 0 . .
        g.setCellule(0, 0, 1); g.setCellule(0, 3, 0);
        // Ligne 1: . 0 . . . 1
        g.setCellule(1, 1, 0); g.setCellule(1, 5, 1);
        // Ligne 2: . . . . 0 1
        g.setCellule(2, 4, 0); g.setCellule(2, 5, 1);
        // Ligne 3: 0 . 1 . . .
        g.setCellule(3, 0, 0); g.setCellule(3, 2, 1);
        // Ligne 4: . . . 0 . 0
        g.setCellule(4, 3, 0); g.setCellule(4, 5, 0);
        // Ligne 5: . 1 . . . 0
        g.setCellule(5, 1, 1); g.setCellule(5, 5, 0);
        return g;
    }
}
