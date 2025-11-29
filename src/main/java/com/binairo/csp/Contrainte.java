package com.binairo.csp;

import java.util.List;
import java.util.Map;

/**
 * Interface pour définir une contrainte CSP.
 */
public interface Contrainte {
    // Retourne la liste des variables impliquées dans cette contrainte
    List<Variable> getPortee();

    // Vérifie si la contrainte est satisfaite étant donné l'assignation actuelle
    boolean estSatisfaite(Map<Variable, Integer> assignation);
}
