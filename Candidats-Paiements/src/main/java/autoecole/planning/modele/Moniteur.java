package autoecole.planning.modele;

import autoecole.modele.Personne;

/** Moniteur de conduite, rattaché à une personne de l'auto-école. */
public class Moniteur extends Personne {

    private String numeroPermis;
    private boolean actif = true;

    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() {
        return getPrenom() + " " + getNom();
    }
}
