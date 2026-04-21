package universite.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Cycle implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nomCompose;
    private ArrayList<String> nomsModules;
    private ArrayList<Section> sections;

    public Cycle(String nomCompose) {
        this.nomCompose = nomCompose;
        this.nomsModules = new ArrayList<>();
        this.sections = new ArrayList<>();
    }

    public void ajouterNomModule(String nom) {
        if (!nomsModules.contains(nom))
            nomsModules.add(nom);
    }

    public void supprimerNomModule(String nom) {
        nomsModules.remove(nom);
    }

    public ArrayList<String> getNomsModules() { return nomsModules; }

    public void ajouterSection(Section s) {
        sections.add(s);
    }

    public ArrayList<Section> getSections() { return sections; }
    public String getNomCompose() { return nomCompose; }
    public void setNomCompose(String nomCompose) { this.nomCompose = nomCompose; }

    @Override
    public String toString() {
        return String.format("Cycle{nom='%s', modules=%s, sections=%d}",
                nomCompose, nomsModules, sections.size());
    }
}
