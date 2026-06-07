package tn.esprit.tools;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

public final class AppWindow {

    public static final double DEFAULT_WIDTH = 1280;
    public static final double DEFAULT_HEIGHT = 800;
    private static final double MIN_WIDTH = 900;
    private static final double MIN_HEIGHT = 620;

    private static Stage primaryStage;

    private AppWindow() {
    }

    public static Scene createScene(Parent root) {
        Rectangle2D bounds = getVisualBounds();
        return new Scene(root, bounds.getWidth(), bounds.getHeight());
    }

    public static void registerPrimaryStage(Stage stage) {
        if (stage != null) {
            primaryStage = stage;
        }
    }

    public static Stage resolveStage(javafx.scene.Node source) {
        if (source != null && source.getScene() != null && source.getScene().getWindow() instanceof Stage stage) {
            registerPrimaryStage(stage);
            return stage;
        }
        return primaryStage;
    }

    public static void applyDefaultSize(Stage stage) {
        if (stage == null) {
            return;
        }

        Rectangle2D bounds = getVisualBounds();
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setWidth(bounds.getWidth());
        stage.setHeight(bounds.getHeight());
        stage.setMinWidth(Math.min(MIN_WIDTH, bounds.getWidth()));
        stage.setMinHeight(Math.min(MIN_HEIGHT, bounds.getHeight()));
    }

    public static void show(Stage stage, Scene scene, String title, boolean centerOnScreen) {
        if (scene == null) {
            return;
        }

        if (stage == null) {
            stage = primaryStage;
        }
        if (stage == null) {
            return;
        }

        registerPrimaryStage(stage);
        boolean needsInitialSizing = !stage.isShowing() || stage.getScene() == null;
        stage.setScene(scene);
        if (needsInitialSizing) {
            applyDefaultSize(stage);
        }
        if (title != null && !title.isBlank()) {
            stage.setTitle(title);
        }
        if (centerOnScreen) {
            stage.centerOnScreen();
        }
        stage.show();
    }

    private static Rectangle2D getVisualBounds() {
        return Screen.getPrimary().getVisualBounds();
    }
}
