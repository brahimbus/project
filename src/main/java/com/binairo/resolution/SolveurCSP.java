package com.binairo.resolution;

import com.binairo.csp.CSP;
import com.binairo.csp.Contrainte;
import com.binairo.csp.Domaine;
import com.binairo.csp.Variable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Solveur CSP implémentant Backtracking et Heuristiques.
 */
public class SolveurCSP {
    private CSP csp;
    private long nombreNoeuds;
    private long tempsDebut;
    private boolean utiliserMRV = false;
    private boolean utiliserDegre = false;
    private boolean utiliserLCV = false;
    private boolean utiliserFC = false;
    private boolean utiliserAC3 = false;
    
    public SolveurCSP(CSP csp) {
        this.csp = csp;
    }

    public void setHeuristiques(boolean mrv, boolean degre, boolean lcv) {
        this.utiliserMRV = mrv;
        this.utiliserDegre = degre;
        this.utiliserLCV = lcv;
    }
    
    public void setInference(boolean fc, boolean ac3) {
        this.utiliserFC = fc;
        this.utiliserAC3 = ac3;
    }

    public Map<Variable, Integer> resoudre() {
        nombreNoeuds = 0;
        tempsDebut = System.currentTimeMillis();
        Map<Variable, Integer> assignation = new HashMap<>();
        
        // Initialiser l'assignation avec les variables pré-assignées
        for (Variable v : csp.getVariables()) {
            if (v.estAssignee()) {
                assignation.put(v, v.getValeur());
            }
        }
        
        // Pré-traitement AC-3
        if (utiliserAC3) {
            AC3 ac3 = new AC3(csp);
            if (!ac3.executer()) {
                return null; // État initial incohérent
            }
        }

        return backtracking(assignation);
    }

    private Map<Variable, Integer> backtracking(Map<Variable, Integer> assignation) {
        if (assignation.size() == csp.getVariables().size()) {
            return assignation;
        }

        Variable var = selectionnerVariableNonAssignee(assignation);
        nombreNoeuds++;

        for (Integer valeur : ordonnerValeursDomaine(var, assignation)) {
            if (estCoherent(var, valeur, assignation)) {
                assignation.put(var, valeur);
                var.setValeur(valeur); // Synchroniser l'état de la variable
                
                // Inférence (Forward Checking ou MAC)
                Map<Variable, Domaine> domainesSauvegardes = null;
                boolean succesInference = true;
                
                if (utiliserFC) {
                    domainesSauvegardes = sauvegarderDomaines();
                    succesInference = forwardChecking(var, valeur, assignation);
                }
                
                if (succesInference) {
                    Map<Variable, Integer> resultat = backtracking(assignation);
                    if (resultat != null) {
                        return resultat;
                    }
                }
                
                // Backtrack
                if (utiliserFC) {
                    restaurerDomaines(domainesSauvegardes);
                }
                assignation.remove(var);
                var.desassigner();
            }
        }
        return null;
    }

    private boolean estCoherent(Variable var, Integer valeur, Map<Variable, Integer> assignation) {
        assignation.put(var, valeur);
        boolean coherent = csp.estCoherent(assignation);
        assignation.remove(var);
        return coherent;
    }

    private Variable selectionnerVariableNonAssignee(Map<Variable, Integer> assignation) {
        List<Variable> nonAssignees = new ArrayList<>();
        for (Variable v : csp.getVariables()) {
            if (!assignation.containsKey(v)) {
                nonAssignees.add(v);
            }
        }

        if (utiliserMRV) {
            // MRV (Minimum Remaining Values)
            nonAssignees.sort(Comparator.comparingInt(v -> v.getDomaine().taille()));
            
            // Tie-breaking avec Degré
            if (utiliserDegre) {
                int tailleMin = nonAssignees.get(0).getDomaine().taille();
                List<Variable> candidats = new ArrayList<>();
                for(Variable v : nonAssignees) {
                    if (v.getDomaine().taille() == tailleMin) candidats.add(v);
                    else break;
                }
                
                if (candidats.size() > 1) {
                    candidats.sort((v1, v2) -> Integer.compare(getDegre(v2, assignation), getDegre(v1, assignation))); // Max degré
                    return candidats.get(0);
                }
                return nonAssignees.get(0);
            }
            return nonAssignees.get(0);
        }
        
        if (utiliserDegre) {
            nonAssignees.sort((v1, v2) -> Integer.compare(getDegre(v2, assignation), getDegre(v1, assignation)));
            return nonAssignees.get(0);
        }

        return nonAssignees.get(0);
    }

    private int getDegre(Variable var, Map<Variable, Integer> assignation) {
        int degre = 0;
        for (Contrainte c : csp.getContraintes(var)) {
            for (Variable voisin : c.getPortee()) {
                if (!voisin.equals(var) && !assignation.containsKey(voisin)) {
                    degre++;
                }
            }
        }
        return degre;
    }

    private List<Integer> ordonnerValeursDomaine(Variable var, Map<Variable, Integer> assignation) {
        List<Integer> valeurs = new ArrayList<>(var.getDomaine().getValeurs());
        
        if (utiliserLCV) {
            valeurs.sort(Comparator.comparingInt(val -> compterConflits(var, val, assignation)));
        }
        
        return valeurs;
    }
    
    private int compterConflits(Variable var, int val, Map<Variable, Integer> assignation) {
        int conflits = 0;
        // Implémentation simplifiée pour LCV
        return conflits;
    }
    
    private boolean forwardChecking(Variable var, Integer valeur, Map<Variable, Integer> assignation) {
        for (Contrainte c : csp.getContraintes(var)) {
            for (Variable voisin : c.getPortee()) {
                if (!assignation.containsKey(voisin)) {
                    List<Integer> aRetirer = new ArrayList<>();
                    for (Integer val : voisin.getDomaine().getValeurs()) {
                        assignation.put(voisin, val);
                        if (!c.estSatisfaite(assignation)) {
                            aRetirer.add(val);
                        }
                        assignation.remove(voisin);
                    }
                    
                    for (Integer val : aRetirer) {
                        voisin.getDomaine().retirer(val);
                    }
                    
                    if (voisin.getDomaine().estVide()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    private Map<Variable, Domaine> sauvegarderDomaines() {
        Map<Variable, Domaine> sauvegardes = new HashMap<>();
        for (Variable v : csp.getVariables()) {
            sauvegardes.put(v, new Domaine(v.getDomaine()));
        }
        return sauvegardes;
    }
    
    private void restaurerDomaines(Map<Variable, Domaine> sauvegardes) {
        for (Map.Entry<Variable, Domaine> entree : sauvegardes.entrySet()) {
            entree.getKey().setDomaine(entree.getValue());
        }
    }

    public long getNombreNoeuds() {
        return nombreNoeuds;
    }
    
    public long getTempsPris() {
        return System.currentTimeMillis() - tempsDebut;
    }
}
