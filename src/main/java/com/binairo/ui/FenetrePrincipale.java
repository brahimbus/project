package com.binairo.ui;

import com.binairo.csp.BinairoCSP;
import com.binairo.csp.Variable;
import com.binairo.jeu.ReglesJeu;
import com.binairo.jeu.Grille;
import com.binairo.jeu.GenerateurGrille;
import com.binairo.resolution.SolveurCSP;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Fenêtre principale de l'application.
 */
public class FenetrePrincipale extends JFrame {
    private PanneauGrille panneauGrille;
    private JComboBox<String> comboTaille;
    private JCheckBox checkMRV, checkDegre, checkLCV, checkFC, checkAC3;
    private JLabel labelStatut;

    public FenetrePrincipale() {
        setTitle("Binairo / Takuzu - Résolution CSP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panneau de contrôle supérieur
        JPanel panneauHaut = new JPanel(new FlowLayout());
        
        comboTaille = new JComboBox<>(new String[]{"6x6", "8x8", "10x10"});
        JButton btnGenerer = new JButton("Générer Aléatoire");
        JButton btnCharger = new JButton("Charger Exemple");
        
        btnGenerer.addActionListener(e -> genererGrille());
        btnCharger.addActionListener(e -> chargerExemple());
        
        panneauHaut.add(new JLabel("Taille:"));
        panneauHaut.add(comboTaille);
        panneauHaut.add(btnGenerer);
        panneauHaut.add(btnCharger);
        
        add(panneauHaut, BorderLayout.NORTH);

        // Grille centrale
        panneauGrille = new PanneauGrille(new Grille(6));
        JPanel conteneurCentre = new JPanel();
        conteneurCentre.add(panneauGrille);
        add(conteneurCentre, BorderLayout.CENTER);

        // Panneau d'options à droite
        JPanel panneauDroit = new JPanel();
        panneauDroit.setLayout(new javax.swing.BoxLayout(panneauDroit, javax.swing.BoxLayout.Y_AXIS));
        
        checkMRV = new JCheckBox("Heuristique MRV");
        checkDegre = new JCheckBox("Heuristique Degré");
        checkLCV = new JCheckBox("Heuristique LCV");
        checkFC = new JCheckBox("Forward Checking");
        checkAC3 = new JCheckBox("Pré-traitement AC-3");
        
        panneauDroit.add(new JLabel("Algorithmes:"));
        panneauDroit.add(checkMRV);
        panneauDroit.add(checkDegre);
        panneauDroit.add(checkLCV);
        panneauDroit.add(checkFC);
        panneauDroit.add(checkAC3);
        
        JButton btnResoudre = new JButton("Résoudre");
        JButton btnVerifier = new JButton("Vérifier Validité");
        JButton btnEffacer = new JButton("Effacer");
        
        btnResoudre.addActionListener(e -> resoudre());
        btnVerifier.addActionListener(e -> verifier());
        btnEffacer.addActionListener(e -> effacer());
        
        panneauDroit.add(btnResoudre);
        panneauDroit.add(btnVerifier);
        panneauDroit.add(btnEffacer);

        JButton btnIndice = new JButton("Indice");
        JButton btnSauvegarder = new JButton("Sauvegarder");
        JButton btnChargerGrille = new JButton("Charger Grille");

        btnIndice.addActionListener(e -> donnerIndice());
        btnSauvegarder.addActionListener(e -> sauvegarderGrille());
        btnChargerGrille.addActionListener(e -> chargerGrille());

        panneauDroit.add(btnIndice);
        panneauDroit.add(btnSauvegarder);
        panneauDroit.add(btnChargerGrille);
        
        add(panneauDroit, BorderLayout.EAST);
        
        // Statut en bas
        labelStatut = new JLabel("Prêt");
        add(labelStatut, BorderLayout.SOUTH);

    pack();
    setLocationRelativeTo(null);
}

private void genererGrille() {
        String tailleStr = (String) comboTaille.getSelectedItem();
        int taille = Integer.parseInt(tailleStr.split("x")[0]);
        // Générer avec 30% de remplissage
        Grille g = GenerateurGrille.genererAleatoire(taille, 30);
        panneauGrille.setGrille(g);
        pack();
    }
    
    private void chargerExemple() {
        // Charger exemple débutant
        Grille g = GenerateurGrille.getExempleDebutant();
        panneauGrille.setGrille(g);
        comboTaille.setSelectedItem("6x6");
        pack();
    }

    private void resoudre() {
        Grille grilleCourante = panneauGrille.getGrille();
        BinairoCSP csp = new BinairoCSP(grilleCourante);
        SolveurCSP solveur = new SolveurCSP(csp);
        
        solveur.setHeuristiques(checkMRV.isSelected(), checkDegre.isSelected(), checkLCV.isSelected());
        solveur.setInference(checkFC.isSelected(), checkAC3.isSelected());
        
        labelStatut.setText("Résolution en cours...");
        SwingUtilities.invokeLater(() -> {
            Map<Variable, Integer> solution = solveur.resoudre();
            if (solution != null) {
                // Appliquer la solution à la grille
                for (int l = 0; l < grilleCourante.getTaille(); l++) {
                    for (int c = 0; c < grilleCourante.getTaille(); c++) {
                        Variable v = csp.getVariableA(l, c);
                        if (solution.containsKey(v)) {
                            grilleCourante.setCellule(l, c, solution.get(v));
                        }
                    }
                }
                panneauGrille.repaint();
                labelStatut.setText("Résolu! Nœuds: " + solveur.getNombreNoeuds() + ", Temps: " + solveur.getTempsPris() + "ms");
            } else {
                labelStatut.setText("Aucune solution trouvée. Nœuds: " + solveur.getNombreNoeuds());
                JOptionPane.showMessageDialog(this, "Aucune solution trouvée!");
            }
        });
    }
    
    private void verifier() {
        if (ReglesJeu.estGrilleValide(panneauGrille.getGrille())) {
            JOptionPane.showMessageDialog(this, "La grille est actuellement valide (aucune violation détectée).");
        } else {
            JOptionPane.showMessageDialog(this, "La grille contient des violations!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void effacer() {
        int taille = panneauGrille.getGrille().getTaille();
        panneauGrille.setGrille(new Grille(taille));
        labelStatut.setText("Effacé");
    }

    private void donnerIndice() {
        Grille grilleCourante = panneauGrille.getGrille();
        // Vérifier d'abord si la grille est valide
        if (!ReglesJeu.estGrilleValide(grilleCourante)) {
            JOptionPane.showMessageDialog(this, "La grille contient des erreurs, impossible de donner un indice.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BinairoCSP csp = new BinairoCSP(grilleCourante);
        SolveurCSP solveur = new SolveurCSP(csp);
        // Utiliser des paramètres par défaut rapides
        solveur.setHeuristiques(true, true, true); 
        solveur.setInference(true, false);

        Map<Variable, Integer> solution = solveur.resoudre();
        if (solution != null) {
            // Trouver une case vide et la remplir
            for (int l = 0; l < grilleCourante.getTaille(); l++) {
                for (int c = 0; c < grilleCourante.getTaille(); c++) {
                    if (grilleCourante.estVide(l, c)) {
                        Variable v = csp.getVariableA(l, c);
                        if (solution.containsKey(v)) {
                            grilleCourante.setCellule(l, c, solution.get(v));
                            panneauGrille.repaint();
                            labelStatut.setText("Indice donné en (" + l + "," + c + ")");
                            return;
                        }
                    }
                }
            }
            JOptionPane.showMessageDialog(this, "La grille est déjà remplie !");
        } else {
            JOptionPane.showMessageDialog(this, "Aucune solution trouvée pour cette configuration !", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sauvegarderGrille() {
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        if (fileChooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            try (java.io.PrintWriter out = new java.io.PrintWriter(file)) {
                Grille g = panneauGrille.getGrille();
                out.println(g.getTaille());
                for (int l = 0; l < g.getTaille(); l++) {
                    for (int c = 0; c < g.getTaille(); c++) {
                        out.print(g.getCellule(l, c) + " ");
                    }
                    out.println();
                }
                JOptionPane.showMessageDialog(this, "Grille sauvegardée !");
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void chargerGrille() {
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        if (fileChooser.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            try (java.util.Scanner scanner = new java.util.Scanner(file)) {
                if (scanner.hasNextInt()) {
                    int taille = scanner.nextInt();
                    Grille g = new Grille(taille);
                    for (int l = 0; l < taille; l++) {
                        for (int c = 0; c < taille; c++) {
                            if (scanner.hasNextInt()) {
                                g.setCellule(l, c, scanner.nextInt());
                            }
                        }
                    }
                    panneauGrille.setGrille(g);
                    comboTaille.setSelectedItem(taille + "x" + taille);
                    pack();
                    JOptionPane.showMessageDialog(this, "Grille chargée !");
                }
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
