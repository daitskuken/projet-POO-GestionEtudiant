package universite.model;

import universite.exception.NoteInvalideException;
import java.io.Serializable;

public class ModuleCours implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private int credit;
    private Double test;
    private Double exam;
    private Double tp;

    public ModuleCours(String nom, int credit) {
        this.nom = nom;
        this.credit = credit;
    }

    // --- Calculs ---

    public double calculerCC() {
        if (test == null && tp == null) return 0.0;
        if (test == null) return tp;
        if (tp == null) return test;
        return (test + tp) / 2.0;
    }

    public double calculerMoyenneModule() {
        double cc = calculerCC();
        double e = (exam != null) ? exam : 0.0;
        return cc * 0.4 + e * 0.6;
    }

    // --- Validation ---

    private void validerNote(double note) throws NoteInvalideException {
        if (note < 0 || note > 20)
            throw new NoteInvalideException("La note doit etre entre 0 et 20. Valeur recue: " + note);
    }

    // --- Setters avec validation ---

    public void setTest(Double test) throws NoteInvalideException {
        if (test != null) validerNote(test);
        this.test = test;
    }

    public void setExam(Double exam) throws NoteInvalideException {
        if (exam != null) validerNote(exam);
        this.exam = exam;
    }

    public void setTp(Double tp) throws NoteInvalideException {
        if (tp != null) validerNote(tp);
        this.tp = tp;
    }

    // --- Getters ---

    public String getNom() { return nom; }
    public int getCredit() { return credit; }
    public Double getTest() { return test; }
    public Double getExam() { return exam; }
    public Double getTp() { return tp; }
    public void setNom(String nom) { this.nom = nom; }
    public void setCredit(int credit) { this.credit = credit; }

    @Override
    public String toString() {
        return String.format(
            "ModuleCours{nom='%s', credit=%d, test=%s, exam=%s, tp=%s, CC=%.2f, Moyenne=%.2f}",
            nom, credit,
            test != null ? String.format("%.2f", test) : "N/A",
            exam != null ? String.format("%.2f", exam) : "N/A",
            tp   != null ? String.format("%.2f", tp)   : "N/A",
            calculerCC(),
            calculerMoyenneModule()
        );
    }
}
