package quran;

public abstract class Audio {
    protected String titre;
    protected int dureeSecondes;

    public Audio(String titre, int dureeSecondes) {
        this.titre = titre;
        this.dureeSecondes = dureeSecondes;
    }

    public abstract void play();
    public abstract void pause();

    public String getTitre() { return titre; }
    public int getDureeSecondes() { return dureeSecondes; }

    public String getDureeFormatee() {
        int min = dureeSecondes / 60;
        int sec = dureeSecondes % 60;
        return String.format("%02d:%02d", min, sec);
    }
}
