package quran;

public class Sourate extends Audio {
    private int numero;
    private int nombreVersets;
    private String recitateur;
    private boolean favori;
    private boolean enPause;

    public Sourate(int numero, String nom, int nombreVersets, String recitateur) {
        super(nom, nombreVersets * 10);
        this.numero = numero;
        this.nombreVersets = nombreVersets;
        this.recitateur = recitateur;
        this.favori = false;
        this.enPause = false;
    }

    @Override
    public void play() {
        enPause = false;
        System.out.println("Playing: " + titre);
    }

    @Override
    public void pause() {
        enPause = !enPause;
        System.out.println(enPause ? "Paused: " + titre : "Resumed: " + titre);
    }

    public void toggleFavori() {
        favori = !favori;
    }

    @Override
    public String toString() {
        String fav = favori ? " ❤" : "";
        return String.format("[%3d] %-25s | %4d versets | ⏱ %s | 👤 %-15s%s",
                numero, titre, nombreVersets, getDureeFormatee(), recitateur, fav);
    }

    public int getNumero()          { return numero; }
    public String getNom()          { return titre; }
    public int getNombreVersets()   { return nombreVersets; }
    public String getRecitateur()   { return recitateur; }
    public boolean isFavori()       { return favori; }
    public boolean isEnPause()      { return enPause; }
    public void setRecitateur(String r) { this.recitateur = r; }
    public void setFavori(boolean f)    { this.favori = f; }
}