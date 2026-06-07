package tn.esprit.controllers;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import tn.esprit.controllers.front.SkilloraNavbarController;
import tn.esprit.entities.User;
import tn.esprit.entities.Event;
import tn.esprit.entities.Reservation;
import tn.esprit.entities.Salle;
import tn.esprit.entities.SiteReservationFormData;
import tn.esprit.services.ReservationService;
import tn.esprit.services.SiteReservationFormService;
import tn.esprit.services.TwilioSmsService;
import tn.esprit.services.VoiceRecognitionService;
import tn.esprit.tools.AppIcons;
import tn.esprit.tools.AppNavigator;
import tn.esprit.tools.AppWindow;
import tn.esprit.tools.AuthSession;
import tn.esprit.tools.BotpressSupportWidget;
import tn.esprit.tools.CameraReservationDialog;
import tn.esprit.tools.CameraReservationField;
import tn.esprit.tools.TesseractCliTextRecognizer;
import tn.esprit.tools.ThemeIcon;
import tn.esprit.tools.ThemeManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javafx.util.Duration;

public class SiteReservationFormController {

    @FXML
    private Button themeToggleButton;
    @FXML
    private TextField eventField;
    @FXML
    private TextField salleField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField phoneField;
    @FXML
    private Label firstNameErrorLabel;
    @FXML
    private Label lastNameErrorLabel;
    @FXML
    private Label phoneErrorLabel;
    @FXML
    private TextField seatsField;
    @FXML
    private Label maxSeatsHelperLabel;
    @FXML
    private TextField addressField;
    @FXML
    private Label addressHelperLabel;
    @FXML
    private TextField reservationDateField;
    @FXML
    private Label reservationDateHelperLabel;
    @FXML
    private StackPane mapPreviewPane;
    @FXML
    private WebView mapWebView;
    @FXML
    private Label pageTitleLabel;
    @FXML
    private Label pageSubtitleLabel;
    @FXML
    private Label successFlashLabel;
    @FXML
    private MenuButton userMenu;
    @FXML
    private MenuItem menuProfile;
    @FXML
    private MenuItem menuSettings;
    @FXML
    private SkilloraNavbarController navbarController;
    @FXML
    private Label reservationVoiceStatusLabel;
    @FXML
    private Button reservationVoiceButton;
    @FXML
    private Button reservationStopVoiceButton;
    @FXML
    private Button cameraReservationButton;
    @FXML
    private FlowPane cameraPendingValuesPane;
    @FXML
    private Label cameraHelperLabel;
    @FXML
    private ImageView verificationReferenceImageView;
    @FXML
    private ImageView verificationChallengeImageView;
    @FXML
    private Label verificationStatusDot;
    @FXML
    private Label verificationStatusLabel;
    @FXML
    private Button submitReservationButton;

    private final SiteReservationFormService formService = new SiteReservationFormService();
    private final ReservationService reservationService = new ReservationService();
    private final TwilioSmsService twilioSmsService = new TwilioSmsService();
    private final VoiceRecognitionService voiceRecognitionService = new VoiceRecognitionService();
    private final HttpClient mapHttpClient = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(8))
            .build();

    private Event event;
    private Salle salle;
    private List<Integer> selectedSeats;
    private Integer eventId;
    private Integer salleId;
    private WebEngine mapWebEngine;
    private String pendingAddress;
    private long mapLookupGeneration;
    private boolean mapPageReady;
    private CompletableFuture<String> activeVoiceFill;
    private long voiceFillGeneration;
    private int activeVoiceStepIndex;
    private volatile boolean voiceFillStopRequested;
    private volatile Process activeVoiceSpeechProcess;
    private volatile Object activeVoiceSpeechVoice;
    private final PauseTransition successFlashTimer = new PauseTransition(Duration.seconds(1.8));
    private final EnumMap<CameraReservationField, String> cameraPendingValues = new EnumMap<>(CameraReservationField.class);
    private boolean accountVerified;
    private int verificationTargetRotation;
    private int verificationChallengeRotation;

    @FXML
    public void initialize() {
        configureHeaderControls();
        configureNavbar();
        pageTitleLabel.setText("Reservation");
        pageSubtitleLabel.setText("Reserve your seat for an event.");
        configureMapPreview();
        initializeValidation();
        initializeImageVerification();
        refreshCameraPendingValues();
        syncSubmitReservationState();
        BotpressSupportWidget.installForFrontendPage(pageTitleLabel);
    }

    public void setData(Event event, Salle salle, List<Integer> selectedSeats) {
        this.event = event;
        this.salle = salle;

        SiteReservationFormData data = formService.buildFormData(event, salle, selectedSeats);
        this.selectedSeats = data.getSelectedSeats();
        this.eventId = data.getEventId();
        this.salleId = data.getSalleId();

        eventField.setText(data.getEventTitle());
        salleField.setText(data.getSalleName());
        seatsField.setText(data.getSeatsDisplay());
        addressField.setText(data.getAddress());
        reservationDateField.setText(formService.formatDate(data.getReservationDate()));
        maxSeatsHelperLabel.setText(formService.buildMaxSeatsHelper(data.getMaxSeats()));
        addressHelperLabel.setText(formService.buildAddressHelper());
        reservationDateHelperLabel.setText(formService.buildDateHelper());

        pendingAddress = data.getAddress();
        pushAddressToMap();
    }

    @FXML
    private void onToggleTheme() {
        if (eventField.getScene() != null) {
            ThemeManager.toggleTheme(eventField.getScene());
            configureHeaderControls();
        }
    }

    @FXML
    private void onShowHome() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontHome(navigationSource());
    }

    @FXML
    private void onShowCourses() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontBrowseCourses(navigationSource());
    }

    @FXML
    private void onShowEvents() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontEvents(navigationSource());
    }

    @FXML
    private void onShowForum() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontForum(navigationSource());
    }

    @FXML
    private void onShowAssessment() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontAssessment(navigationSource());
    }

    @FXML
    private void onShowProfile() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontProfile(navigationSource());
    }

    @FXML
    private void onShowSettings() {
        cancelReservationVoiceFill();
        AppNavigator.showFrontSettings(navigationSource());
    }

    @FXML
    private void onLogout() {
        cancelReservationVoiceFill();
        AppNavigator.showLogin(navigationSource());
    }

    @FXML
    private void onCancel() {
        cancelReservationVoiceFill();
        goBackToSalleDetails();
    }

    @FXML
    private void startReservationVoiceFill() {
        if (activeVoiceFill != null && !activeVoiceFill.isDone()) {
            setReservationVoiceStatus("Voice capture is already running.", false);
            return;
        }

        setReservationVoiceControlsListening(true);
        activeVoiceStepIndex = 0;
        voiceFillStopRequested = false;
        refreshCameraPendingValues();
        long requestId = ++voiceFillGeneration;
        startReservationVoiceStep(requestId, activeVoiceStepIndex);
    }

    @FXML
    private void stopReservationVoiceFill() {
        cancelReservationVoiceFill();
        setReservationVoiceStatus("Voice fill stopped.", false);
    }

    private void startReservationVoiceStep(long requestId, int stepIndex) {
        if (requestId != voiceFillGeneration) {
            return;
        }
        if (stepIndex >= RESERVATION_VOICE_STEPS.size()) {
            activeVoiceFill = null;
            setReservationVoiceControlsListening(false);
            clearValidationState();
            refreshCameraPendingValues();
            setReservationVoiceStatus("Completed", false);
            showSuccessFlash("Reservation form filled by voice.", false);
            return;
        }

        ReservationVoiceStep step = RESERVATION_VOICE_STEPS.get(stepIndex);
        activeVoiceStepIndex = stepIndex;
        setReservationVoiceStatus(step.listeningStatus(), false);
        activeVoiceFill = CompletableFuture.supplyAsync(() -> {
            speakReservationVoicePrompt(step.prompt());
            if (voiceFillStopRequested || requestId != voiceFillGeneration) {
                throw new VoiceFillStoppedException();
            }
            return voiceRecognitionService.recognizeReservationVoiceFill().join();
        });
        activeVoiceFill.whenComplete((recognizedText, error) -> Platform.runLater(() -> {
            if (requestId != voiceFillGeneration) {
                return;
            }
            if (error != null) {
                if (isVoiceFillStopped(error)) {
                    activeVoiceFill = null;
                    setReservationVoiceControlsListening(false);
                    return;
                }
                if (shouldRetryVoiceStep(error)) {
                    setReservationVoiceStatus("No voice detected. " + step.listeningStatus(), false);
                    PauseTransition retryDelay = new PauseTransition(Duration.millis(650));
                    retryDelay.setOnFinished(event -> startReservationVoiceStep(requestId, stepIndex));
                    retryDelay.playFromStart();
                    return;
                }
                activeVoiceFill = null;
                setReservationVoiceControlsListening(false);
                setReservationVoiceStatus("Voice fill failed: " + getVoiceErrorMessage(error), true);
                return;
            }

            String normalizedValue = step.normalize(recognizedText);
            if (normalizedValue.isBlank()) {
                setReservationVoiceStatus("I did not catch that. " + step.listeningStatus(), false);
                PauseTransition retryDelay = new PauseTransition(Duration.millis(650));
                retryDelay.setOnFinished(event -> startReservationVoiceStep(requestId, stepIndex));
                retryDelay.playFromStart();
                return;
            }

            step.apply(normalizedValue);
            refreshCameraPendingValues();
            setReservationVoiceStatus(step.fieldLabel() + " captured.", false);
            PauseTransition nextStepDelay = new PauseTransition(Duration.millis(500));
            nextStepDelay.setOnFinished(event -> startReservationVoiceStep(requestId, stepIndex + 1));
            nextStepDelay.playFromStart();
        }));
    }

    @FXML
    private void onOpenCameraReservation() {
        try {
            EnumMap<CameraReservationField, String> initialValues = new EnumMap<>(CameraReservationField.class);
            putIfNotBlank(initialValues, CameraReservationField.PRENOM, firstNameField.getText());
            putIfNotBlank(initialValues, CameraReservationField.NOM, lastNameField.getText());
            putIfNotBlank(initialValues, CameraReservationField.TELEPHONE, phoneField.getText());
            initialValues.putAll(cameraPendingValues);

            CameraReservationDialog.showAndWait(
                    eventField.getScene() == null ? null : eventField.getScene().getWindow(),
                    eventField.getScene(),
                    initialValues,
                    new TesseractCliTextRecognizer()
            ).ifPresent(this::applyCameraReservationValues);
        } catch (Exception exception) {
            setReservationVoiceStatus("Camera reservation failed: " + safeMessage(exception), true);
        }
    }

    @FXML
    private void rotateVerificationLeft() {
        rotateVerificationChallenge(-90);
    }

    @FXML
    private void rotateVerificationRight() {
        rotateVerificationChallenge(90);
    }

    @FXML
    private void onSubmitReservation() {
        try {
            clearValidationState();
            if (!accountVerified) {
                setVerificationStatus("Match the verification image before submitting the reservation.", VerificationState.ERROR);
                syncSubmitReservationState();
                return;
            }
            Reservation reservation = buildReservationPayload();
            reservationService.add(reservation);
            sendReservationSmsAfterSave(reservation);
        } catch (ValidationException e) {
        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation");
            alert.setHeaderText("Donnees invalides");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Reservation");
            alert.setHeaderText("Echec enregistrement");
            alert.setContentText(e.getMessage() == null || e.getMessage().isBlank() ? "Erreur inconnue" : e.getMessage());
            alert.showAndWait();
        }
    }

    private void sendReservationSmsAfterSave(Reservation reservation) {
        if (submitReservationButton != null) {
            submitReservationButton.setDisable(true);
        }

        String eventTitle = eventField == null ? "" : eventField.getText();
        String salleName = salleField == null ? "" : salleField.getText();
        showSuccessFlash("Reservation enregistree. Sending SMS confirmation...", false);

        CompletableFuture.supplyAsync(() -> {
            twilioSmsService.validateRecipientPhoneNumber(reservation == null ? null : reservation.getTelephone());
            return twilioSmsService.sendReservationThankYou(reservation, eventTitle, salleName);
        }).whenComplete((smsResult, error) -> Platform.runLater(() -> {
            if (error != null) {
                showSmsWarning(getSmsErrorMessage(error));
                showSuccessFlash("Reservation enregistree. SMS confirmation not sent.", true);
                return;
            }

            showSuccessFlash("Reservation enregistree. SMS confirmation sent.", true);
        }));
    }

    private void showSmsWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("SMS confirmation");
        alert.setHeaderText("Reservation saved, but SMS was not sent.");
        alert.setContentText(message == null || message.isBlank() ? "Unknown SMS error." : message);
        alert.showAndWait();
    }

    private String getSmsErrorMessage(Throwable error) {
        Throwable current = rootCause(error);
        String message = current == null ? null : current.getMessage();
        return message == null || message.isBlank() ? "SMS confirmation failed." : message;
    }

    private void showSuccessFlash(String message, boolean navigateBack) {
        if (successFlashLabel == null) {
            if (navigateBack) {
                goBackToSalleDetails();
            }
            return;
        }
        successFlashTimer.stop();
        successFlashLabel.setText("✓  " + message);
        successFlashLabel.setVisible(true);
        successFlashLabel.setManaged(true);
        successFlashTimer.setOnFinished(evt -> {
            successFlashLabel.setVisible(false);
            successFlashLabel.setManaged(false);
            if (navigateBack) {
                goBackToSalleDetails();
            }
        });
        successFlashTimer.playFromStart();
    }

    private Reservation buildReservationPayload() throws java.sql.SQLException {
        String firstName = required(firstNameField.getText(), "First Name", firstNameField, firstNameErrorLabel);
        String lastName = required(lastNameField.getText(), "Last Name", lastNameField, lastNameErrorLabel);
        String phone = required(phoneField.getText(), "Phone", phoneField, phoneErrorLabel);

        if (eventId == null) {
            throw new IllegalArgumentException("Event ID est manquant.");
        }
        if (salleId == null) {
            throw new IllegalArgumentException("Salle ID est manquant.");
        }
        List<Integer> reservationSeats = resolveReservationSeats();
        ensureReservationSeatsAvailable(reservationSeats);

        Reservation reservation = new Reservation();
        reservation.setNom(lastName);
        reservation.setPrenom(firstName);
        reservation.setTelephone(phone);
        reservation.setAdresse(addressField.getText() == null ? "" : addressField.getText().trim());
        reservation.setNombrePlaces(joinSeatNumbers(reservationSeats));
        reservation.setDateReservation(LocalDateTime.now());
        reservation.setEventId(eventId);
        reservation.setSalleId(salleId);
        User currentUser = AuthSession.getCurrentUser();
        reservation.setUserId(currentUser == null ? null : currentUser.getId());
        return reservation;
    }

    private List<Integer> resolveReservationSeats() {
        List<Integer> seats = normalizeSeatNumbers(selectedSeats);
        if (seats.isEmpty()) {
            seats = parseSeatNumbers(seatsField.getText());
        }
        if (seats.isEmpty()) {
            throw new IllegalArgumentException("Select at least one seat.");
        }
        return seats;
    }

    private void ensureReservationSeatsAvailable(List<Integer> reservationSeats) throws java.sql.SQLException {
        int capacity = salle == null || salle.getMaxParticipants() == null ? 0 : Math.max(0, salle.getMaxParticipants());
        Set<Integer> reservedSeats = reservationService.getReservedSeatNumbers(eventId, salleId, capacity);
        List<Integer> conflicts = reservationSeats.stream()
                .filter(reservedSeats::contains)
                .collect(Collectors.toList());
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("Seat(s) already reserved: "
                    + joinSeatNumbers(conflicts)
                    + ". Please reopen Salle Details and choose available seats.");
        }
    }

    private List<Integer> normalizeSeatNumbers(List<Integer> seats) {
        if (seats == null || seats.isEmpty()) {
            return List.of();
        }
        int capacity = salle == null || salle.getMaxParticipants() == null ? 0 : Math.max(0, salle.getMaxParticipants());
        return seats.stream()
                .filter(seat -> seat != null && seat > 0)
                .filter(seat -> capacity <= 0 || seat <= capacity)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private List<Integer> parseSeatNumbers(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        int capacity = salle == null || salle.getMaxParticipants() == null ? 0 : Math.max(0, salle.getMaxParticipants());
        LinkedHashSet<Integer> seats = new LinkedHashSet<>();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(raw);
        while (matcher.find()) {
            try {
                int seatNumber = Integer.parseInt(matcher.group());
                if (seatNumber > 0 && (capacity <= 0 || seatNumber <= capacity)) {
                    seats.add(seatNumber);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return seats.stream().sorted().collect(Collectors.toList());
    }

    private String joinSeatNumbers(List<Integer> seats) {
        return seats == null ? "" : seats.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private String required(String value, String label, Node fieldNode, Label errorLabel) {
        if (value == null || value.trim().isEmpty()) {
            markFieldInvalid(fieldNode);
            showFieldError(errorLabel, label + " is required.");
        }
        clearFieldInvalid(fieldNode);
        return value == null ? "" : value.trim();
    }

    private void initializeValidation() {
        bindValidationReset(firstNameField, firstNameErrorLabel);
        bindValidationReset(lastNameField, lastNameErrorLabel);
        bindValidationReset(phoneField, phoneErrorLabel);
    }

    private void bindValidationReset(TextField field, Label errorLabel) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            clearFieldInvalid(field);
            clearFieldError(errorLabel);
        });
    }

    private void clearValidationState() {
        clearFieldInvalid(firstNameField);
        clearFieldInvalid(lastNameField);
        clearFieldInvalid(phoneField);
        clearFieldError(firstNameErrorLabel);
        clearFieldError(lastNameErrorLabel);
        clearFieldError(phoneErrorLabel);
    }

    private void showFieldError(Label label, String message) {
        label.setText(message);
        label.setManaged(true);
        label.setVisible(true);
        throw new ValidationException();
    }

    private void clearFieldError(Label label) {
        label.setText("");
        label.setManaged(false);
        label.setVisible(false);
    }

    private void markFieldInvalid(Node node) {
        if (!node.getStyleClass().contains("site-form-input-invalid")) {
            node.getStyleClass().add("site-form-input-invalid");
        }
    }

    private void clearFieldInvalid(Node node) {
        node.getStyleClass().remove("site-form-input-invalid");
    }

    private void configureMapPreview() {
        if (mapWebView == null) {
            return;
        }

        configureMapPreviewBounds();
        mapWebEngine = mapWebView.getEngine();
        mapWebView.setContextMenuEnabled(false);
        mapWebView.setPageFill(Color.TRANSPARENT);
        addressField.textProperty().addListener((obs, oldValue, newValue) -> {
            pendingAddress = newValue;
            pushAddressToMap();
        });

        URL mapResource = getClass().getResource("/viewsadmin/event/reservation-map-preview.html");
        if (mapResource == null) {
            return;
        }

        mapWebEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                mapPageReady = true;
                refreshMapPreview();
                pushAddressToMap();
            }
        });

        mapWebEngine.load(mapResource.toExternalForm());
    }

    private void configureMapPreviewBounds() {
        if (mapPreviewPane != null) {
            mapPreviewPane.setMinHeight(216);
            mapPreviewPane.setPrefHeight(216);
        }
        if (mapWebView != null) {
            mapWebView.setMinHeight(216);
            mapWebView.setPrefHeight(216);
        }
    }

    private void pushAddressToMap() {
        if (mapWebEngine == null || !mapPageReady) {
            return;
        }

        String address = pendingAddress == null ? "" : pendingAddress.trim();
        if (address.isBlank()) {
            showMapMessage("Location not found");
            return;
        }

        Coordinates coordinates = parseCoordinates(address);
        if (coordinates != null) {
            setMapCoordinates(coordinates.latitude(), coordinates.longitude(), address);
            return;
        }

        long requestId = ++mapLookupGeneration;
        executeMapScript("window.previewMapApi.setAddress(" + quote(address) + ");");
        geocodeAddressForMap(address, requestId);
    }

    private void geocodeAddressForMap(String address, long requestId) {
        String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q=" + encodedAddress))
                .header("User-Agent", "SkillORA-JavaFX/1.0")
                .timeout(java.time.Duration.ofSeconds(12))
                .GET()
                .build();

        mapHttpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(HttpResponse::body)
                .thenAccept(body -> handleMapGeocodeResponse(body, address, requestId))
                .exceptionally(error -> {
                    Platform.runLater(() -> {
                        if (requestId == mapLookupGeneration) {
                            showMapMessage("Location not found");
                        }
                    });
                    return null;
                });
    }

    private void handleMapGeocodeResponse(String body, String fallbackLabel, long requestId) {
        try {
            JSONArray results = new JSONArray(body == null ? "[]" : body);
            if (results.length() == 0) {
                Platform.runLater(() -> {
                    if (requestId == mapLookupGeneration) {
                        showMapMessage("Location not found");
                    }
                });
                return;
            }

            JSONObject result = results.getJSONObject(0);
            double latitude = Double.parseDouble(result.optString("lat", ""));
            double longitude = Double.parseDouble(result.optString("lon", ""));
            String label = result.optString("display_name", fallbackLabel);
            Platform.runLater(() -> {
                if (requestId == mapLookupGeneration) {
                    setMapCoordinates(latitude, longitude, label);
                }
            });
        } catch (Exception exception) {
            Platform.runLater(() -> {
                if (requestId == mapLookupGeneration) {
                    showMapMessage("Location not found");
                }
            });
        }
    }

    private Coordinates parseCoordinates(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(-?\\d{1,2}(?:\\.\\d+)?)\\s*,\\s*(-?\\d{1,3}(?:\\.\\d+)?)")
                .matcher(value);
        if (!matcher.find()) {
            return null;
        }
        try {
            double latitude = Double.parseDouble(matcher.group(1));
            double longitude = Double.parseDouble(matcher.group(2));
            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
                return null;
            }
            return new Coordinates(latitude, longitude);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void setMapCoordinates(double latitude, double longitude, String label) {
        refreshMapPreview();
        executeMapScript("window.previewMapApi.setCoordinates("
                + latitude + ","
                + longitude + ","
                + quote(label == null || label.isBlank() ? pendingAddress : label)
                + ");");
    }

    private void showMapMessage(String message) {
        refreshMapPreview();
        executeMapScript("window.previewMapApi.showMessage(" + quote(message) + ");");
    }

    private void refreshMapPreview() {
        executeMapScript("window.previewMapApi.refresh();");
    }

    private void executeMapScript(String script) {
        if (mapWebEngine == null || script == null || script.isBlank()) {
            return;
        }
        try {
            mapWebEngine.executeScript(script);
        } catch (Exception ignored) {
        }
    }

    private void goBackToSalleDetails() {
        cancelReservationVoiceFill();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/viewsadmin/event/SiteSalleDetailView.fxml"));
            Parent root = loader.load();
            SiteSalleDetailController controller = loader.getController();
            controller.setData(event, salle);

            Scene scene = AppWindow.createScene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/site-events.css").toExternalForm());
            ThemeManager.applyTheme(scene);

            Stage stage = (Stage) eventField.getScene().getWindow();
            AppWindow.show(stage, scene, "SkillORA Salle Details", false);
        } catch (Exception exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Navigation failed");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
        }
    }

    private String quote(String value) {
        String safeValue = value == null ? "" : value;
        return "'" + safeValue
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", "\\n") + "'";
    }

    private static final class ValidationException extends RuntimeException {
    }

    private void configureHeaderControls() {
        if (themeToggleButton != null) {
            themeToggleButton.setText("");
            themeToggleButton.setGraphic(ThemeManager.isDarkMode() ? ThemeIcon.sun() : ThemeIcon.moon());
        }
        if (userMenu != null) {
            userMenu.setText("");
            userMenu.setGraphic(AppIcons.user());
        }
        if (menuProfile != null) {
            menuProfile.setGraphic(AppIcons.user());
        }
        if (menuSettings != null) {
            menuSettings.setGraphic(AppIcons.gear());
        }
    }

    private void configureNavbar() {
        if (navbarController != null) {
            navbarController.setActivePage(SkilloraNavbarController.ActivePage.EVENTS);
            navbarController.setBeforeNavigation(this::cancelReservationVoiceFill);
        }
    }

    private void initializeImageVerification() {
        accountVerified = false;
        List<String> resources = List.of(
                "/images/captcha/cat.png",
                "/images/captcha/dog.png",
                "/images/captcha/object.png"
        );
        String selectedResource = resources.get(ThreadLocalRandom.current().nextInt(resources.size()));
        URL imageUrl = getClass().getResource(selectedResource);
        if (imageUrl == null) {
            setVerificationStatus("Verification image is missing: " + selectedResource, VerificationState.ERROR);
            syncSubmitReservationState();
            return;
        }

        Image image = new Image(imageUrl.toExternalForm());
        if (verificationReferenceImageView != null) {
            verificationReferenceImageView.setImage(image);
        }
        if (verificationChallengeImageView != null) {
            verificationChallengeImageView.setImage(image);
        }

        int[] rotations = {0, 90, 180, 270};
        verificationTargetRotation = rotations[ThreadLocalRandom.current().nextInt(rotations.length)];
        do {
            verificationChallengeRotation = rotations[ThreadLocalRandom.current().nextInt(rotations.length)];
        } while (verificationChallengeRotation == verificationTargetRotation);

        if (verificationReferenceImageView != null) {
            verificationReferenceImageView.setRotate(verificationTargetRotation);
        }
        applyChallengeRotation();
        updateVerificationFromRotation(true);
    }

    private void rotateVerificationChallenge(int delta) {
        if (accountVerified) {
            setVerificationStatus("Account already verified. You can submit the reservation.", VerificationState.SUCCESS);
            return;
        }
        verificationChallengeRotation = normalizeRotation(verificationChallengeRotation + delta);
        applyChallengeRotation();
        updateVerificationFromRotation(false);
    }

    private void applyChallengeRotation() {
        if (verificationChallengeImageView != null) {
            verificationChallengeImageView.setRotate(verificationChallengeRotation);
        }
    }

    private int normalizeRotation(int rotation) {
        int normalized = rotation % 360;
        return normalized < 0 ? normalized + 360 : normalized;
    }

    private void updateVerificationFromRotation(boolean initial) {
        if (verificationReferenceImageView == null || verificationChallengeImageView == null
                || verificationReferenceImageView.getImage() == null || verificationChallengeImageView.getImage() == null) {
            accountVerified = false;
            setVerificationStatus("Verification image could not be loaded. Please reopen the form and try again.", VerificationState.ERROR);
            syncSubmitReservationState();
            return;
        }

        if (normalizeRotation(verificationChallengeRotation) == normalizeRotation(verificationTargetRotation)) {
            accountVerified = true;
            setVerificationStatus("Account verified. Submit Reservation is now active.", VerificationState.SUCCESS);
        } else {
            accountVerified = false;
            String message = initial
                    ? "Rotate the right image until it matches the reference. Submit Reservation will activate automatically."
                    : "Not matched yet. Keep rotating until both images match.";
            setVerificationStatus(message, VerificationState.PENDING);
        }
        syncSubmitReservationState();
    }

    private void setVerificationStatus(String message, VerificationState state) {
        if (verificationStatusLabel != null) {
            verificationStatusLabel.setText(message == null ? "" : message);
        }
        if (verificationStatusDot == null) {
            return;
        }
        verificationStatusDot.getStyleClass().removeAll(
                "site-verification-status-dot-pending",
                "site-verification-status-dot-success",
                "site-verification-status-dot-error"
        );
        String stateClass = switch (state) {
            case SUCCESS -> "site-verification-status-dot-success";
            case ERROR -> "site-verification-status-dot-error";
            case PENDING -> "site-verification-status-dot-pending";
        };
        if (!verificationStatusDot.getStyleClass().contains(stateClass)) {
            verificationStatusDot.getStyleClass().add(stateClass);
        }
    }

    private void syncSubmitReservationState() {
        if (submitReservationButton != null) {
            submitReservationButton.setDisable(!accountVerified);
        }
    }

    private void applyCameraReservationValues(Map<CameraReservationField, String> values) {
        if (values == null || values.isEmpty()) {
            setReservationVoiceStatus("Camera reservation closed without values.", false);
            return;
        }

        cameraPendingValues.clear();
        values.forEach((field, value) -> {
            String normalized = normalizeCameraField(field, value);
            if (normalized.isBlank()) {
                return;
            }
            cameraPendingValues.put(field, normalized);
            switch (field) {
                case PRENOM -> firstNameField.setText(normalized);
                case NOM -> lastNameField.setText(normalized);
                case TELEPHONE -> phoneField.setText(normalized);
            }
        });
        refreshCameraPendingValues();
        setReservationVoiceStatus("Camera values applied to the reservation form.", false);
    }

    private String normalizeCameraField(CameraReservationField field, String value) {
        String current = value == null ? "" : value.trim();
        if (current.isBlank()) {
            return "";
        }
        if (field == CameraReservationField.TELEPHONE) {
            return current.replaceAll("[^+0-9]", "");
        }
        return titleCase(current.replaceAll("[^\\p{L}\\s'-]", " ").replaceAll("\\s+", " ").trim());
    }

    private void refreshCameraPendingValues() {
        if (cameraPendingValuesPane == null) {
            return;
        }
        cameraPendingValuesPane.getChildren().clear();
        for (CameraReservationField field : CameraReservationField.values()) {
            String value = cameraPendingValues.get(field);
            Label badge = new Label(field.getDisplayName() + ": " + (value == null || value.isBlank() ? "empty" : value));
            badge.getStyleClass().add("site-camera-badge");
            if (value == null || value.isBlank()) {
                badge.getStyleClass().add("site-camera-badge-empty");
            }
            cameraPendingValuesPane.getChildren().add(badge);
        }
    }

    private void putIfNotBlank(EnumMap<CameraReservationField, String> values, CameraReservationField field, String value) {
        String normalized = normalizeCameraField(field, value);
        if (!normalized.isBlank()) {
            values.put(field, normalized);
        }
    }

    private Node navigationSource() {
        return themeToggleButton != null ? themeToggleButton : eventField;
    }

    private void setReservationVoiceControlsListening(boolean listening) {
        if (reservationVoiceButton != null) {
            reservationVoiceButton.setDisable(listening);
            reservationVoiceButton.setText(listening ? "Voice fill running..." : "Start voice fill");
        }
        if (reservationStopVoiceButton != null) {
            reservationStopVoiceButton.setDisable(!listening);
        }
        if (cameraReservationButton != null) {
            cameraReservationButton.setDisable(listening);
        }
        if (cameraHelperLabel != null && listening) {
            cameraHelperLabel.setText("Voice capture is active.");
        } else if (cameraHelperLabel != null) {
            cameraHelperLabel.setText("Fill the fields with gesture handwriting.");
        }
    }

    private void cancelReservationVoiceFill() {
        voiceFillGeneration++;
        voiceFillStopRequested = true;
        if (activeVoiceFill != null) {
            activeVoiceFill.cancel(true);
        }
        activeVoiceFill = null;
        stopActiveVoiceSpeech();
        voiceRecognitionService.stopListening();
        setReservationVoiceControlsListening(false);
    }

    private void setReservationVoiceStatus(String message, boolean error) {
        if (reservationVoiceStatusLabel == null) {
            return;
        }

        reservationVoiceStatusLabel.setText(message == null ? "" : message);
        reservationVoiceStatusLabel.setVisible(message != null && !message.isBlank());
        reservationVoiceStatusLabel.setManaged(message != null && !message.isBlank());
        reservationVoiceStatusLabel.getStyleClass().remove("site-reservation-voice-status-error");
        if (error && !reservationVoiceStatusLabel.getStyleClass().contains("site-reservation-voice-status-error")) {
            reservationVoiceStatusLabel.getStyleClass().add("site-reservation-voice-status-error");
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getVoiceErrorMessage(Throwable error) {
        Throwable current = rootCause(error);
        if (current instanceof VoiceRecognitionService.MicrophoneUnavailableException) {
            return "Microphone not detected or permission denied. Please allow microphone access and try again.";
        }
        String message = current == null ? null : current.getMessage();
        return message == null || message.isBlank() ? "Voice input failed." : message;
    }

    private Throwable rootCause(Throwable error) {
        Throwable current = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
        while (current != null && current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }

    private boolean isNoVoiceDetected(Throwable error) {
        return rootCause(error) instanceof VoiceRecognitionService.NoVoiceDetectedException;
    }

    private boolean shouldRetryVoiceStep(Throwable error) {
        Throwable current = rootCause(error);
        return current instanceof VoiceRecognitionService.NoVoiceDetectedException
                || current instanceof VoiceRecognitionService.RecognitionFailedException;
    }

    private boolean isVoiceFillStopped(Throwable error) {
        Throwable current = rootCause(error);
        return current instanceof VoiceFillStoppedException
                || current instanceof java.util.concurrent.CancellationException;
    }

    private VoiceFillData parseVoiceFillData(String recognizedText) {
        String text = recognizedText == null ? "" : recognizedText.trim();
        if (text.isEmpty()) {
            return new VoiceFillData(null, null, null);
        }

        String phone = extractPhone(text);
        String cleaned = removePhoneSegment(text)
                .replaceAll("(?i)\\b(?:phone|tel|telephone|num[eé]ro|number|mobile|gsm)\\b", " ")
                .replaceAll("[,:;=]", " ");

        String firstName = extractLabeledValue(cleaned,
                "(?i)\\b(?:pr[eé]nom|first\\s*name)\\b\\s*(?:is|est|c[' ]?est|:)?\\s*([\\p{L}'-]+)");
        String lastName = extractLabeledValue(cleaned,
                "(?i)\\b(?:nom|last\\s*name|family\\s*name)\\b\\s*(?:is|est|c[' ]?est|:)?\\s*([\\p{L}'-]+(?:\\s+[\\p{L}'-]+){0,2})");

        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            String[] words = cleaned.split("\\s+");
            int foundNames = 0;
            String fallbackFirst = null;
            String fallbackLast = null;
            for (String word : words) {
                if (word.isBlank() || word.matches(".*\\d.*")) {
                    continue;
                }
                String normalized = word.replaceAll("[^\\p{L}'-]", "");
                if (normalized.isBlank() || isVoiceFillerWord(normalized)) {
                    continue;
                }
                if (foundNames == 0) {
                    fallbackFirst = normalized;
                } else if (foundNames == 1) {
                    fallbackLast = normalized;
                    break;
                }
                foundNames++;
            }
            if (firstName == null || firstName.isBlank()) {
                firstName = fallbackFirst;
            }
            if (lastName == null || lastName.isBlank()) {
                lastName = fallbackLast;
            }
        }

        return new VoiceFillData(firstName, lastName, phone);
    }

    private String extractLabeledValue(String text, String pattern) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(pattern).matcher(text);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    private String extractPhone(String text) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\+?\\d[\\d\\s().-]{6,})").matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replaceAll("[^\\d+]", "").trim();
        }
        return extractSpokenPhone(text);
    }

    private String extractSpokenPhone(String text) {
        String best = "";
        StringBuilder current = new StringBuilder();
        for (String rawToken : text.split("\\s+")) {
            String token = normalizeVoiceToken(rawToken);
            String digit = DIGIT_WORDS.get(token);
            if (digit != null) {
                current.append(digit);
                continue;
            }
            if (current.length() > best.length()) {
                best = current.toString();
            }
            current.setLength(0);
        }
        if (current.length() > best.length()) {
            best = current.toString();
        }
        return best.length() >= 6 ? best : null;
    }

    private String removePhoneSegment(String text) {
        String[] tokens = text.split("\\s+");
        StringBuilder builder = new StringBuilder();
        boolean skippingPhone = false;
        for (String rawToken : tokens) {
            String token = normalizeVoiceToken(rawToken);
            if (PHONE_LABEL_WORDS.contains(token)) {
                skippingPhone = true;
                continue;
            }
            if (skippingPhone && (DIGIT_WORDS.containsKey(token) || rawToken.matches(".*\\d.*"))) {
                continue;
            }
            skippingPhone = false;
            if (!DIGIT_WORDS.containsKey(token)) {
                if (builder.length() > 0) {
                    builder.append(' ');
                }
                builder.append(rawToken);
            }
        }
        return builder.toString();
    }

    private boolean isVoiceFillerWord(String word) {
        return FILLER_WORDS.contains(normalizeVoiceToken(word));
    }

    private String normalizeVoiceToken(String token) {
        if (token == null) {
            return "";
        }
        return token.toLowerCase(Locale.ROOT)
                .replace('é', 'e')
                .replace('è', 'e')
                .replace('ê', 'e')
                .replace('à', 'a')
                .replace('ç', 'c')
                .replaceAll("[^a-z0-9'+-]", "");
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private void speakReservationVoicePrompt(String text) {
        String safeText = safeTrim(text);
        if (safeText.isBlank() || voiceFillStopRequested) {
            return;
        }
        if (tryNativeTextToSpeech(safeText) || voiceFillStopRequested) {
            return;
        }
        tryFreeTts(safeText);
    }

    private boolean tryNativeTextToSpeech(String text) {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            return runSpeechProcess(new ProcessBuilder(
                    "powershell",
                    "-NoProfile",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-Command",
                    buildWindowsSpeechScript(text)
            ));
        }
        if (os.contains("mac")) {
            return runSpeechProcess(new ProcessBuilder("say", text));
        }
        if (os.contains("nix") || os.contains("nux") || os.contains("linux")) {
            return runSpeechProcess(new ProcessBuilder("spd-say", text))
                    || runSpeechProcess(new ProcessBuilder("espeak", text));
        }
        return false;
    }

    private boolean runSpeechProcess(ProcessBuilder processBuilder) {
        Process process = null;
        try {
            process = processBuilder.start();
            activeVoiceSpeechProcess = process;
            while (!voiceFillStopRequested) {
                if (process.waitFor(200, TimeUnit.MILLISECONDS)) {
                    return process.exitValue() == 0;
                }
            }
            process.destroyForcibly();
            return false;
        } catch (Exception ignored) {
            return false;
        } finally {
            if (activeVoiceSpeechProcess == process) {
                activeVoiceSpeechProcess = null;
            }
        }
    }

    private String buildWindowsSpeechScript(String text) {
        String escaped = safeTrim(text)
                .replace("'", "''")
                .replace("\r", " ")
                .replace("\n", " ");
        return "Add-Type -AssemblyName System.Speech; "
                + "$speak = New-Object System.Speech.Synthesis.SpeechSynthesizer; "
                + "$speak.Speak('" + escaped + "');";
    }

    private boolean tryFreeTts(String text) {
        try {
            if (voiceFillStopRequested) {
                return false;
            }
            Class<?> voiceManagerClass = Class.forName("com.sun.speech.freetts.VoiceManager");
            Object voiceManager = voiceManagerClass.getMethod("getInstance").invoke(null);
            if (voiceManager == null) {
                return false;
            }
            Object voice = voiceManagerClass.getMethod("getVoice", String.class).invoke(voiceManager, "kevin16");
            if (voice == null) {
                voice = voiceManagerClass.getMethod("getVoice", String.class).invoke(voiceManager, "kevin");
            }
            if (voice == null) {
                return false;
            }
            Class<?> voiceClass = Class.forName("com.sun.speech.freetts.Voice");
            activeVoiceSpeechVoice = voice;
            voiceClass.getMethod("allocate").invoke(voice);
            try {
                if (!voiceFillStopRequested) {
                    voiceClass.getMethod("speak", String.class).invoke(voice, text);
                }
            } finally {
                voiceClass.getMethod("deallocate").invoke(voice);
                if (activeVoiceSpeechVoice == voice) {
                    activeVoiceSpeechVoice = null;
                }
            }
            return true;
        } catch (Exception ignored) {
            // Visible prompts keep the voice flow usable when TTS is unavailable.
            return false;
        }
    }

    private void stopActiveVoiceSpeech() {
        Process process = activeVoiceSpeechProcess;
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
        }
        Object voice = activeVoiceSpeechVoice;
        if (voice != null) {
            try {
                Class<?> voiceClass = Class.forName("com.sun.speech.freetts.Voice");
                voiceClass.getMethod("deallocate").invoke(voice);
            } catch (Exception ignored) {
            } finally {
                activeVoiceSpeechVoice = null;
            }
        }
    }

    private String safeMessage(Throwable error) {
        if (error == null) {
            return "Unknown error.";
        }
        String message = error.getMessage();
        return message == null || message.isBlank() ? error.getClass().getSimpleName() : message;
    }

    private String titleCase(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        return Arrays.stream(raw.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(part -> !part.isBlank())
                .map(part -> Character.toUpperCase(part.charAt(0)) + (part.length() > 1 ? part.substring(1) : ""))
                .reduce((left, right) -> left + " " + right)
                .orElse("");
    }

    private static final Map<String, String> DIGIT_WORDS = Map.ofEntries(
            Map.entry("zero", "0"),
            Map.entry("oh", "0"),
            Map.entry("o", "0"),
            Map.entry("one", "1"),
            Map.entry("two", "2"),
            Map.entry("three", "3"),
            Map.entry("four", "4"),
            Map.entry("five", "5"),
            Map.entry("six", "6"),
            Map.entry("seven", "7"),
            Map.entry("eight", "8"),
            Map.entry("nine", "9"),
            Map.entry("un", "1"),
            Map.entry("une", "1"),
            Map.entry("deux", "2"),
            Map.entry("trois", "3"),
            Map.entry("quatre", "4"),
            Map.entry("cinq", "5"),
            Map.entry("sept", "7"),
            Map.entry("huit", "8"),
            Map.entry("neuf", "9")
    );
    private static final Set<String> PHONE_LABEL_WORDS = Set.of("phone", "tel", "telephone", "numero", "number", "mobile", "gsm");
    private static final Set<String> FILLER_WORDS = Set.of(
            "my", "is", "the", "a", "an", "first", "last", "name", "family", "phone", "tel", "telephone",
            "numero", "number", "mobile", "gsm", "prenom", "nom", "je", "suis", "est", "cest", "c'est",
            "appelle", "mappelle", "mon", "ma"
    );

    private enum VerificationState {
        PENDING,
        SUCCESS,
        ERROR
    }

    private record VoiceFillData(String firstName, String lastName, String phone) {
    }

    private record Coordinates(double latitude, double longitude) {
    }

    private static final class VoiceFillStoppedException extends RuntimeException {
    }

    private record ReservationVoiceStep(String fieldLabel, String prompt, String listeningStatus,
                                        java.util.function.Function<String, String> normalizer,
                                        java.util.function.Consumer<String> applier) {
        private String normalize(String recognizedText) {
            return normalizer.apply(recognizedText);
        }

        private void apply(String value) {
            applier.accept(value);
        }
    }

    private final List<ReservationVoiceStep> RESERVATION_VOICE_STEPS = List.of(
            new ReservationVoiceStep(
                    "First Name",
                    "Please say your first name",
                    "Listening for first name...",
                    value -> normalizeVoiceName(value),
                    value -> applyRecognizedVoiceField(CameraReservationField.PRENOM, value)
            ),
            new ReservationVoiceStep(
                    "Last Name",
                    "Please say your last name",
                    "Listening for last name...",
                    value -> normalizeVoiceName(value),
                    value -> applyRecognizedVoiceField(CameraReservationField.NOM, value)
            ),
            new ReservationVoiceStep(
                    "Phone",
                    "Please say your phone number",
                    "Listening for phone...",
                    value -> normalizeVoicePhone(value),
                    value -> applyRecognizedVoiceField(CameraReservationField.TELEPHONE, value)
            )
    );

    private void applyRecognizedVoiceField(CameraReservationField field, String value) {
        String normalized = field == CameraReservationField.TELEPHONE
                ? normalizeVoicePhone(value)
                : normalizeVoiceName(value);
        if (normalized.isBlank()) {
            return;
        }

        cameraPendingValues.put(field, normalized);
        switch (field) {
            case PRENOM -> firstNameField.setText(normalized);
            case NOM -> lastNameField.setText(normalized);
            case TELEPHONE -> phoneField.setText(normalized);
        }
    }

    private String normalizeVoiceName(String value) {
        String text = safeTrim(value)
                .replaceAll("(?i)\\b(?:first\\s*name|last\\s*name|name|prenom|pr[eé]nom|nom|is|est|c[' ]?est|my|mon|ma)\\b", " ")
                .replaceAll("[^\\p{L}'-]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (text.isBlank()) {
            return "";
        }
        return text.split("\\s+")[0];
    }

    private String normalizeVoicePhone(String value) {
        String text = safeTrim(value);
        String directDigits = text.replaceAll("\\s+", "").replaceAll("\\D", "");
        if (!directDigits.isBlank()) {
            return directDigits;
        }
        StringBuilder spokenDigits = new StringBuilder();
        for (String rawToken : text.split("\\s+")) {
            String digit = DIGIT_WORDS.get(normalizeVoiceToken(rawToken));
            if (digit != null) {
                spokenDigits.append(digit);
            }
        }
        return spokenDigits.toString();
    }
}
