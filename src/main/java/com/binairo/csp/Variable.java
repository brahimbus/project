package com.binairo.csp;

/**
 * Représente une variable dans le problème de satisfaction de contraintes (CSP).
 */
public class Variable {
    private String id;
    private Domaine domaine;
    private int ligne;
    private int col;
    private Integer valeurAssignee = null;

    public Variable(String id, Domaine domaine, int ligne, int col) {
        this.id = id;
        this.domaine = domaine;
        this.ligne = ligne;
        this.col = col;
    }

    public String getId() {
        return id;
    }

    public Domaine getDomaine() {
        return domaine;
    }

    public void setDomaine(Domaine domaine) {
        this.domaine = domaine;
    }

    public int getLigne() {
        return ligne;
    }

    public int getCol() {
        return col;
    }

    public boolean estAssignee() {
        return valeurAssignee != null;
    }

    public Integer getValeur() {
        return valeurAssignee;
    }

    public void setValeur(Integer valeur) {
        this.valeurAssignee = valeur;
    }

    public void desassigner() {
        this.valeurAssignee = null;
    }
    
    @Override
    public String toString() {
        return id + "=" + (valeurAssignee != null ? valeurAssignee : domaine);
    }
}
