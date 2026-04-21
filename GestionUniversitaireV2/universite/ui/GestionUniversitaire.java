package universite.ui;

import universite.exception.*;
import universite.model.*;
import universite.util.SaveLoad;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class GestionUniversitaire {

    private Section section;
    private Scanner scanner;
    private boolean enExecution;
    private List<Cycle> cycles;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public GestionUniversitaire() {
        this.scanner = new Scanner(System.in);
        this.enExecution = true;
        this.cycles = new ArrayList<>();
    }

    // =========================================================
    //  DEMARRAGE
    // =========================================================

    public void demarrer() {
        System.out.println("\n=============================================");
        System.out.println("    SYSTEME DE GESTION UNIVERSITAIRE        ");
        System.out.println("=============================================");
        initialiserSection();

        while (enExecution) {
            afficherMenuPrincipal();
            int choix = lireEntier("Votre choix: ", 1, 11);
            traiterMenuPrincipal(choix);
        }

        scanner.close();
        System.out.println("\nAu revoir !");
    }

    private void initialiserSection() {
        System.out.println("\n1. Creer une nouvelle section");
        System.out.println("2. Charger depuis un fichier");
        int choix = lireEntier("Choix: ", 1, 2);

        if (choix == 1) {
            creerNouvelleSection();
        } else {
            System.out.print("Nom de la section a charger: ");
            String nom = scanner.nextLine().trim();
            try {
                section = SaveLoad.loadFromFile(nom);
                System.out.println("Section '" + section.getNomSection() + "' chargee avec succes.");
            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage() + ". Creation d'une nouvelle section.");
                creerNouvelleSection();
            }
        }
    }

    private void creerNouvelleSection() {
        System.out.print("Nom de la section: ");
        String nom = scanner.nextLine().trim();
        System.out.println("Types de cycle: Ingenieur, Licence, Master, Doctorat");
        System.out.print("Type de cycle: ");
        String cycle = scanner.nextLine().trim();
        section = new Section(nom, cycle);
        System.out.println("Section '" + nom + "' creee.");
    }

    // =========================================================
    //  MENU PRINCIPAL
    // =========================================================

    private void afficherMenuPrincipal() {
        System.out.println("\n=============================================");
        System.out.println("          GESTION UNIVERSITAIRE             ");
        System.out.println("  Section: " + section.getNomSection());
        System.out.println("=============================================");
        System.out.println("  1.  Gestion des etudiants");
        System.out.println("  2.  Gestion des groupes");
        System.out.println("  3.  Gestion des modules et notes");
        System.out.println("  4.  Gestion des semestres");
        System.out.println("  5.  Gestion des cycles");
        System.out.println("  6.  Affecter les modules (depuis fichier)");
        System.out.println("  7.  Rechercher un etudiant");
        System.out.println("  8.  Statistiques");
        System.out.println("  9.  Sauvegarder la section");
        System.out.println("  10. Charger une section");
        System.out.println("  11. Quitter");
        System.out.println("=============================================");
    }

    private void traiterMenuPrincipal(int choix) {
        switch (choix) {
            case 1:
                menuEtudiants();
                break;
            case 2:
                menuGroupes();
                break;
            case 3:
                menuModulesNotes();
                break;
            case 4:
                menuSemestres();
                break;
            case 5:
                menuCycles();
                break;
            case 6:
                affecterModulesDepuisFichier();
                break;
            case 7:
                rechercherEtudiant();
                break;
            case 8:
                afficherStatistiques();
                break;
            case 9:
                sauvegarderSection();
                break;
            case 10:
                chargerSection();
                break;
            case 11:
                enExecution = false;
                break;
            default:
                System.out.println("Choix invalide.");
                break;
        }
    }

    // =========================================================
    //  MENU ETUDIANTS
    // =========================================================

    private void menuEtudiants() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES ETUDIANTS ---");
            System.out.println("1. Ajouter un etudiant");
            System.out.println("2. Modifier un etudiant");
            System.out.println("3. Supprimer un etudiant");
            System.out.println("4. Rechercher un etudiant");
            System.out.println("5. Lister tous les etudiants");
            System.out.println("6. Retour");
            int choix = lireEntier("Choix: ", 1, 6);

            switch (choix) {
                case 1:
                    ajouterEtudiant();
                    break;
                case 2:
                    modifierEtudiant();
                    break;
                case 3:
                    supprimerEtudiant();
                    break;
                case 4:
                    rechercherEtudiant();
                    break;
                case 5:
                    listerTousLesEtudiants();
                    break;
                case 6:
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        }
    }

    private void ajouterEtudiant() {
        System.out.println("\n--- Ajouter un etudiant ---");
        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nom: ");
        String nom = scanner.nextLine().trim();
        System.out.print("Prenom: ");
        String prenom = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Date de naissance (dd/MM/yyyy): ");
        String dateStr = scanner.nextLine().trim();

        try {
            LocalDate date = LocalDate.parse(dateStr, DATE_FORMAT);
            Etudiant e = new Etudiant(id, nom, prenom, email, date);

            if (!section.getGroupes().isEmpty()) {
                System.out.print("Ajouter a un groupe (nom du groupe, ou ENTREE pour ignorer): ");
                String nomGroupe = scanner.nextLine().trim();
                if (!nomGroupe.isEmpty()) {
                    section.ajouterEtudiantDansGroupe(e, nomGroupe);
                    System.out.println("Etudiant ajoute au groupe '" + nomGroupe + "'.");
                    return;
                }
            }
            System.out.println("Etudiant cree. Utilisez 'Gestion des groupes' pour l'ajouter a un groupe.");

        } catch (DateTimeParseException ex) {
            System.out.println("Erreur: Format de date invalide. Utilisez dd/MM/yyyy.");
        } catch (EmailInvalideException ex) {
            System.out.println("Erreur: " + ex.getMessage());
        } catch (DateNaissanceInvalideException ex) {
            System.out.println("Erreur: " + ex.getMessage());
        } catch (EtudiantNotFoundException ex) {
            System.out.println("Erreur: " + ex.getMessage());
        }
    }

    private void modifierEtudiant() {
        System.out.print("ID de l'etudiant a modifier: ");
        String id = scanner.nextLine().trim();

        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        System.out.println("Etudiant actuel: " + e);

        System.out.print("Nouveau nom (ENTREE = garder '" + e.getNom() + "'): ");
        String nom = scanner.nextLine().trim();
        if (!nom.isEmpty()) e.setNom(nom);

        System.out.print("Nouveau prenom (ENTREE = garder '" + e.getPrenom() + "'): ");
        String prenom = scanner.nextLine().trim();
        if (!prenom.isEmpty()) e.setPrenom(prenom);

        System.out.print("Nouvel email (ENTREE = garder '" + e.getEmail() + "'): ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) {
            try {
                e.setEmail(email);
            } catch (EmailInvalideException ex) {
                System.out.println("Erreur: " + ex.getMessage());
            }
        }
        System.out.println("Etudiant modifie avec succes.");
    }

    private void supprimerEtudiant() {
        System.out.print("ID de l'etudiant a supprimer: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nom du groupe: ");
        String nomGroupe = scanner.nextLine().trim();
        try {
            section.supprimerEtudiantDeGroupe(id, nomGroupe);
            System.out.println("Etudiant supprime du groupe.");
        } catch (EtudiantNotFoundException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void listerTousLesEtudiants() {
        List<Etudiant> tous = section.getTousLesEtudiants();
        if (tous.isEmpty()) {
            System.out.println("Aucun etudiant dans la section.");
            return;
        }
        System.out.println("\n=== Tous les etudiants (" + tous.size() + ") ===");

        // Tri par nom (sans stream)
        tous.sort(new Comparator<Etudiant>() {
            public int compare(Etudiant a, Etudiant b) {
                return a.getNom().compareTo(b.getNom());
            }
        });

        for (Etudiant e : tous) {
            System.out.println("  [" + e.getId() + "] " + e.getNom() + " " + e.getPrenom() + " - " + e.getEmail());
        }
    }

    // =========================================================
    //  MENU GROUPES
    // =========================================================

    private void menuGroupes() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES GROUPES ---");
            System.out.println("1. Creer un groupe");
            System.out.println("2. Ajouter un etudiant a un groupe");
            System.out.println("3. Supprimer un etudiant d'un groupe");
            System.out.println("4. Changer un etudiant de groupe");
            System.out.println("5. Lister les etudiants d'un groupe");
            System.out.println("6. Lister tous les groupes");
            System.out.println("7. Retour");
            int choix = lireEntier("Choix: ", 1, 7);

            switch (choix) {
                case 1:
                    creerGroupe();
                    break;
                case 2:
                    ajouterEtudiantDansGroupe();
                    break;
                case 3:
                    supprimerEtudiantDeGroupe();
                    break;
                case 4:
                    changerEtudiantDeGroupe();
                    break;
                case 5:
                    listerEtudiantsGroupe();
                    break;
                case 6:
                    section.listerGroupes();
                    break;
                case 7:
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        }
    }

    private void creerGroupe() {
        System.out.print("Nom du groupe: ");
        String nom = scanner.nextLine().trim();
        section.ajouterGroupe(new Groupe(nom));
        System.out.println("Groupe '" + nom + "' cree.");
    }

    private void ajouterEtudiantDansGroupe() {
        System.out.println("\n--- Ajouter un etudiant a un groupe ---");
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();

        Etudiant etudiant = trouverEtudiantParId(id);

        if (etudiant == null) {
            System.out.println("Etudiant non trouve. Creation d'un nouvel etudiant.");
            System.out.print("Nom: ");
            String nom = scanner.nextLine().trim();
            System.out.print("Prenom: ");
            String prenom = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Date de naissance (dd/MM/yyyy): ");
            String dateStr = scanner.nextLine().trim();
            try {
                LocalDate date = LocalDate.parse(dateStr, DATE_FORMAT);
                etudiant = new Etudiant(id, nom, prenom, email, date);
            } catch (DateTimeParseException ex) {
                System.out.println("Erreur: Format de date invalide.");
                return;
            } catch (EmailInvalideException ex) {
                System.out.println("Erreur: " + ex.getMessage());
                return;
            } catch (DateNaissanceInvalideException ex) {
                System.out.println("Erreur: " + ex.getMessage());
                return;
            }
        }

        System.out.print("Nom du groupe: ");
        String nomGroupe = scanner.nextLine().trim();
        try {
            section.ajouterEtudiantDansGroupe(etudiant, nomGroupe);
            System.out.println("Etudiant ajoute au groupe '" + nomGroupe + "'.");
        } catch (EtudiantNotFoundException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void supprimerEtudiantDeGroupe() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nom du groupe: ");
        String groupe = scanner.nextLine().trim();
        try {
            section.supprimerEtudiantDeGroupe(id, groupe);
            System.out.println("Etudiant supprime du groupe.");
        } catch (EtudiantNotFoundException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void changerEtudiantDeGroupe() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        System.out.print("Ancien groupe: ");
        String ancien = scanner.nextLine().trim();
        System.out.print("Nouveau groupe: ");
        String nouveau = scanner.nextLine().trim();
        try {
            section.changerEtudiantDeGroupe(id, ancien, nouveau);
            System.out.println("Etudiant deplace vers le groupe '" + nouveau + "'.");
        } catch (EtudiantNotFoundException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void listerEtudiantsGroupe() {
        System.out.print("Nom du groupe: ");
        String nom = scanner.nextLine().trim();
        try {
            Groupe g = section.getGroupe(nom);
            g.listerEtudiants();
        } catch (EtudiantNotFoundException e) {
            System.out.println("Erreur: " + e.getMessage());
        } catch (GroupeVideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    // =========================================================
    //  MENU MODULES ET NOTES
    // =========================================================

    private void menuModulesNotes() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES MODULES ET NOTES ---");
            System.out.println("1. Creer un module pour un etudiant");
            System.out.println("2. Saisir une note (test/exam/tp)");
            System.out.println("3. Calculer le CC d'un etudiant");
            System.out.println("4. Calculer la moyenne d'un etudiant");
            System.out.println("5. Afficher le releve de notes");
            System.out.println("6. Retour");
            int choix = lireEntier("Choix: ", 1, 6);

            switch (choix) {
                case 1:
                    creerModuleEtudiant();
                    break;
                case 2:
                    saisirNote();
                    break;
                case 3:
                    calculerCC();
                    break;
                case 4:
                    calculerMoyenne();
                    break;
                case 5:
                    afficherReleve();
                    break;
                case 6:
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        }
    }

    private void creerModuleEtudiant() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        System.out.print("Nom du module: ");
        String nomMod = scanner.nextLine().trim();
        int credit = lireEntier("Credits: ", 1, 30);
        e.ajouterModule(new ModuleCours(nomMod, credit));
        System.out.println("Module '" + nomMod + "' ajoute a l'etudiant.");
    }

    private void saisirNote() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        if (e.getModules().isEmpty()) {
            System.out.println("Cet etudiant n'a aucun module.");
            return;
        }

        System.out.print("Nom du module: ");
        String nomMod = scanner.nextLine().trim();
        ModuleCours m = e.getModule(nomMod);
        if (m == null) {
            System.out.println("Erreur: Module '" + nomMod + "' non trouve.");
            return;
        }

        System.out.println("Type de note:");
        System.out.println("1. Test");
        System.out.println("2. Exam");
        System.out.println("3. TP");
        int type = lireEntier("Choix: ", 1, 3);

        System.out.print("Note (0-20): ");
        double note;
        try {
            note = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("Erreur: Note invalide.");
            return;
        }

        try {
            switch (type) {
                case 1:
                    m.setTest(note);
                    break;
                case 2:
                    m.setExam(note);
                    break;
                case 3:
                    m.setTp(note);
                    break;
                default:
                    break;
            }
            System.out.println("Note saisie avec succes.");
        } catch (NoteInvalideException ex) {
            System.out.println("Erreur: " + ex.getMessage());
        }
    }

    private void calculerCC() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        System.out.print("Nom du module: ");
        String nomMod = scanner.nextLine().trim();
        ModuleCours m = e.getModule(nomMod);
        if (m == null) {
            System.out.println("Erreur: Module non trouve.");
            return;
        }
        System.out.printf("CC de %s pour le module '%s': %.2f%n",
                e.getPrenom(), m.getNom(), m.calculerCC());
    }

    private void calculerMoyenne() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        System.out.print("Nom du module: ");
        String nomMod = scanner.nextLine().trim();
        ModuleCours m = e.getModule(nomMod);
        if (m == null) {
            System.out.println("Erreur: Module non trouve.");
            return;
        }
        System.out.printf("Moyenne de %s pour le module '%s': %.2f%n",
                e.getPrenom(), m.getNom(), m.calculerMoyenneModule());
    }

    private void afficherReleve() {
        System.out.print("ID de l'etudiant: ");
        String id = scanner.nextLine().trim();
        Etudiant e = trouverEtudiantParId(id);
        if (e == null) return;

        System.out.println("\n================================================");
        System.out.println("  RELEVE DE NOTES");
        System.out.println("  Etudiant : " + e.getPrenom() + " " + e.getNom());
        System.out.println("  ID       : " + e.getId());
        System.out.println("================================================");
        System.out.printf("%-15s %-8s %-7s %-7s %-7s %-8s%n",
                "Module", "Credits", "Test", "TP", "CC", "Moyenne");
        System.out.println("------------------------------------------------");

        double sommeCredits = 0;
        double sommePonderee = 0;

        for (ModuleCours m : e.getModules()) {
            String testStr  = m.getTest() != null ? String.format("%.2f", m.getTest()) : "--";
            String tpStr    = m.getTp()   != null ? String.format("%.2f", m.getTp())   : "--";
            System.out.printf("%-15s %-8d %-7s %-7s %-7.2f %-8.2f%n",
                    m.getNom(), m.getCredit(), testStr, tpStr,
                    m.calculerCC(), m.calculerMoyenneModule());
            sommeCredits += m.getCredit();
            sommePonderee += m.calculerMoyenneModule() * m.getCredit();
        }

        System.out.println("================================================");
        if (sommeCredits > 0) {
            System.out.printf("  Moyenne generale ponderee : %.2f / 20%n",
                    sommePonderee / sommeCredits);
        } else {
            System.out.println("  Aucun module enregistre.");
        }
        System.out.println("================================================");
    }

    // =========================================================
    //  MENU SEMESTRES
    // =========================================================

    private void menuSemestres() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES SEMESTRES ---");
            System.out.println("1. Creer un semestre");
            System.out.println("2. Ajouter un module a un semestre");
            System.out.println("3. Supprimer un module d'un semestre");
            System.out.println("4. Lister les modules d'un semestre");
            System.out.println("5. Lister tous les semestres");
            System.out.println("6. Retour");
            int choix = lireEntier("Choix: ", 1, 6);

            switch (choix) {
                case 1:
                    creerSemestre();
                    break;
                case 2:
                    ajouterModuleSemestre();
                    break;
                case 3:
                    supprimerModuleSemestre();
                    break;
                case 4:
                    listerModulesSemestre();
                    break;
                case 5:
                    section.listerSemestres();
                    break;
                case 6:
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        }
    }

    private void creerSemestre() {
        int num = lireEntier("Numero du semestre: ", 1, 20);
        section.ajouterSemestre(new Semestre(num));
        System.out.println("Semestre " + num + " cree.");
    }

    private void ajouterModuleSemestre() {
        int num = lireEntier("Numero du semestre: ", 1, 20);
        System.out.print("Nom du module: ");
        String nom = scanner.nextLine().trim();
        try {
            section.getSemestre(num).ajouterNomModule(nom);
            System.out.println("Module ajoute au semestre " + num + ".");
        } catch (SemestreInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void supprimerModuleSemestre() {
        int num = lireEntier("Numero du semestre: ", 1, 20);
        System.out.print("Nom du module a supprimer: ");
        String nom = scanner.nextLine().trim();
        try {
            section.getSemestre(num).supprimerNomModule(nom);
            System.out.println("Module supprime du semestre " + num + ".");
        } catch (SemestreInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    private void listerModulesSemestre() {
        int num = lireEntier("Numero du semestre: ", 1, 20);
        try {
            Semestre s = section.getSemestre(num);
            System.out.println("Modules du semestre " + num + ": " + s.getNomsModules());
        } catch (SemestreInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    // =========================================================
    //  MENU CYCLES
    // =========================================================

    private void menuCycles() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES CYCLES ---");
            System.out.println("1. Creer un cycle");
            System.out.println("2. Ajouter un module a un cycle");
            System.out.println("3. Supprimer un module d'un cycle");
            System.out.println("4. Lister les modules d'un cycle");
            System.out.println("5. Lister tous les cycles");
            System.out.println("6. Retour");
            int choix = lireEntier("Choix: ", 1, 6);

            switch (choix) {
                case 1:
                    creerCycle();
                    break;
                case 2:
                    ajouterModuleCycle();
                    break;
                case 3:
                    supprimerModuleCycle();
                    break;
                case 4:
                    listerModulesCycle();
                    break;
                case 5:
                    listerCycles();
                    break;
                case 6:
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        }
    }

    private void creerCycle() {
        System.out.print("Nom compose du cycle (ex: Ingenieur1): ");
        String nom = scanner.nextLine().trim();
        cycles.add(new Cycle(nom));
        System.out.println("Cycle '" + nom + "' cree.");
    }

    private Cycle trouverCycle(String nom) {
        for (Cycle c : cycles) {
            if (c.getNomCompose().equalsIgnoreCase(nom)) return c;
        }
        return null;
    }

    private void ajouterModuleCycle() {
        System.out.print("Nom du cycle: ");
        String nom = scanner.nextLine().trim();
        Cycle c = trouverCycle(nom);
        if (c == null) { System.out.println("Erreur: Cycle non trouve."); return; }
        System.out.print("Nom du module: ");
        c.ajouterNomModule(scanner.nextLine().trim());
        System.out.println("Module ajoute au cycle.");
    }

    private void supprimerModuleCycle() {
        System.out.print("Nom du cycle: ");
        Cycle c = trouverCycle(scanner.nextLine().trim());
        if (c == null) { System.out.println("Erreur: Cycle non trouve."); return; }
        System.out.print("Nom du module a supprimer: ");
        c.supprimerNomModule(scanner.nextLine().trim());
        System.out.println("Module supprime du cycle.");
    }

    private void listerModulesCycle() {
        System.out.print("Nom du cycle: ");
        Cycle c = trouverCycle(scanner.nextLine().trim());
        if (c == null) { System.out.println("Erreur: Cycle non trouve."); return; }
        System.out.println("Modules de " + c.getNomCompose() + ": " + c.getNomsModules());
    }

    private void listerCycles() {
        if (cycles.isEmpty()) {
            System.out.println("Aucun cycle cree.");
            return;
        }
        for (Cycle c : cycles) {
            System.out.println("  " + c);
        }
    }

    // =========================================================
    //  AFFECTER MODULES DEPUIS FICHIER
    // =========================================================

    private void affecterModulesDepuisFichier() {
        System.out.print("Nom du fichier de modules (ex: moduleSectionA.dat): ");
        String fichier = scanner.nextLine().trim();
        int numSemestre = lireEntier("Numero du semestre: ", 1, 20);
        try {
            List<String[]> modulesData = SaveLoad.lireModulesDepuisFichier(fichier);
            Semestre s = section.getSemestre(numSemestre);
            for (String[] md : modulesData) {
                s.ajouterNomModule(md[0]);
            }
            section.affecterModulesAuxEtudiants(numSemestre, modulesData);
            System.out.println("Modules affectes a tous les etudiants du semestre " + numSemestre + ".");
        } catch (FichierIntrouvableException e) {
            System.out.println("Erreur: " + e.getMessage());
        } catch (FormatFichierInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        } catch (SemestreInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    // =========================================================
    //  RECHERCHE
    // =========================================================

    private void rechercherEtudiant() {
        System.out.print("Critere de recherche (ID, nom, prenom, email): ");
        String critere = scanner.nextLine().trim();
        List<Etudiant> resultats = section.rechercherEtudiant(critere);
        if (resultats.isEmpty()) {
            System.out.println("Aucun etudiant trouve pour: '" + critere + "'");
        } else {
            System.out.println("Resultats (" + resultats.size() + "):");
            for (Etudiant e : resultats) {
                System.out.println("  [" + e.getId() + "] " + e.getNom() + " "
                        + e.getPrenom() + " - " + e.getEmail());
            }
        }
    }

    // =========================================================
    //  STATISTIQUES
    // =========================================================

    private void afficherStatistiques() {
        List<Etudiant> tous = section.getTousLesEtudiants();

        System.out.println("\n================================");
        System.out.println("         STATISTIQUES           ");
        System.out.println("================================");
        System.out.println("  Nombre d'etudiants : " + tous.size());
        System.out.println("  Nombre de groupes  : " + section.getGroupes().size());
        System.out.println("  Nombre de semestres: " + section.getSemestres().size());

        // Calcul manuel de la moyenne, max, min
        double somme = 0;
        double max = -1;
        double min = 21;
        int compteur = 0;

        for (Etudiant e : tous) {
            for (ModuleCours m : e.getModules()) {
                double moy = m.calculerMoyenneModule();
                somme += moy;
                if (moy > max) max = moy;
                if (moy < min) min = moy;
                compteur++;
            }
        }

        if (compteur > 0) {
            System.out.printf("  Moyenne generale   : %.2f / 20%n", somme / compteur);
            System.out.printf("  Note max           : %.2f%n", max);
            System.out.printf("  Note min           : %.2f%n", min);
        } else {
            System.out.println("  Aucune note enregistree.");
        }
        System.out.println("================================");

        // Top 3 etudiants
        if (!tous.isEmpty()) {
            System.out.println("\nTop 3 etudiants par moyenne:");

            // Calcul de la moyenne par etudiant
            List<Etudiant> avecModules = new ArrayList<>();
            for (Etudiant e : tous) {
                if (!e.getModules().isEmpty()) avecModules.add(e);
            }

            avecModules.sort(new Comparator<Etudiant>() {
                public int compare(Etudiant a, Etudiant b) {
                    double moyA = calculerMoyenneEtudiant(a);
                    double moyB = calculerMoyenneEtudiant(b);
                    return Double.compare(moyB, moyA); // decroissant
                }
            });

            int limite = Math.min(3, avecModules.size());
            for (int i = 0; i < limite; i++) {
                Etudiant e = avecModules.get(i);
                System.out.printf("  %d. %s %s - %.2f/20%n",
                        i + 1, e.getPrenom(), e.getNom(), calculerMoyenneEtudiant(e));
            }
        }
    }

    private double calculerMoyenneEtudiant(Etudiant e) {
        if (e.getModules().isEmpty()) return 0;
        double somme = 0;
        for (ModuleCours m : e.getModules()) {
            somme += m.calculerMoyenneModule();
        }
        return somme / e.getModules().size();
    }

    // =========================================================
    //  SAUVEGARDE / CHARGEMENT
    // =========================================================

    private void sauvegarderSection() {
        try {
            SaveLoad.saveToFile(section);
            System.out.println("Section '" + section.getNomSection() + "' sauvegardee.");
        } catch (Exception e) {
            System.out.println("Erreur de sauvegarde: " + e.getMessage());
        }
    }

    private void chargerSection() {
        System.out.print("Nom de la section a charger: ");
        String nom = scanner.nextLine().trim();
        try {
            section = SaveLoad.loadFromFile(nom);
            System.out.println("Section '" + section.getNomSection() + "' chargee.");
        } catch (FichierIntrouvableException e) {
            System.out.println("Erreur: " + e.getMessage());
        } catch (FormatFichierInvalideException e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }

    // =========================================================
    //  UTILITAIRES
    // =========================================================

    private Etudiant trouverEtudiantParId(String id) {
        List<Etudiant> res = section.rechercherEtudiant(id);
        for (Etudiant e : res) {
            if (e.getId().equals(id)) return e;
        }
        System.out.println("Erreur: Etudiant non trouve avec ID: " + id);
        return null;
    }

    private int lireEntier(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("Veuillez entrer un nombre entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Entree invalide. Veuillez entrer un nombre entier.");
            }
        }
    }

    // =========================================================
    //  MAIN
    // =========================================================

    public static void main(String[] args) {
        new GestionUniversitaire().demarrer();
    }
}
