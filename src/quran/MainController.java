package quran;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;

import javafx.scene.Scene;
import java.net.URL;
import java.util.*;

public class MainController implements Initializable {

    // ── Sidebar navigation ──────────────────────────────────────────
    @FXML private Button btnLibrary, btnPlaylist, btnFavorites, btnSearch, btnSettings;

    // ── Library pane ─────────────────────────────────────────────────
    @FXML private Pane libraryPane;
    @FXML private TableView<Sourate> tableView;
    @FXML private TableColumn<Sourate, Integer> colNumero;
    @FXML private TableColumn<Sourate, String>  colNom, colRecitateur, colDuree;
    @FXML private TableColumn<Sourate, Integer> colVersets;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> recitFilterBox;
    @FXML private Label lblTotalSourates;

    // ── Playlist pane ────────────────────────────────────────────────
    @FXML private Pane playlistPane;
    @FXML private ListView<Sourate> playlistView;
    @FXML private Button btnShuffleToggle, btnClearPlaylist;
    @FXML private Label lblPlaylistCount;

    // ── Favorites pane ───────────────────────────────────────────────
    @FXML private Pane favoritesPane;
    @FXML private ListView<Sourate> favoritesView;
    @FXML private Label lblFavCount;

    // ── Search pane ──────────────────────────────────────────────────
    @FXML private Pane searchPane;
    @FXML private TextField searchPaneField;
    @FXML private ListView<Sourate> searchResults;
    @FXML private Label lblSearchCount;

    // ── Settings pane ────────────────────────────────────────────────
    @FXML private Pane settingsPane;
    @FXML private ComboBox<String> defaultRecitBox;
    @FXML private ToggleButton darkModeToggle;

    // ── Player bar ───────────────────────────────────────────────────
    @FXML private Label lblCurrentSourate, lblCurrentRecit, lblCurrentVersets;
    @FXML private Label lblTimeLabel;
    @FXML private Slider progressSlider;
    @FXML private ProgressBar progressBar;
    @FXML private Button btnPrev, btnPlayPause, btnNext, btnFavToggle;
    @FXML private Circle statusDot;
    @FXML private Label lblStatus;

    // ── Now-playing panel ────────────────────────────────────────────
    @FXML private VBox nowPlayingPanel;
    @FXML private Label npSourate, npRecit, npVersets, npDuree, npNumero;
    @FXML private Arc progressArc;
    @FXML private Label arcPercent;

    // ── Stats bar ────────────────────────────────────────────────────
    @FXML private Label statLib, statPlaylist, statFavs, statRecit;

    // ── Internal state ───────────────────────────────────────────────
    private final LecteurQuran lecteur = new LecteurQuran();
    private final AudioPlayer  player  = new AudioPlayer();
    private ObservableList<Sourate> allSourates;
    private ObservableList<Sourate> playlistItems;
    private ObservableList<Sourate> favItems;
    private boolean isDark = false;

    // ════════════════════════════════════════════════════════════════
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        allSourates   = FXCollections.observableArrayList(lecteur.getBibliotheque().values());
        playlistItems = FXCollections.observableArrayList();
        favItems      = FXCollections.observableArrayList();

        setupTable();
        setupPlaylistView();
        setupFavoritesView();
        setupSearchPane();
        setupSettingsPane();
        setupPlayerBar();
        setupNowPlaying();
        updateStats();
        showPane(libraryPane, btnLibrary);
    }

    // ── TABLE SETUP ─────────────────────────────────────────────────
    private void setupTable() {
        colNumero.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getNumero()).asObject());
        colNom.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNom()));
        colVersets.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getNombreVersets()).asObject());
        colRecitateur.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getRecitateur()));
        colDuree.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getDureeFormatee()));

        colNom.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                Sourate s = getTableRow().getItem();
                setText(item);
                if (s != null && s.isFavori())
                    setStyle("-fx-text-fill: #C8A96E; -fx-font-weight: bold;");
                else
                    setStyle("");
            }
        });

        tableView.setItems(allSourates);
        tableView.setRowFactory(tv -> {
            TableRow<Sourate> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty())
                    playSourate(row.getItem());
            });
            return row;
        });
        tableView.setPlaceholder(new Label("Aucune sourate trouvée"));

        lblTotalSourates.setText(allSourates.size() + " sourates");

        Set<String> recits = new LinkedHashSet<>();
        recits.add("Tous");
        allSourates.forEach(s -> recits.add(s.getRecitateur()));
        recitFilterBox.setItems(FXCollections.observableArrayList(recits));
        recitFilterBox.setValue("Tous");
        recitFilterBox.setOnAction(e -> filterTable());

        searchField.textProperty().addListener((o, ov, nv) -> filterTable());
    }

    private void filterTable() {
        String mot   = searchField.getText().toLowerCase().trim();
        String recit = recitFilterBox.getValue();
        ObservableList<Sourate> filtered = FXCollections.observableArrayList();
        for (Sourate s : lecteur.getBibliotheque().values()) {
            boolean matchNom   = mot.isEmpty() || s.getNom().toLowerCase().contains(mot);
            boolean matchRecit = "Tous".equals(recit) || s.getRecitateur().equals(recit);
            if (matchNom && matchRecit) filtered.add(s);
        }
        tableView.setItems(filtered);
        lblTotalSourates.setText(filtered.size() + " sourates");
    }

    // ── PLAYLIST ────────────────────────────────────────────────────
    private void setupPlaylistView() {
        playlistView.setItems(playlistItems);
        playlistView.setCellFactory(lv -> new SourateCell(false));
        playlistView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Sourate s = playlistView.getSelectionModel().getSelectedItem();
                if (s != null) playSourate(s);
            }
        });
        lblPlaylistCount.setText("0 sourate(s)");
    }

    @FXML private void onAddToPlaylist() {
        Sourate s = tableView.getSelectionModel().getSelectedItem();
        if (s == null) { showInfo("Sélectionnez une sourate dans la bibliothèque."); return; }
        if (!playlistItems.contains(s)) {
            playlistItems.add(s);
            lecteur.getPlaylist().ajouter(s);
            lblPlaylistCount.setText(playlistItems.size() + " sourate(s)");
            updateStats();
            showInfo("« " + s.getNom() + " » ajoutée à la playlist.");
        } else {
            showInfo("« " + s.getNom() + " » est déjà dans la playlist.");
        }
    }

    @FXML private void onRemoveFromPlaylist() {
        Sourate s = playlistView.getSelectionModel().getSelectedItem();
        if (s == null) return;
        playlistItems.remove(s);
        lecteur.getPlaylist().supprimer(s.getNumero());
        lblPlaylistCount.setText(playlistItems.size() + " sourate(s)");
        updateStats();
    }

    @FXML private void onShuffleToggle() {
        lecteur.getPlaylist().toggleShuffle();
        boolean on = lecteur.getPlaylist().isModeShuffle();
        btnShuffleToggle.setText(on ? "🔀 Shuffle ON" : "🔁 Séquentiel");
        btnShuffleToggle.setStyle(on
                ? "-fx-background-color: #C8A96E; -fx-text-fill: #1a1a2e;"
                : "");
    }

    @FXML private void onClearPlaylist() {
        playlistItems.clear();
        lecteur.getPlaylist().vider();
        lblPlaylistCount.setText("0 sourate(s)");
        updateStats();
    }

    // ── FAVORITES ───────────────────────────────────────────────────
    private void setupFavoritesView() {
        favoritesView.setItems(favItems);
        favoritesView.setCellFactory(lv -> new SourateCell(true));
        favoritesView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Sourate s = favoritesView.getSelectionModel().getSelectedItem();
                if (s != null) playSourate(s);
            }
        });
    }

    private void refreshFavorites() {
        favItems.setAll(lecteur.getFavoris());
        lblFavCount.setText(favItems.size() + " favori(s)");
        updateStats();
    }

    // ── SEARCH PANE ─────────────────────────────────────────────────
    private void setupSearchPane() {
        searchResults.setCellFactory(lv -> new SourateCell(false));
        searchResults.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Sourate s = searchResults.getSelectionModel().getSelectedItem();
                if (s != null) playSourate(s);
            }
        });
        searchPaneField.textProperty().addListener((o, ov, nv) -> {
            List<Sourate> res = lecteur.rechercherParNom(nv.trim());
            searchResults.setItems(FXCollections.observableArrayList(res));
            lblSearchCount.setText(res.size() + " résultat(s)");
        });
    }

    // ── SETTINGS ────────────────────────────────────────────────────
    private void setupSettingsPane() {
        defaultRecitBox.setItems(FXCollections.observableArrayList(
                "Mishary Rashid", "Abdul Basit", "Maher Al-Muaiqly", "Saad Al-Ghamdi"));
        defaultRecitBox.setValue("Mishary Rashid");
    }

    @FXML private void onApplyRecit() {
        String r = defaultRecitBox.getValue();
        if (r == null) return;
        for (Sourate s : allSourates) s.setRecitateur(r);
        tableView.refresh();
        statRecit.setText(r);
        showInfo("Récitateur changé pour toutes les sourates : " + r);
    }

    @FXML private void onToggleDark() {
        isDark = !isDark;
        if (darkModeToggle != null)
            darkModeToggle.setText(isDark ? "Mode clair" : "Mode sombre");
        
        Scene scene = libraryPane.getScene();
        if (scene != null) {
            if (isDark) {
                scene.getRoot().getStyleClass().remove("light-mode");
            } else {
                scene.getRoot().getStyleClass().add("light-mode");
            }
        }
        showInfo(isDark ? "Mode sombre activé." : "Mode clair activé.");
    }

    // ── PLAYER BAR ──────────────────────────────────────────────────
    private void setupPlayerBar() {
        lblCurrentSourate.setText("Sélectionnez une sourate");
        lblCurrentRecit.setText("—");
        lblCurrentVersets.setText("—");
        lblTimeLabel.textProperty().bind(player.timeLabelProperty());

        progressSlider.valueProperty().addListener((o, ov, nv) -> {
            if (progressSlider.isValueChanging())
                player.seekTo(nv.doubleValue() / 100.0);
        });

        player.progressProperty().addListener((o, ov, nv) -> {
            double pct = nv.doubleValue() * 100;
            if (!progressSlider.isValueChanging())
                progressSlider.setValue(pct);
            progressBar.setProgress(nv.doubleValue());
            if (progressArc != null) {
                progressArc.setLength(-nv.doubleValue() * 360);
                if (arcPercent != null)
                    arcPercent.setText((int)(nv.doubleValue() * 100) + "%");
            }
        });

        player.stateProperty().addListener((o, ov, nv) -> {
            switch (nv) {
                case PLAYING -> {
                    btnPlayPause.setText("⏸");
                    if (statusDot != null) statusDot.setFill(Color.web("#4CAF50"));
                    if (lblStatus != null) lblStatus.setText("En lecture");
                }
                case PAUSED -> {
                    btnPlayPause.setText("▶");
                    if (statusDot != null) statusDot.setFill(Color.web("#FFC107"));
                    if (lblStatus != null) lblStatus.setText("En pause");
                }
                case STOPPED -> {
                    btnPlayPause.setText("▶");
                    if (statusDot != null) statusDot.setFill(Color.web("#9E9E9E"));
                    if (lblStatus != null) lblStatus.setText("Arrêté");
                }
            }
        });

        player.setOnFinished(() -> Platform.runLater(() -> {
            if (!lecteur.getPlaylist().isEmpty()) {
                Sourate next = lecteur.getPlaylist().suivante();
                if (next != null) playSourate(next);
            }
        }));
    }

    private void setupNowPlaying() {
        if (npSourate != null) npSourate.setText("—");
        if (npRecit   != null) npRecit.setText("—");
        if (npVersets != null) npVersets.setText("—");
        if (npDuree   != null) npDuree.setText("—");
        if (npNumero  != null) npNumero.setText("—");
    }

    // ── PLAY ────────────────────────────────────────────────────────
    private void playSourate(Sourate s) {
        lecteur.setSourateCourante(s);
        player.load(s);
        player.play();
        s.play();
        updatePlayerUI(s);
        animateNowPlaying(s);
    }

    private void updatePlayerUI(Sourate s) {
        lblCurrentSourate.setText("Sourate " + s.getNumero() + " — " + s.getNom());
        lblCurrentRecit.setText(s.getRecitateur());
        lblCurrentVersets.setText(s.getNombreVersets() + " versets");
        btnFavToggle.setText(s.isFavori() ? "❤" : "🤍");
    }

    private void animateNowPlaying(Sourate s) {
        if (npSourate == null) return;
        npSourate.setText(s.getNom());
        npRecit.setText(s.getRecitateur());
        npVersets.setText(s.getNombreVersets() + " versets");
        npDuree.setText(s.getDureeFormatee());
        npNumero.setText("Sourate n° " + s.getNumero());
        FadeTransition ft = new FadeTransition(Duration.millis(400), nowPlayingPanel);
        ft.setFromValue(0.4);
        ft.setToValue(1.0);
        ft.play();
    }

    @FXML private void onPlayPause() {
        Sourate cur = lecteur.getSourateCourante();
        if (cur == null) {
            if (!allSourates.isEmpty()) playSourate(allSourates.get(0));
            return;
        }
        switch (player.getState()) {
            case PLAYING -> { player.pause(); cur.pause(); }
            case PAUSED  -> player.resume();
            case STOPPED -> playSourate(cur);
        }
    }

    @FXML private void onNext() {
        if (lecteur.getPlaylist().isEmpty()) {
            int idx = allSourates.indexOf(lecteur.getSourateCourante());
            if (idx >= 0 && idx < allSourates.size() - 1)
                playSourate(allSourates.get(idx + 1));
        } else {
            Sourate s = lecteur.getPlaylist().suivante();
            if (s != null) playSourate(s);
        }
    }

    @FXML private void onPrev() {
        if (lecteur.getPlaylist().isEmpty()) {
            int idx = allSourates.indexOf(lecteur.getSourateCourante());
            if (idx > 0) playSourate(allSourates.get(idx - 1));
        } else {
            Sourate s = lecteur.getPlaylist().precedente();
            if (s != null) playSourate(s);
        }
    }

    @FXML private void onFavToggle() {
        Sourate cur = lecteur.getSourateCourante();
        if (cur == null) { showInfo("Aucune sourate en cours."); return; }
        cur.toggleFavori();
        btnFavToggle.setText(cur.isFavori() ? "❤" : "🤍");
        tableView.refresh();
        refreshFavorites();
        showInfo(cur.isFavori()
                ? "« " + cur.getNom() + " » ajoutée aux favoris."
                : "« " + cur.getNom() + " » retirée des favoris.");
    }

    @FXML private void onPlaySelected() {
        Sourate s = tableView.getSelectionModel().getSelectedItem();
        if (s != null) playSourate(s);
        else showInfo("Sélectionnez une sourate.");
    }

    @FXML private void onFavSelected() {
        Sourate s = tableView.getSelectionModel().getSelectedItem();
        if (s == null) { showInfo("Sélectionnez une sourate."); return; }
        s.toggleFavori();
        tableView.refresh();
        refreshFavorites();
    }

    // ── NAVIGATION ──────────────────────────────────────────────────
    @FXML private void onNavLibrary()   { showPane(libraryPane,   btnLibrary); }
    @FXML private void onNavPlaylist()  { showPane(playlistPane,  btnPlaylist);  refreshPlaylistUI(); }
    @FXML private void onNavFavorites() { showPane(favoritesPane, btnFavorites); refreshFavorites(); }
    @FXML private void onNavSearch()    { showPane(searchPane,    btnSearch); }
    @FXML private void onNavSettings()  { showPane(settingsPane,  btnSettings); }

    private void showPane(Pane pane, Button navBtn) {
        libraryPane.setVisible(false);
        playlistPane.setVisible(false);
        favoritesPane.setVisible(false);
        searchPane.setVisible(false);
        settingsPane.setVisible(false);
        pane.setVisible(true);

        for (Button b : new Button[]{btnLibrary, btnPlaylist, btnFavorites, btnSearch, btnSettings})
            b.getStyleClass().remove("nav-active");
        navBtn.getStyleClass().add("nav-active");

        FadeTransition ft = new FadeTransition(Duration.millis(200), pane);
        ft.setFromValue(0.6);
        ft.setToValue(1.0);
        ft.play();
    }

    private void refreshPlaylistUI() {
        playlistItems.setAll(lecteur.getPlaylist().getSourates());
        lblPlaylistCount.setText(playlistItems.size() + " sourate(s)");
    }

    // ── STATS ────────────────────────────────────────────────────────
    private void updateStats() {
        statLib.setText(String.valueOf(lecteur.getBibliotheque().size()));
        statPlaylist.setText(String.valueOf(lecteur.getPlaylist().size()));
        statFavs.setText(String.valueOf(lecteur.getFavoris().size()));
        statRecit.setText(defaultRecitBox != null && defaultRecitBox.getValue() != null
                ? defaultRecitBox.getValue() : "Mishary Rashid");
    }

    // ── HELPERS ─────────────────────────────────────────────────────
    private void showInfo(String msg) {
        if (lblStatus == null) return;
        lblStatus.setText(msg);
        PauseTransition pt = new PauseTransition(Duration.seconds(3));
        pt.setOnFinished(e -> {
            AudioPlayer.State st = player.getState();
            lblStatus.setText(
                    st == AudioPlayer.State.PLAYING ? "En lecture" :
                            st == AudioPlayer.State.PAUSED  ? "En pause"  : "Arrêté");
        });
        pt.play();
    }

    // ── INNER CELL ───────────────────────────────────────────────────
    private class SourateCell extends ListCell<Sourate> {
        private final boolean showRemove;
        SourateCell(boolean showRemove) { this.showRemove = showRemove; }

        @Override protected void updateItem(Sourate s, boolean empty) {
            super.updateItem(s, empty);
            if (empty || s == null) { setGraphic(null); return; }

            HBox box = new HBox(10);
            box.setStyle("-fx-alignment: center-left; -fx-padding: 6 8 6 8;");

            Label numLbl = new Label(String.format("%3d", s.getNumero()));
            numLbl.setStyle("-fx-text-fill: #C8A96E; -fx-font-weight: bold; -fx-min-width: 36;");

            Label nomLbl = new Label(s.getNom());
            nomLbl.setStyle("-fx-font-weight: bold; -fx-min-width: 140;");

            Label recLbl = new Label(s.getRecitateur());
            recLbl.setStyle("-fx-text-fill: #888; -fx-font-size: 12;");

            Label durLbl = new Label(s.getDureeFormatee());
            durLbl.setStyle("-fx-text-fill: #aaa; -fx-font-size: 11; -fx-min-width: 60;");

            Label favLbl = new Label(s.isFavori() ? "❤" : "");
            favLbl.setStyle("-fx-text-fill: #C8A96E;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            box.getChildren().addAll(numLbl, nomLbl, recLbl, spacer, durLbl, favLbl);

            if (showRemove) {
                Button del = new Button("✕");
                del.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-cursor: hand;");
                del.setOnAction(e -> {
                    favItems.remove(s);
                    s.setFavori(false);
                    tableView.refresh();
                    lblFavCount.setText(favItems.size() + " favori(s)");
                    updateStats();
                });
                box.getChildren().add(del);
            }
            setGraphic(box);
        }
    }
}
