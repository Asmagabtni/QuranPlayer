package quran;

import java.io.*;
import java.util.*;

public class LecteurQuran {

    private Map<Integer, Sourate> bibliotheque;
    private Playlist playlist;
    private Sourate sourateCourante;

    public LecteurQuran() {
        this.bibliotheque = new LinkedHashMap<>();
        this.playlist     = new Playlist("Ma Playlist");
        chargerDepuisFichier("resources/quran.data/sourates.txt");
    }

    public void chargerDepuisFichier(String chemin) {
        File f = new File(chemin);
        if (!f.exists()) {
            chargerDonneesParDefaut();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                ligne = ligne.trim();
                if (ligne.isEmpty() || ligne.startsWith("#")) continue;
                String[] parts = ligne.split(",");
                if (parts.length < 4) continue;
                try {
                    int    numero        = Integer.parseInt(parts[0].trim());
                    String nom           = parts[1].trim();
                    int    nombreVersets = Integer.parseInt(parts[2].trim());
                    String recitateur    = parts[3].trim();
                    bibliotheque.put(numero, new Sourate(numero, nom, nombreVersets, recitateur));
                } catch (NumberFormatException ignored) {}
            }
        } catch (IOException e) {
            chargerDonneesParDefaut();
        }
        if (bibliotheque.isEmpty()) chargerDonneesParDefaut();
    }

    private void chargerDonneesParDefaut() {
        ajouterSourate(new Sourate(1,   "Al-Fatiha",   7,   "Mishary Rashid"));
        ajouterSourate(new Sourate(2,   "Al-Baqara",   286, "Abdul Basit"));
        ajouterSourate(new Sourate(3,   "Al-Imran",    200, "Maher Al-Muaiqly"));
        ajouterSourate(new Sourate(4,   "An-Nisa",     176, "Mishary Rashid"));
        ajouterSourate(new Sourate(5,   "Al-Maida",    120, "Saad Al-Ghamdi"));
        ajouterSourate(new Sourate(6,   "Al-Anam",     165, "Abdul Basit"));
        ajouterSourate(new Sourate(7,   "Al-Araf",     206, "Mishary Rashid"));
        ajouterSourate(new Sourate(8,   "Al-Anfal",    75,  "Maher Al-Muaiqly"));
        ajouterSourate(new Sourate(9,   "At-Tawba",    129, "Saad Al-Ghamdi"));
        ajouterSourate(new Sourate(10,  "Yunus",       109, "Mishary Rashid"));
        ajouterSourate(new Sourate(18,  "Al-Kahf",     110, "Saad Al-Ghamdi"));
        ajouterSourate(new Sourate(19,  "Maryam",      98,  "Mishary Rashid"));
        ajouterSourate(new Sourate(36,  "Ya-Sin",      83,  "Abdul Basit"));
        ajouterSourate(new Sourate(55,  "Ar-Rahman",   78,  "Mishary Rashid"));
        ajouterSourate(new Sourate(56,  "Al-Waqia",    96,  "Saad Al-Ghamdi"));
        ajouterSourate(new Sourate(67,  "Al-Mulk",     30,  "Maher Al-Muaiqly"));
        ajouterSourate(new Sourate(112, "Al-Ikhlas",   4,   "Mishary Rashid"));
        ajouterSourate(new Sourate(113, "Al-Falaq",    5,   "Mishary Rashid"));
        ajouterSourate(new Sourate(114, "An-Nas",      6,   "Mishary Rashid"));
    }

    public void ajouterSourate(Sourate s) {
        bibliotheque.put(s.getNumero(), s);
    }

    public Sourate getSourateParNumero(int n) { return bibliotheque.get(n); }

    public void lireSourate(int numero) {
        Sourate s = bibliotheque.get(numero);
        if (s != null) { sourateCourante = s; s.play(); }
    }

    public void pause() {
        if (sourateCourante != null) sourateCourante.pause();
    }

    public Sourate suivante() {
        Sourate s = playlist.suivante();
        if (s != null) { sourateCourante = s; s.play(); }
        return s;
    }

    public Sourate precedente() {
        Sourate s = playlist.precedente();
        if (s != null) { sourateCourante = s; s.play(); }
        return s;
    }

    public List<Sourate> rechercherParNom(String motCle) {
        List<Sourate> resultats = new ArrayList<>();
        for (Sourate s : bibliotheque.values()) {
            if (s.getNom().toLowerCase().contains(motCle.toLowerCase())) {
                resultats.add(s);
            }
        }
        return resultats;
    }

    public List<Sourate> getFavoris() {
        List<Sourate> favs = new ArrayList<>();
        for (Sourate s : bibliotheque.values()) {
            if (s.isFavori()) favs.add(s);
        }
        return favs;
    }

    public Map<Integer, Sourate> getBibliotheque() { return bibliotheque; }
    public Playlist getPlaylist()                   { return playlist; }
    public Sourate getSourateCourante()             { return sourateCourante; }
    public void setSourateCourante(Sourate s)       { this.sourateCourante = s; }
}