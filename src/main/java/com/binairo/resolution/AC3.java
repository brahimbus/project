package com.binairo.resolution;

import com.binairo.csp.CSP;
import com.binairo.csp.Contrainte;
import com.binairo.csp.Variable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Algorithme AC-3 pour la consistance d'arc.
 */
public class AC3 {
    private CSP csp;

    public AC3(CSP csp) {
        this.csp = csp;
    }

    public boolean executer() {
        Queue<Contrainte> file = new LinkedList<>(csp.getContraintes());
        
        while (!file.isEmpty()) {
            Contrainte c = file.poll();
            for (Variable v : c.getPortee()) {
                if (reviser(v, c)) {
                    if (v.getDomaine().estVide()) {
                        return false; // Incohérent
                    }
                    // Ajouter toutes les contraintes impliquant v (sauf c) à la file
                    for (Contrainte contrainteVoisine : csp.getContraintes(v)) {
                        if (!contrainteVoisine.equals(c)) {
                            file.add(contrainteVoisine);
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean reviser(Variable v, Contrainte c) {
        boolean revise = false;
        List<Integer> aRetirer = new ArrayList<>();
        
        for (Integer val : v.getDomaine().getValeurs()) {
            if (!aSupport(v, val, c)) {
                aRetirer.add(val);
                revise = true;
            }
        }
        
        for (Integer val : aRetirer) {
            v.getDomaine().retirer(val);
        }
        
        return revise;
    }

    private boolean aSupport(Variable v, Integer val, Contrainte c) {
        List<Variable> portee = c.getPortee();
        Map<Variable, Integer> assignation = new HashMap<>();
        assignation.put(v, val);
        
        return trouverSupportRecursif(portee, 0, assignation, c, v);
    }
    
    private boolean trouverSupportRecursif(List<Variable> portee, int index, Map<Variable, Integer> assignation, Contrainte c, Variable variableCible) {
        if (index == portee.size()) {
            return c.estSatisfaite(assignation);
        }
        
        Variable courante = portee.get(index);
        if (courante.equals(variableCible)) {
            return trouverSupportRecursif(portee, index + 1, assignation, c, variableCible);
        }
        
        for (Integer val : courante.getDomaine().getValeurs()) {
            assignation.put(courante, val);
            if (trouverSupportRecursif(portee, index + 1, assignation, c, variableCible)) {
                return true;
            }
            assignation.remove(courante);
        }
        
        return false;
    }
}
