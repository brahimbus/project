package com.binairo.csp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Classe de base pour un Problème de Satisfaction de Contraintes.
 */
public class CSP {
    protected List<Variable> variables;
    protected List<Contrainte> contraintes;

    public CSP() {
        this.variables = new ArrayList<>();
        this.contraintes = new ArrayList<>();
    }

    public void ajouterVariable(Variable var) {
        variables.add(var);
    }

    public void ajouterContrainte(Contrainte contrainte) {
        contraintes.add(contrainte);
    }

    public List<Variable> getVariables() {
        return variables;
    }

    public List<Contrainte> getContraintes() {
        return contraintes;
    }
    
    // Helper pour obtenir les contraintes impliquant une variable spécifique
    public List<Contrainte> getContraintes(Variable var) {
        List<Contrainte> resultat = new ArrayList<>();
        for (Contrainte c : contraintes) {
            if (c.getPortee().contains(var)) {
                resultat.add(c);
            }
        }
        return resultat;
    }
    
    // Vérifie si l'assignation est cohérente avec toutes les contraintes
    public boolean estCoherent(Map<Variable, Integer> assignation) {
        for (Contrainte c : contraintes) {
            // Ne vérifier que les contraintes où toutes les variables de la portée sont assignées
            boolean toutesAssignees = true;
            for (Variable v : c.getPortee()) {
                if (!assignation.containsKey(v)) {
                    toutesAssignees = false;
                    break;
                }
            }
            
            if (toutesAssignees && !c.estSatisfaite(assignation)) {
                return false;
            }
        }
        return true;
    }
}
