package quran;

/**
 * Classe de lancement séparée — nécessaire quand module-info.java est absent.
 * C'est cette classe qu'il faut mettre comme "Main class" dans IntelliJ.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}