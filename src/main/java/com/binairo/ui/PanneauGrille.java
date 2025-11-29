package com.binairo.ui;

import com.binairo.jeu.Grille;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

/**
 * Panneau d'affichage de la grille de jeu.
 */
public class PanneauGrille extends JPanel {
    private Grille grille;
    private int tailleCellule = 50;
    private boolean editable = true;

    public PanneauGrille(Grille grille) {
        this.grille = grille;
        setPreferredSize(new Dimension(grille.getTaille() * tailleCellule, grille.getTaille() * tailleCellule));
        setBackground(Color.WHITE);
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!editable) return;
                
                int col = e.getX() / tailleCellule;
                int ligne = e.getY() / tailleCellule;
                
                if (ligne >= 0 && ligne < PanneauGrille.this.grille.getTaille() && col >= 0 && col < PanneauGrille.this.grille.getTaille()) {
                    int courant = PanneauGrille.this.grille.getCellule(ligne, col);
                    int suivant = Grille.VIDE;
                    if (courant == Grille.VIDE) suivant = Grille.ZERO;
                    else if (courant == Grille.ZERO) suivant = Grille.UN;
                    else if (courant == Grille.UN) suivant = Grille.VIDE;
                    
                    PanneauGrille.this.grille.setCellule(ligne, col, suivant);
                    repaint();
                }
            }
        });
    }

    public void setGrille(Grille grille) {
        this.grille = grille;
        setPreferredSize(new Dimension(grille.getTaille() * tailleCellule, grille.getTaille() * tailleCellule));
        revalidate();
        repaint();
    }
    
    public Grille getGrille() {
        return grille;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (grille == null) return;
        
        int taille = grille.getTaille();
        g.setColor(Color.BLACK);
        
        // Dessiner les lignes de la grille
        for (int i = 0; i <= taille; i++) {
            g.drawLine(i * tailleCellule, 0, i * tailleCellule, taille * tailleCellule);
            g.drawLine(0, i * tailleCellule, taille * tailleCellule, i * tailleCellule);
        }
        
        // Dessiner les valeurs
        g.setFont(new Font("Arial", Font.BOLD, 24));
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                int val = grille.getCellule(l, c);
                if (val != Grille.VIDE) {
                    String texte = String.valueOf(val);
                    if (val == 0) g.setColor(Color.RED);
                    else g.setColor(Color.BLUE);
                    
                    int largeurTexte = g.getFontMetrics().stringWidth(texte);
                    int hauteurTexte = g.getFontMetrics().getAscent();
                    
                    g.drawString(texte, c * tailleCellule + (tailleCellule - largeurTexte) / 2, l * tailleCellule + (tailleCellule + hauteurTexte) / 2 - 5);
                }
            }
        }
    }
}
