package com.binairo.csp;

import com.binairo.jeu.Grille;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Modélisation du problème Binairo en tant que CSP.
 */
public class BinairoCSP extends CSP {
    private Variable[][] grilleVars;
    private int taille;

    public BinairoCSP(Grille grille) {
        super();
        this.taille = grille.getTaille();
        this.grilleVars = new Variable[taille][taille];
        
        // 1. Création des Variables
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille; c++) {
                int val = grille.getCellule(l, c);
                Domaine domaine;
                if (val == Grille.VIDE) {
                    domaine = new Domaine(Arrays.asList(0, 1));
                } else {
                    domaine = new Domaine(Arrays.asList(val));
                }
                Variable var = new Variable("V" + l + "_" + c, domaine, l, c);
                if (val != Grille.VIDE) {
                    var.setValeur(val); // Pré-assigné
                }
                grilleVars[l][c] = var;
                ajouterVariable(var);
            }
        }
        
        // 2. Ajout des Contraintes
        
        // Contraintes d'Adjacence (Ternaire)
        // Horizontale
        for (int l = 0; l < taille; l++) {
            for (int c = 0; c < taille - 2; c++) {
                ajouterContrainte(new ContrainteAdjacence(grilleVars[l][c], grilleVars[l][c+1], grilleVars[l][c+2]));
            }
        }
        // Verticale
        for (int c = 0; c < taille; c++) {
            for (int l = 0; l < taille - 2; l++) {
                ajouterContrainte(new ContrainteAdjacence(grilleVars[l][c], grilleVars[l+1][c], grilleVars[l+2][c]));
            }
        }
        
        // Contraintes d'Équilibre (Ligne/Colonne)
        for (int l = 0; l < taille; l++) {
            List<Variable> varsLigne = new ArrayList<>();
            for (int c = 0; c < taille; c++) varsLigne.add(grilleVars[l][c]);
            ajouterContrainte(new ContrainteEquilibre(varsLigne));
        }
        for (int c = 0; c < taille; c++) {
            List<Variable> varsCol = new ArrayList<>();
            for (int l = 0; l < taille; l++) varsCol.add(grilleVars[l][c]);
            ajouterContrainte(new ContrainteEquilibre(varsCol));
        }
        
        // Contraintes d'Unicité (Toutes les lignes, Toutes les colonnes)
        // Unicité des lignes par paire
        for (int l1 = 0; l1 < taille; l1++) {
            for (int l2 = l1 + 1; l2 < taille; l2++) {
                List<Variable> ligne1 = new ArrayList<>();
                List<Variable> ligne2 = new ArrayList<>();
                for(int c=0; c<taille; c++) ligne1.add(grilleVars[l1][c]);
                for(int c=0; c<taille; c++) ligne2.add(grilleVars[l2][c]);
                ajouterContrainte(new ContrainteUnicite(ligne1, ligne2));
            }
        }
        // Unicité des colonnes par paire
        for (int c1 = 0; c1 < taille; c1++) {
            for (int c2 = c1 + 1; c2 < taille; c2++) {
                List<Variable> col1 = new ArrayList<>();
                List<Variable> col2 = new ArrayList<>();
                for(int l=0; l<taille; l++) col1.add(grilleVars[l][c1]);
                for(int l=0; l<taille; l++) col2.add(grilleVars[l][c2]);
                ajouterContrainte(new ContrainteUnicite(col1, col2));
            }
        }
    }
    
    public Variable getVariableA(int l, int c) {
        return grilleVars[l][c];
    }
    
    // --- Classes Internes de Contraintes ---
    
    private static class ContrainteAdjacence implements Contrainte {
        List<Variable> portee;
        public ContrainteAdjacence(Variable v1, Variable v2, Variable v3) {
            portee = Arrays.asList(v1, v2, v3);
        }
        @Override
        public List<Variable> getPortee() { return portee; }
        @Override
        public boolean estSatisfaite(Map<Variable, Integer> assignation) {
            Integer val1 = assignation.get(portee.get(0));
            Integer val2 = assignation.get(portee.get(1));
            Integer val3 = assignation.get(portee.get(2));
            
            if (val1 == null || val2 == null || val3 == null) return true;
            
            return !(val1.equals(val2) && val2.equals(val3));
        }
    }
    
    private static class ContrainteEquilibre implements Contrainte {
        List<Variable> portee;
        public ContrainteEquilibre(List<Variable> portee) { this.portee = portee; }
        @Override
        public List<Variable> getPortee() { return portee; }
        @Override
        public boolean estSatisfaite(Map<Variable, Integer> assignation) {
            int zeros = 0;
            int uns = 0;
            for (Variable v : portee) {
                Integer val = assignation.get(v);
                if (val != null) {
                    if (val == 0) zeros++;
                    else if (val == 1) uns++;
                }
            }
            int max = (int) Math.ceil(portee.size() / 2.0);
            if (zeros > max || uns > max) return false;
            return true; 
        }
    }
    
    private static class ContrainteUnicite implements Contrainte {
        List<Variable> ensemble1;
        List<Variable> ensemble2;
        List<Variable> portee;
        
        public ContrainteUnicite(List<Variable> ensemble1, List<Variable> ensemble2) {
            this.ensemble1 = ensemble1;
            this.ensemble2 = ensemble2;
            this.portee = new ArrayList<>(ensemble1);
            this.portee.addAll(ensemble2);
        }
        
        @Override
        public List<Variable> getPortee() { return portee; }
        
        @Override
        public boolean estSatisfaite(Map<Variable, Integer> assignation) {
            boolean ensemble1Complet = true;
            for(Variable v : ensemble1) if(!assignation.containsKey(v)) { ensemble1Complet = false; break; }
            
            boolean ensemble2Complet = true;
            for(Variable v : ensemble2) if(!assignation.containsKey(v)) { ensemble2Complet = false; break; }
            
            if (ensemble1Complet && ensemble2Complet) {
                boolean identique = true;
                for(int i=0; i<ensemble1.size(); i++) {
                    if (!assignation.get(ensemble1.get(i)).equals(assignation.get(ensemble2.get(i)))) {
                        identique = false;
                        break;
                    }
                }
                return !identique;
            }
            return true;
        }
    }
}
