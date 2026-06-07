package tn.esprit.tools;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import java.net.URL;

public class LocationMapHelper {

    private static final double MAP_HEIGHT = 300.0;
    private static final double DEFAULT_LAT = 36.8065;
    private static final double DEFAULT_LNG = 10.1815;
    private static final String DEFAULT_LABEL = "Tunis, Tunisia";

    private final VBox hostBox;
    private final Label statusLabel;
    private final TextField targetField;

    private WebView webView;
    private WebEngine webEngine;
    private boolean mapReady;
    private boolean loadRequested;
    private boolean suppressTextSync;
    private String pendingQuery;
    private PendingMarker pendingMarker;

    public LocationMapHelper(VBox hostBox, Label statusLabel, TextField targetField) {
        this.hostBox = hostBox;
        this.statusLabel = statusLabel;
        this.targetField = targetField;
    }

    public void initialize() {
        if (hostBox == null || statusLabel == null || targetField == null) {
            return;
        }

        configureHost();
        configureWebView();

        targetField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!suppressTextSync) {
                geocode(newValue);
            }
        });

        statusLabel.setText("Map loading...");
        hostBox.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::loadMapPage);
            }
        });

        if (hostBox.getScene() != null) {
            Platform.runLater(this::loadMapPage);
        }
    }

    public void geocode(String query) {
        if (query == null || query.isBlank()) {
            return;
        }

        pendingQuery = query.trim();
        pendingMarker = null;
        statusLabel.setText(mapReady ? "Searching location..." : "Map loading...");

        if (!mapReady || webEngine == null) {
            return;
        }

        runScript("window.mapApi.geocode(" + jsString(pendingQuery) + ")");
    }

    public void setMarker(String label, double lat, double lng) {
        pendingMarker = new PendingMarker(label, lat, lng);
        pendingQuery = null;

        if (label != null && !label.isBlank()) {
            updateTargetField(label);
        }

        if (!mapReady || webEngine == null) {
            return;
        }

        setMarkerOnMap(pendingMarker);
    }

    public void refresh() {
        Platform.runLater(() -> {
            if (!loadRequested) {
                loadMapPage();
            }
            runScript("window.mapApi && window.mapApi.refresh && window.mapApi.refresh()");
        });
    }

    private void configureHost() {
        hostBox.getChildren().clear();
        hostBox.setMinHeight(MAP_HEIGHT);
        hostBox.setPrefHeight(MAP_HEIGHT);
        hostBox.setMaxHeight(MAP_HEIGHT);
        hostBox.setMaxWidth(Double.MAX_VALUE);
        hostBox.setFillWidth(true);
    }

    private void configureWebView() {
        webView = new WebView();
        webView.setContextMenuEnabled(false);
        webView.setMinHeight(MAP_HEIGHT);
        webView.setPrefHeight(MAP_HEIGHT);
        webView.setMaxHeight(MAP_HEIGHT);
        webView.setMaxWidth(Double.MAX_VALUE);
        webView.prefWidthProperty().bind(hostBox.widthProperty());

        webEngine = webView.getEngine();
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                mapReady = true;
                injectBridge();
                statusLabel.setText("Type an address or click on the map to set location.");
                flushPendingLocation();
            } else if (newState == Worker.State.FAILED || newState == Worker.State.CANCELLED) {
                mapReady = false;
                statusLabel.setText("Map unavailable.");
            }
        });

        hostBox.getChildren().add(webView);
        VBox.setVgrow(webView, Priority.NEVER);
    }

    private void loadMapPage() {
        if (loadRequested || webEngine == null || hostBox.getScene() == null) {
            return;
        }

        URL mapUrl = getClass().getResource("/viewsadmin/map/location-picker.html");
        if (mapUrl == null) {
            statusLabel.setText("Map unavailable.");
            return;
        }

        loadRequested = true;
        webEngine.load(mapUrl.toExternalForm());
    }

    private void injectBridge() {
        if (webEngine == null) {
            return;
        }

        try {
            JSObject window = (JSObject) webEngine.executeScript("window");
            window.setMember("javaBridge", new MapBridge());
            runScript("window.mapApi && window.mapApi.refresh && window.mapApi.refresh()");
        } catch (Exception ignored) {
            statusLabel.setText("Map initialized without location sync.");
        }
    }

    private void flushPendingLocation() {
        if (pendingMarker != null) {
            setMarkerOnMap(pendingMarker);
            return;
        }

        if (pendingQuery != null && !pendingQuery.isBlank()) {
            runScript("window.mapApi.geocode(" + jsString(pendingQuery) + ")");
            return;
        }

        String initialValue = targetField.getText();
        if (initialValue != null && !initialValue.isBlank()) {
            geocode(initialValue);
        } else {
            setMarker(DEFAULT_LABEL, DEFAULT_LAT, DEFAULT_LNG);
        }
    }

    private void setMarkerOnMap(PendingMarker marker) {
        if (marker == null || webEngine == null) {
            return;
        }

        runScript("window.mapApi.setMarker("
                + jsString(marker.label()) + ", "
                + marker.lat() + ", "
                + marker.lng() + ")");
    }

    private void updateTargetField(String label) {
        Platform.runLater(() -> {
            suppressTextSync = true;
            targetField.setText(label);
            suppressTextSync = false;
        });
    }

    private void runScript(String script) {
        if (!mapReady || webEngine == null || script == null || script.isBlank()) {
            return;
        }

        try {
            webEngine.executeScript(script);
        } catch (Exception ignored) {
            statusLabel.setText("Map unavailable.");
        }
    }

    private String jsString(String value) {
        if (value == null) {
            return "''";
        }

        return "'" + value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", " ")
                .replace("\n", " ")
                + "'";
    }

    public final class MapBridge {
        public void onLocationSelected(String label, double lat, double lng) {
            Platform.runLater(() -> {
                if (label != null && !label.isBlank()) {
                    suppressTextSync = true;
                    targetField.setText(label);
                    suppressTextSync = false;
                }
                statusLabel.setText("Location selected.");
            });
        }

        public void onLocationNotFound() {
            Platform.runLater(() -> statusLabel.setText("Location not found"));
        }
    }

    private record PendingMarker(String label, double lat, double lng) {
    }
}
