package universite.model;

import universite.exception.EtudiantNotFoundException;
import universite.exception.SemestreInvalideException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Section implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nomSection;
    private String cycleType;
    private HashMap<String, Groupe> groupes;
    private HashMap<Integer, Semestre> semestres;

    public Section(String nomSection, String cycleType) {
        this.nomSection = nomSection;
        this.cycleType = cycleType;
        this.groupes = new HashMap<>();
        this.semestres = new HashMap<>();
    }

    // --- Gestion des groupes ---

    public void ajouterGroupe(Groupe g) {
        groupes.put(g.getNomGroupe(), g);
    }

    public Groupe getGroupe(String nomGroupe) throws EtudiantNotFoundException {
        Groupe g = groupes.get(nomGroupe);
        if (g == null)
            throw new EtudiantNotFoundException("Groupe non trouve: " + nomGroupe);
        return g;
    }

    public void listerGroupes() {
        if (groupes.isEmpty()) {
            System.out.println("Aucun groupe cree.");
            return;
        }
        System.out.println("=== Groupes de la section: " + nomSection + " ===");
        for (Groupe g : groupes.values()) {
            System.out.println("  " + g);
        }
    }

    // --- Gestion des etudiants ---

    public void ajouterEtudiantDansGroupe(Etudiant e, String nomGroupe)
            throws EtudiantNotFoundException {
        Groupe g = getGroupe(nomGroupe);
        g.ajouterEtudiant(e);
    }

    public void supprimerEtudiantDeGroupe(String idEtudiant, String nomGroupe)
            throws EtudiantNotFoundException {
        Groupe g = getGroupe(nomGroupe);
        g.supprimerEtudiant(idEtudiant);
    }

    public void changerEtudiantDeGroupe(String id, String ancienGroupe, String nouveauGroupe)
            throws EtudiantNotFoundException {
        Groupe ancien = getGroupe(ancienGroupe);
        Groupe nouveau = getGroupe(nouveauGroupe);

        Etudiant cible = null;
        for (Etudiant e : ancien.getEtudiants()) {
            if (e.getId().equals(id)) {
                cible = e;
                break;
            }
        }
        if (cible == null)
            throw new EtudiantNotFoundException("Etudiant non trouve avec ID: " + id);

        ancien.supprimerEtudiant(id);
        nouveau.ajouterEtudiant(cible);
    }

    public List<Etudiant> rechercherEtudiant(String critere) {
        List<Etudiant> resultats = new ArrayList<>();
        for (Groupe g : groupes.values()) {
            for (Etudiant e : g.chercherEtudiant(critere)) {
                if (!resultats.contains(e)) {
                    resultats.add(e);
                }
            }
        }
        return resultats;
    }

    public List<Etudiant> getTousLesEtudiants() {
        List<Etudiant> tous = new ArrayList<>();
        for (Groupe g : groupes.values()) {
            tous.addAll(g.getEtudiants());
        }
        return tous;
    }

    // --- Gestion des semestres ---

    public void ajouterSemestre(Semestre s) {
        semestres.put(s.getNumero(), s);
    }

    public Semestre getSemestre(int numero) throws SemestreInvalideException {
        Semestre s = semestres.get(numero);
        if (s == null)
            throw new SemestreInvalideException("Semestre numero " + numero + " non trouve.");
        return s;
    }

    public void listerSemestres() {
        if (semestres.isEmpty()) {
            System.out.println("Aucun semestre cree.");
            return;
        }
        for (Map.Entry<Integer, Semestre> entry : semestres.entrySet()) {
            System.out.println("  " + entry.getValue());
        }
    }

    // --- Affecter modules depuis fichier ---

    public void affecterModulesAuxEtudiants(int numeroSemestre, List<String[]> modulesData)
            throws SemestreInvalideException {
        Semestre s = getSemestre(numeroSemestre);
        for (Groupe g : groupes.values()) {
            for (Etudiant e : g.getEtudiants()) {
                for (String[] moduleInfo : modulesData) {
                    String nomMod = moduleInfo[0];
                    int credit = Integer.parseInt(moduleInfo[1]);
                    if (s.chercherModule(nomMod)) {
                        boolean dejaPossede = false;
                        for (ModuleCours m : e.getModules()) {
                            if (m.getNom().equals(nomMod)) {
                                dejaPossede = true;
                                break;
                            }
                        }
                        if (!dejaPossede) {
                            e.ajouterModule(new ModuleCours(nomMod, credit));
                        }
                    }
                }
            }
        }
    }

    // --- Getters / Setters ---

    public String getNomSection() { return nomSection; }
    public void setNomSection(String nomSection) { this.nomSection = nomSection; }
    public String getCycleType() { return cycleType; }
    public void setCycleType(String cycleType) { this.cycleType = cycleType; }
    public HashMap<String, Groupe> getGroupes() { return groupes; }
    public HashMap<Integer, Semestre> getSemestres() { return semestres; }

    @Override
    public String toString() {
        return String.format("Section{nom='%s', cycle='%s', groupes=%d, semestres=%d}",
                nomSection, cycleType, groupes.size(), semestres.size());
    }
}
