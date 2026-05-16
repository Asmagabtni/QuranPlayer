package quran;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.*;
import javafx.util.Duration;

public class AudioPlayer {

    public enum State { STOPPED, PLAYING, PAUSED }

    private final DoubleProperty progress    = new SimpleDoubleProperty(0);
    private final IntegerProperty elapsed    = new SimpleIntegerProperty(0);
    private final ObjectProperty<State> state = new SimpleObjectProperty<>(State.STOPPED);
    private final StringProperty timeLabel   = new SimpleStringProperty("00:00");

    private Timeline timeline;
    private int totalSeconds;
    private Runnable onFinished;

    public void load(Sourate s) {
        stop();
        totalSeconds = s.getDureeSecondes();
        progress.set(0);
        elapsed.set(0);
        timeLabel.set("00:00 / " + s.getDureeFormatee());
        state.set(State.STOPPED);
    }

    public void play() {
        if (state.get() == State.PLAYING) return;
        state.set(State.PLAYING);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            int cur = elapsed.get() + 1;
            if (cur >= totalSeconds) {
                elapsed.set(totalSeconds);
                progress.set(1.0);
                stop();
                if (onFinished != null) onFinished.run();
            } else {
                elapsed.set(cur);
                progress.set((double) cur / totalSeconds);
                int m = cur / 60, s = cur % 60;
                int tm = totalSeconds / 60, ts = totalSeconds % 60;
                timeLabel.set(String.format("%02d:%02d / %02d:%02d", m, s, tm, ts));
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void pause() {
        if (timeline != null) timeline.pause();
        state.set(State.PAUSED);
    }

    public void resume() {
        if (timeline != null) timeline.play();
        state.set(State.PLAYING);
    }

    public void stop() {
        if (timeline != null) { timeline.stop(); timeline = null; }
        state.set(State.STOPPED);
    }

    public void seekTo(double pct) {
        int sec = (int)(pct * totalSeconds);
        elapsed.set(sec);
        progress.set(pct);
        int m = sec / 60, s = sec % 60;
        int tm = totalSeconds / 60, ts = totalSeconds % 60;
        timeLabel.set(String.format("%02d:%02d / %02d:%02d", m, s, tm, ts));
    }

    public void setOnFinished(Runnable r) { this.onFinished = r; }

    public DoubleProperty progressProperty()       { return progress; }
    public ObjectProperty<State> stateProperty()   { return state; }
    public StringProperty timeLabelProperty()      { return timeLabel; }
    public State getState()                        { return state.get(); }
}