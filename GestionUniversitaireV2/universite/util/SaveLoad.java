package universite.util;

import universite.exception.FichierIntrouvableException;
import universite.exception.FormatFichierInvalideException;
import universite.model.Section;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SaveLoad {

    private SaveLoad() {}

    public static void saveToFile(Section section) throws IOException {
        String nomFichier = section.getNomSection() + ".dat";
        ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(nomFichier));
        oos.writeObject(section);
        oos.close();
        System.out.println("Section sauvegardee dans: " + nomFichier);
    }

    public static Section loadFromFile(String nomSection)
            throws FichierIntrouvableException, FormatFichierInvalideException {
        String nomFichier = nomSection + ".dat";
        File f = new File(nomFichier);
        if (!f.exists())
            throw new FichierIntrouvableException("Fichier non trouve: " + nomFichier);
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f));
            Object obj = ois.readObject();
            ois.close();
            if (!(obj instanceof Section))
                throw new FormatFichierInvalideException("Le fichier ne contient pas une Section valide.");
            System.out.println("Section chargee depuis: " + nomFichier);
            return (Section) obj;
        } catch (IOException e) {
            throw new FormatFichierInvalideException("Erreur de lecture: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            throw new FormatFichierInvalideException("Classe inconnue: " + e.getMessage());
        }
    }

    public static List<String[]> lireModulesDepuisFichier(String nomFichier)
            throws FichierIntrouvableException, FormatFichierInvalideException {
        File f = new File(nomFichier);
        if (!f.exists())
            throw new FichierIntrouvableException("Fichier de modules non trouve: " + nomFichier);

        List<String[]> modules = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(f));
            String ligne;
            int numLigne = 0;
            while ((ligne = br.readLine()) != null) {
                numLigne++;
                ligne = ligne.trim();
                if (ligne.isEmpty()) continue;
                String[] parts = ligne.split(":");
                if (parts.length != 2)
                    throw new FormatFichierInvalideException(
                        "Format invalide ligne " + numLigne + ": '" + ligne + "'. Attendu: Nom:credit");
                try {
                    String nom = parts[0].trim();
                    int credit = Integer.parseInt(parts[1].trim());
                    modules.add(new String[]{nom, String.valueOf(credit)});
                } catch (NumberFormatException e) {
                    throw new FormatFichierInvalideException(
                        "Credit invalide ligne " + numLigne + ": '" + parts[1] + "'");
                }
            }
            br.close();
        } catch (IOException e) {
            throw new FormatFichierInvalideException("Erreur de lecture: " + e.getMessage());
        }
        return modules;
    }
}
