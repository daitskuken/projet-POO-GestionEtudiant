package universite.model;

import universite.exception.DateNaissanceInvalideException;
import universite.exception.EmailInvalideException;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Etudiant implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private String prenom;
    private String email;
    private LocalDate dateNaissance;
    private ArrayList<ModuleCours> modules;

    public Etudiant(String id, String nom, String prenom, String email, LocalDate dateNaissance)
            throws EmailInvalideException, DateNaissanceInvalideException {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        setEmail(email);
        setDateNaissance(dateNaissance);
        this.modules = new ArrayList<>();
    }

    // --- Validation ---

    private void validerEmail(String email) throws EmailInvalideException {
        if (email == null || !email.contains("@"))
            throw new EmailInvalideException("Email invalide: '" + email + "'. Doit contenir '@'.");
    }

    private void validerDateNaissance(LocalDate date) throws DateNaissanceInvalideException {
        if (date == null)
            throw new DateNaissanceInvalideException("La date de naissance ne peut pas etre nulle.");
        if (date.isAfter(LocalDate.now()))
            throw new DateNaissanceInvalideException("La date de naissance ne peut pas etre dans le futur: " + date);
    }

    // --- Methodes metier ---

    public void ajouterModule(ModuleCours m) {
        modules.add(m);
    }

    public ArrayList<ModuleCours> getModules() {
        return modules;
    }

    public ModuleCours getModule(String nomModule) {
        for (ModuleCours m : modules) {
            if (m.getNom().equalsIgnoreCase(nomModule)) {
                return m;
            }
        }
        return null;
    }

    // --- Getters / Setters ---

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public LocalDate getDateNaissance() { return dateNaissance; }

    public void setId(String id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public void setEmail(String email) throws EmailInvalideException {
        validerEmail(email);
        this.email = email;
    }

    public void setDateNaissance(LocalDate date) throws DateNaissanceInvalideException {
        validerDateNaissance(date);
        this.dateNaissance = date;
    }

    // --- equals / hashCode bases sur id ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Etudiant)) return false;
        Etudiant etudiant = (Etudiant) o;
        return Objects.equals(id, etudiant.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
            "Etudiant{id='%s', nom='%s', prenom='%s', email='%s', dateNaissance=%s, modules=%d}",
            id, nom, prenom, email, dateNaissance, modules.size()
        );
    }
}
