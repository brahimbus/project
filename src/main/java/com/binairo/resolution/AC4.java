package com.binairo.resolution;

import com.binairo.csp.CSP;

/**
 * Algorithme AC-4 (Simplifié / Wrapper).
 */
public class AC4 {
    private CSP csp;
    
    public AC4(CSP csp) {
        this.csp = csp;
    }

    public boolean executer() {
        // AC-4 est complexe pour les contraintes globales.
        // Utilisation de la logique AC-3 comme équivalent fonctionnel pour ce projet.
        System.out.println("AC-4 complexe pour contraintes globales. Exécution de la logique AC-3.");
        return new AC3(csp).executer();
    }
}
