package com.binairo.csp;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente le domaine d'une variable (ensemble de valeurs possibles).
 */
public class Domaine {
    private List<Integer> valeurs;

    public Domaine(List<Integer> valeursInitiales) {
        this.valeurs = new ArrayList<>(valeursInitiales);
    }

    public Domaine(Domaine autre) {
        this.valeurs = new ArrayList<>(autre.valeurs);
    }

    public List<Integer> getValeurs() {
        return valeurs;
    }

    public boolean contient(int valeur) {
        return valeurs.contains(valeur);
    }

    public void retirer(int valeur) {
        valeurs.remove(Integer.valueOf(valeur));
    }

    public void ajouter(int valeur) {
        if (!valeurs.contains(valeur)) {
            valeurs.add(valeur);
        }
    }

    public int taille() {
        return valeurs.size();
    }

    public boolean estVide() {
        return valeurs.isEmpty();
    }
    
    @Override
    public String toString() {
        return valeurs.toString();
    }
}
