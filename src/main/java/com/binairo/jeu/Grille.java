package com.binairo.jeu;

import java.util.Arrays;

/**
 * Représente la grille du jeu Binairo.
 */
public class Grille {
    private int[][] cellules;
    private int taille;
    public static final int VIDE = -1;
    public static final int ZERO = 0;
    public static final int UN = 1;

    public Grille(int taille) {
        this.taille = taille;
        this.cellules = new int[taille][taille];
        for (int i = 0; i < taille; i++) {
            Arrays.fill(cellules[i], VIDE);
        }
    }

    public Grille(Grille autre) {
        this.taille = autre.taille;
        this.cellules = new int[taille][taille];
        for (int i = 0; i < taille; i++) {
            System.arraycopy(autre.cellules[i], 0, this.cellules[i], 0, taille);
        }
    }

    public int getTaille() {
        return taille;
    }

    public int getCellule(int ligne, int col) {
        if (coordonneeValide(ligne, col)) {
            return cellules[ligne][col];
        }
        throw new IndexOutOfBoundsException("Coordonnée invalide: " + ligne + "," + col);
    }

    public void setCellule(int ligne, int col, int valeur) {
        if (coordonneeValide(ligne, col) && (valeur == VIDE || valeur == ZERO || valeur == UN)) {
            cellules[ligne][col] = valeur;
        } else {
            throw new IllegalArgumentException("Valeur invalide pour setCellule");
        }
    }

    public boolean estVide(int ligne, int col) {
        return getCellule(ligne, col) == VIDE;
    }

    private boolean coordonneeValide(int ligne, int col) {
        return ligne >= 0 && ligne < taille && col >= 0 && col < taille;
    }

    public void afficherGrille() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                int val = cellules[i][j];
                System.out.print((val == VIDE ? "." : val) + " ");
            }
            System.out.println();
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                int val = cellules[i][j];
                sb.append(val == VIDE ? "." : val).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
