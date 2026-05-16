package quran;

import javafx.beans.property.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class AudioPlayer {

    public enum State { STOPPED, PLAYING, PAUSED }

    private final DoubleProperty progress    = new SimpleDoubleProperty(0);
    private final ObjectProperty<State> state = new SimpleObjectProperty<>(State.STOPPED);
    private final StringProperty timeLabel   = new SimpleStringProperty("00:00 / 00:00");

    private MediaPlayer mediaPlayer;
    private Runnable onFinished;

    public void load(Sourate s) {
        stop();
        
        // URL de streaming pour la sourate (Al-Afasy)
        String url = String.format("https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/%d.mp3", s.getNumero());
        
        try {
            Media media = new Media(url);
            mediaPlayer = new MediaPlayer(media);
            
            mediaPlayer.currentTimeProperty().addListener((o, ov, nv) -> updateProgress(nv));
            
            mediaPlayer.setOnEndOfMedia(() -> {
                state.set(State.STOPPED);
                if (onFinished != null) onFinished.run();
            });

            mediaPlayer.setOnReady(() -> {
                updateProgress(Duration.ZERO);
            });

            state.set(State.STOPPED);
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'audio: " + e.getMessage());
        }
    }

    private void updateProgress(Duration current) {
        if (mediaPlayer == null || mediaPlayer.getMedia() == null) return;
        
        Duration total = mediaPlayer.getTotalDuration();
        if (total == null || total.isUnknown()) {
            timeLabel.set(formatTime(current) + " / --:--");
            progress.set(0);
            return;
        }

        double pct = current.toMillis() / total.toMillis();
        progress.set(pct);
        timeLabel.set(formatTime(current) + " / " + formatTime(total));
    }

    private String formatTime(Duration d) {
        int totalSeconds = (int) d.toSeconds();
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    public void play() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            state.set(State.PLAYING);
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            state.set(State.PAUSED);
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            state.set(State.PLAYING);
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        state.set(State.STOPPED);
        progress.set(0);
        timeLabel.set("00:00 / 00:00");
    }

    public void seekTo(double pct) {
        if (mediaPlayer != null && mediaPlayer.getTotalDuration() != null) {
            Duration total = mediaPlayer.getTotalDuration();
            if (!total.isUnknown()) {
                mediaPlayer.seek(total.multiply(pct));
            }
        }
    }

    public void setOnFinished(Runnable r) { this.onFinished = r; }

    public DoubleProperty progressProperty()       { return progress; }
    public ObjectProperty<State> stateProperty()   { return state; }
    public StringProperty timeLabelProperty()      { return timeLabel; }
    public State getState()                        { return state.get(); }
}