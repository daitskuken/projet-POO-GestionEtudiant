package universite.model;

import universite.exception.EtudiantNotFoundException;
import universite.exception.GroupeVideException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Groupe implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nomGroupe;
    private ArrayList<Etudiant> etudiants;

    public Groupe(String nomGroupe) {
        this.nomGroupe = nomGroupe;
        this.etudiants = new ArrayList<>();
    }

    public void ajouterEtudiant(Etudiant e) {
        etudiants.add(e);
    }

    public void supprimerEtudiant(Etudiant e) throws EtudiantNotFoundException {
        if (!etudiants.remove(e))
            throw new EtudiantNotFoundException("Etudiant non trouve dans le groupe: " + e.getId());
    }

    public void supprimerEtudiant(String id) throws EtudiantNotFoundException {
        Etudiant cible = null;
        for (Etudiant e : etudiants) {
            if (e.getId().equals(id)) {
                cible = e;
                break;
            }
        }
        if (cible == null)
            throw new EtudiantNotFoundException("Etudiant non trouve avec ID: " + id);
        etudiants.remove(cible);
    }

    public List<Etudiant> chercherEtudiant(String critere) {
        List<Etudiant> resultats = new ArrayList<>();
        String c = critere.toLowerCase();
        for (Etudiant e : etudiants) {
            if (e.getId().toLowerCase().contains(c)
                    || e.getNom().toLowerCase().contains(c)
                    || e.getPrenom().toLowerCase().contains(c)
                    || e.getEmail().toLowerCase().contains(c)) {
                resultats.add(e);
            }
        }
        return resultats;
    }

    public void listerEtudiants() throws GroupeVideException {
        if (etudiants.isEmpty())
            throw new GroupeVideException("Le groupe '" + nomGroupe + "' est vide.");
        System.out.println("=== Etudiants du groupe: " + nomGroupe + " ===");
        for (Etudiant e : etudiants) {
            System.out.println("  " + e);
        }
    }

    public int getNombreEtudiants() { return etudiants.size(); }
    public boolean estVide() { return etudiants.isEmpty(); }
    public String getNomGroupe() { return nomGroupe; }
    public void setNomGroupe(String nomGroupe) { this.nomGroupe = nomGroupe; }
    public ArrayList<Etudiant> getEtudiants() { return etudiants; }

    @Override
    public String toString() {
        return String.format("Groupe{nom='%s', nbEtudiants=%d}", nomGroupe, etudiants.size());
    }
}
