package universite.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Semestre implements Serializable {
    private static final long serialVersionUID = 1L;

    private int numero;
    private ArrayList<String> nomsModules;

    public Semestre(int numero) {
        this.numero = numero;
        this.nomsModules = new ArrayList<>();
    }

    public void ajouterNomModule(String nom) {
        if (!nomsModules.contains(nom))
            nomsModules.add(nom);
    }

    public void supprimerNomModule(String nom) {
        nomsModules.remove(nom);
    }

    public boolean chercherModule(String nom) {
        for (String n : nomsModules) {
            if (n.equalsIgnoreCase(nom)) return true;
        }
        return false;
    }

    public ArrayList<String> getNomsModules() { return nomsModules; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public int getNombreModules() { return nomsModules.size(); }

    @Override
    public String toString() {
        return String.format("Semestre{numero=%d, modules=%s}", numero, nomsModules);
    }
}
