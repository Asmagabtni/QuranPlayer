package quran;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private String nom;
    private List<Sourate> sourates;
    private int indexCourant;
    private boolean modeShuffle;

    public Playlist(String nom) {
        this.nom = nom;
        this.sourates = new ArrayList<>();
        this.indexCourant = 0;
        this.modeShuffle = false;
    }

    public void ajouter(Sourate s) {
        if (!sourates.contains(s)) {
            sourates.add(s);
        }
    }

    public void supprimer(int numero) {
        sourates.removeIf(s -> s.getNumero() == numero);
        if (indexCourant >= sourates.size() && !sourates.isEmpty()) {
            indexCourant = sourates.size() - 1;
        }
    }

    public Sourate getCourante() {
        if (sourates.isEmpty()) return null;
        return sourates.get(indexCourant);
    }

    public Sourate suivante() {
        if (sourates.isEmpty()) return null;
        if (modeShuffle) {
            indexCourant = (int) (Math.random() * sourates.size());
        } else {
            indexCourant = (indexCourant + 1) % sourates.size();
        }
        return sourates.get(indexCourant);
    }

    public Sourate precedente() {
        if (sourates.isEmpty()) return null;
        indexCourant = (indexCourant - 1 + sourates.size()) % sourates.size();
        return sourates.get(indexCourant);
    }

    public void toggleShuffle() {
        modeShuffle = !modeShuffle;
    }

    public void vider() {
        sourates.clear();
        indexCourant = 0;
    }

    public String getNom()              { return nom; }
    public List<Sourate> getSourates()  { return sourates; }
    public boolean isEmpty()            { return sourates.isEmpty(); }
    public int size()                   { return sourates.size(); }
    public boolean isModeShuffle()      { return modeShuffle; }
    public int getIndexCourant()        { return indexCourant; }
    public void setIndexCourant(int i)  { this.indexCourant = i; }
}