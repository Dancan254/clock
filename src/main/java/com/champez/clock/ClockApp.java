package com.champez.clock;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClockApp extends Application {
    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);
    private static final PseudoClass INVALID_TIME = PseudoClass.getPseudoClass("invalid");
    private static final long MAX_TIMER_NANOS = java.time.Duration.ofHours(99)
            .plusMinutes(59).plusSeconds(59).toNanos();

    private final AnalogClock analogClock = new AnalogClock();
    private final SandTimer sandTimer = new SandTimer();
    private final CoffeeCup coffeeCup = new CoffeeCup();
    private final Label clockTime = new Label("00:00:00");
    private final Label clockDate = new Label();
    private final Label stopwatchTime = new Label("00:00.00");
    private final Label stopwatchStatus = new Label("READY WHEN YOU ARE");
    private final Label timerTime = new Label("25:00");
    private final Label timerStatus = new Label("READY");
    private final TextField durationInput = new TextField("25:00");
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final ToggleGroup presetGroup = new ToggleGroup();
    private final List<ToggleButton> presetButtons = new ArrayList<>();
    private final Timeline clockTextAnimation = new Timeline(
            new KeyFrame(Duration.ZERO,
                    new KeyValue(clockTime.opacityProperty(), 0.72),
                    new KeyValue(clockTime.translateYProperty(), -2)),
            new KeyFrame(Duration.millis(240),
                    new KeyValue(clockTime.opacityProperty(), 1, Interpolator.EASE_OUT),
                    new KeyValue(clockTime.translateYProperty(), 0, Interpolator.EASE_OUT)));
    private final ParallelTransition pageTransition = new ParallelTransition();

    private Stage stage;
    private AnimationTimer ticker;
    private StackPane clockPage;
    private StackPane stopwatchPage;
    private StackPane timerPage;
    private Button stopwatchStartButton;
    private Button timerStartButton;
    private Button setDurationButton;

    private boolean stopwatchRunning;
    private long stopwatchElapsedNanos;
    private long stopwatchStartedAt;

    private long timerDurationNanos = java.time.Duration.ofMinutes(25).toNanos();
    private long timerRemainingNanos = timerDurationNanos;
    private long timerStartedAt;
    private boolean timerRunning;
    private boolean timerFinished;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        clockPage = wrapPage(createClockPage());
        stopwatchPage = wrapPage(createStopwatchPage());
        timerPage = wrapPage(createTimerPage());

        ToggleButton clockMode = createModeToggle("Clock", "clock");
        ToggleButton stopwatchMode = createModeToggle("Stopwatch", "stopwatch");
        ToggleButton timerMode = createModeToggle("Timer", "timer");
        clockMode.setSelected(true);
        modeGroup.selectedToggleProperty().addListener((observable, previous, selected) -> {
            if (selected == null) {
                previous.setSelected(true);
            } else {
                showPage(selected.getUserData().toString());
            }
        });

        HBox modeBar = new HBox(4, clockMode, stopwatchMode, timerMode);
        modeBar.getStyleClass().add("mode-bar");
        modeBar.setMaxWidth(Double.MAX_VALUE);

        Label brand = new Label("S A N D S");
        brand.getStyleClass().add("brand");
        Label subtitle = new Label("Time, beautifully brewed");
        subtitle.getStyleClass().add("brand-subtitle");
        VBox branding = new VBox(2, brand, subtitle);
        HBox brandBlock = new HBox(10, coffeeCup, branding);
        brandBlock.setAlignment(Pos.CENTER_LEFT);

        ToggleButton pinButton = new ToggleButton("Pin");
        pinButton.getStyleClass().add("pin-toggle");
        pinButton.setTooltip(new Tooltip("Keep Sands above other windows"));
        pinButton.setOnAction(event -> stage.setAlwaysOnTop(pinButton.isSelected()));

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(12, brandBlock, headerSpacer, pinButton);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(18, header, modeBar);
        top.setPadding(new Insets(24, 24, 12, 24));

        StackPane pages = new StackPane(clockPage, stopwatchPage, timerPage);
        pages.setPadding(new Insets(0, 20, 20, 20));
        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(pages);

        Scene scene = new Scene(root, 430, 720);
        scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.SPACE) {
                toggleActiveMode();
                event.consume();
            }
        });

        stage.setTitle("Sands");
        stage.setScene(scene);
        stage.setMinWidth(340);
        stage.setMinHeight(660);
        stage.setOnCloseRequest(event -> ticker.stop());

        showPage("clock");
        tick();
        ticker = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick();
            }
        };
        ticker.start();
        stage.show();
    }

    @Override
    public void stop() {
        if (ticker != null) {
            ticker.stop();
        }
        clockTextAnimation.stop();
        pageTransition.stop();
    }

    private VBox createClockPage() {
        clockTime.getStyleClass().add("clock-display");
        clockDate.getStyleClass().add("date-display");
        Label caption = new Label("YOUR LOCAL TIME");
        caption.getStyleClass().add("overline");
        VBox page = new VBox(16, analogClock, clockTime, clockDate, caption);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("page");
        return page;
    }

    private VBox createStopwatchPage() {
        Label caption = new Label("ELAPSED TIME");
        caption.getStyleClass().add("overline");
        stopwatchTime.getStyleClass().add("stopwatch-display");
        stopwatchStatus.getStyleClass().add("status-display");

        stopwatchStartButton = new Button("Start");
        stopwatchStartButton.getStyleClass().add("primary-button");
        stopwatchStartButton.setTooltip(new Tooltip("Start or pause (Space)"));
        stopwatchStartButton.setOnAction(event -> toggleStopwatch());
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().add("secondary-button");
        resetButton.setOnAction(event -> resetStopwatch());
        HBox controls = new HBox(10, stopwatchStartButton, resetButton);
        controls.setAlignment(Pos.CENTER);

        VBox card = new VBox(22, caption, stopwatchTime, stopwatchStatus, controls);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(340);
        card.getStyleClass().add("card");
        VBox page = new VBox(card);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("page");
        return page;
    }

    private VBox createTimerPage() {
        timerTime.getStyleClass().add("timer-display");
        timerStatus.getStyleClass().add("status-display");

        HBox presets = new HBox(3);
        presets.setAlignment(Pos.CENTER);
        for (int minutes : new int[]{5, 10, 25, 45}) {
            ToggleButton preset = new ToggleButton(minutes + " min");
            preset.getStyleClass().add("preset-toggle");
            preset.setToggleGroup(presetGroup);
            preset.setOnAction(event -> setTimerMinutes(minutes));
            if (minutes == 25) {
                preset.setSelected(true);
            }
            presetButtons.add(preset);
            presets.getChildren().add(preset);
        }

        durationInput.getStyleClass().add("duration-input");
        durationInput.setPromptText("mm:ss or h:mm:ss");
        durationInput.setPrefColumnCount(10);
        durationInput.setMaxWidth(155);
        durationInput.setTooltip(new Tooltip("Examples: 90, 90:30, or 1:30:00. Press Enter to set."));
        durationInput.setOnAction(event -> applyTypedDuration());
        durationInput.focusedProperty().addListener((observable, oldValue, focused) -> {
            if (focused) {
                Platform.runLater(durationInput::selectAll);
            }
        });
        durationInput.textProperty().addListener((observable, oldValue, newValue) ->
                durationInput.pseudoClassStateChanged(INVALID_TIME, false));
        setDurationButton = new Button("Set");
        setDurationButton.getStyleClass().addAll("secondary-button", "set-duration-button");
        setDurationButton.setOnAction(event -> applyTypedDuration());
        HBox customDuration = new HBox(8, durationInput, setDurationButton);
        customDuration.setAlignment(Pos.CENTER);

        timerStartButton = new Button("Start");
        timerStartButton.getStyleClass().add("primary-button");
        timerStartButton.setTooltip(new Tooltip("Start or pause (Space)"));
        timerStartButton.setOnAction(event -> toggleTimer());
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().add("secondary-button");
        resetButton.setOnAction(event -> resetTimer());
        HBox controls = new HBox(10, timerStartButton, resetButton);
        controls.setAlignment(Pos.CENTER);

        VBox page = new VBox(10, sandTimer, timerTime, timerStatus, presets, customDuration, controls);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("page");
        return page;
    }

    private StackPane wrapPage(VBox page) {
        StackPane wrapper = new StackPane(page);
        wrapper.setVisible(false);
        wrapper.setManaged(false);
        return wrapper;
    }

    private ToggleButton createModeToggle(String text, String mode) {
        ToggleButton button = new ToggleButton(text);
        button.setUserData(mode);
        button.setToggleGroup(modeGroup);
        button.getStyleClass().add("mode-toggle");
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        return button;
    }

    private void showPage(String mode) {
        StackPane selectedPage = switch (mode) {
            case "stopwatch" -> stopwatchPage;
            case "timer" -> timerPage;
            default -> clockPage;
        };
        for (StackPane page : new StackPane[]{clockPage, stopwatchPage, timerPage}) {
            if (page != selectedPage) {
                showOnly(page, false);
            }
        }

        pageTransition.stop();
        showOnly(selectedPage, true);
        selectedPage.setOpacity(0);
        selectedPage.setTranslateY(8);
        FadeTransition fade = new FadeTransition(Duration.millis(240), selectedPage);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(280), selectedPage);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        pageTransition.getChildren().setAll(fade, slide);
        pageTransition.play();
    }

    private void showOnly(StackPane page, boolean show) {
        page.setVisible(show);
        page.setManaged(show);
    }

    private void toggleActiveMode() {
        Toggle selected = modeGroup.getSelectedToggle();
        if (selected == null) {
            return;
        }
        switch (selected.getUserData().toString()) {
            case "stopwatch" -> toggleStopwatch();
            case "timer" -> toggleTimer();
            default -> {
            }
        }
    }

    private void toggleStopwatch() {
        if (stopwatchRunning) {
            stopwatchElapsedNanos = currentStopwatchNanos();
            stopwatchRunning = false;
        } else {
            stopwatchStartedAt = System.nanoTime();
            stopwatchRunning = true;
        }
        updateStopwatchControls();
        updateStopwatchDisplay();
    }

    private void resetStopwatch() {
        stopwatchRunning = false;
        stopwatchElapsedNanos = 0;
        updateStopwatchControls();
        updateStopwatchDisplay();
    }

    private long currentStopwatchNanos() {
        return stopwatchElapsedNanos + (stopwatchRunning ? System.nanoTime() - stopwatchStartedAt : 0);
    }

    private void updateStopwatchControls() {
        stopwatchStartButton.setText(stopwatchRunning ? "Pause" :
                (stopwatchElapsedNanos > 0 ? "Resume" : "Start"));
        stopwatchStatus.setText(stopwatchRunning ? "COUNTING" :
                (stopwatchElapsedNanos > 0 ? "PAUSED" : "READY WHEN YOU ARE"));
    }

    private void updateStopwatchDisplay() {
        long hundredths = currentStopwatchNanos() / 10_000_000;
        long hours = hundredths / 360_000;
        long minutes = hundredths / 6_000 % 60;
        long seconds = hundredths / 100 % 60;
        long fraction = hundredths % 100;
        stopwatchTime.setText(hours > 0
                ? String.format("%d:%02d:%02d.%02d", hours, minutes, seconds, fraction)
                : String.format("%02d:%02d.%02d", minutes, seconds, fraction));
    }

    private void applyTypedDuration() {
        try {
            long durationNanos = parseDuration(durationInput.getText().trim());
            durationInput.pseudoClassStateChanged(INVALID_TIME, false);
            presetGroup.selectToggle(null);
            setTimerDuration(durationNanos);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            durationInput.pseudoClassStateChanged(INVALID_TIME, true);
            timerStatus.setText("USE MM:SS OR H:MM:SS");
            durationInput.requestFocus();
            durationInput.selectAll();
        }
    }

    private long parseDuration(String input) {
        String[] parts = input.split(":", -1);
        long hours = 0;
        long minutes;
        long seconds = 0;
        switch (parts.length) {
            case 1 -> minutes = Long.parseLong(parts[0]);
            case 2 -> {
                minutes = Long.parseLong(parts[0]);
                seconds = Long.parseLong(parts[1]);
            }
            case 3 -> {
                hours = Long.parseLong(parts[0]);
                minutes = Long.parseLong(parts[1]);
                seconds = Long.parseLong(parts[2]);
            }
            default -> throw new IllegalArgumentException("Invalid time format");
        }
        if (hours < 0 || minutes < 0 || seconds < 0 || seconds >= 60
                || (parts.length == 3 && minutes >= 60)) {
            throw new IllegalArgumentException("Invalid time value");
        }
        long totalSeconds = Math.addExact(Math.multiplyExact(hours, 3_600),
                Math.addExact(Math.multiplyExact(minutes, 60), seconds));
        long durationNanos = Math.multiplyExact(totalSeconds, 1_000_000_000L);
        if (totalSeconds == 0 || durationNanos > MAX_TIMER_NANOS) {
            throw new IllegalArgumentException("Duration out of range");
        }
        return durationNanos;
    }

    private void setTimerMinutes(int minutes) {
        setTimerDuration(java.time.Duration.ofMinutes(minutes).toNanos());
    }

    private void setTimerDuration(long durationNanos) {
        timerDurationNanos = durationNanos;
        long totalSeconds = durationNanos / 1_000_000_000;
        long hours = totalSeconds / 3_600;
        durationInput.setText(hours > 0
                ? String.format("%d:%02d:%02d", hours, totalSeconds / 60 % 60, totalSeconds % 60)
                : String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60));
        resetTimer();
    }

    private void toggleTimer() {
        if (timerRunning) {
            timerRemainingNanos = currentTimerRemainingNanos();
            timerRunning = false;
        } else {
            if (timerRemainingNanos <= 0) {
                timerRemainingNanos = timerDurationNanos;
            }
            timerStartedAt = System.nanoTime();
            timerRunning = true;
            timerFinished = false;
        }
        sandTimer.setRunning(timerRunning);
        updateTimerControls();
        updateTimerDisplay();
        if (!timerRunning) {
            setStageTitle("Sands");
        }
    }

    private void resetTimer() {
        timerRunning = false;
        timerFinished = false;
        timerRemainingNanos = timerDurationNanos;
        sandTimer.setRunning(false);
        sandTimer.setProgress(0);
        updateTimerControls();
        updateTimerDisplay();
        setStageTitle("Sands");
    }

    private long currentTimerRemainingNanos() {
        long remaining = timerRemainingNanos;
        if (timerRunning) {
            remaining -= System.nanoTime() - timerStartedAt;
        }
        return Math.max(0, remaining);
    }

    private void updateTimerControls() {
        if (timerRunning) {
            timerStartButton.setText("Pause");
            timerStatus.setText("SAND IS FALLING");
        } else if (timerFinished) {
            timerStartButton.setText("Start again");
            timerStatus.setText("TIME'S UP");
        } else if (timerRemainingNanos < timerDurationNanos) {
            timerStartButton.setText("Resume");
            timerStatus.setText("PAUSED");
        } else {
            timerStartButton.setText("Start");
            timerStatus.setText("READY");
        }
        presetButtons.forEach(button -> button.setDisable(timerRunning));
        durationInput.setDisable(timerRunning);
        setDurationButton.setDisable(timerRunning);
    }

    private void updateTimerDisplay() {
        long remaining = currentTimerRemainingNanos();
        long totalSeconds = (remaining + 999_999_999) / 1_000_000_000;
        long hours = totalSeconds / 3_600;
        long minutes = totalSeconds / 60 % 60;
        long seconds = totalSeconds % 60;
        String formatted = hours > 0
                ? String.format("%d:%02d:%02d", hours, minutes, seconds)
                : String.format("%02d:%02d", totalSeconds / 60, seconds);
        if (!formatted.equals(timerTime.getText())) {
            timerTime.setText(formatted);
        }
        sandTimer.setProgress(1 - (double) remaining / timerDurationNanos);
        if (timerRunning) {
            setStageTitle(timerTime.getText() + " · Sands");
        }
    }

    private void tick() {
        LocalDateTime now = LocalDateTime.now();
        String formattedTime = CLOCK_FORMAT.format(now);
        if (!formattedTime.equals(clockTime.getText())) {
            clockTime.setText(formattedTime);
            clockTextAnimation.playFromStart();
        }
        String formattedDate = DATE_FORMAT.format(now);
        if (!formattedDate.equals(clockDate.getText())) {
            clockDate.setText(formattedDate);
        }
        analogClock.setTime(now.toLocalTime());
        coffeeCup.setTime(now.toLocalTime());
        updateStopwatchDisplay();

        if (timerRunning && currentTimerRemainingNanos() == 0) {
            timerRemainingNanos = 0;
            timerRunning = false;
            timerFinished = true;
            sandTimer.setRunning(false);
            updateTimerControls();
            setStageTitle("Time's up · Sands");
        }
        updateTimerDisplay();
    }

    private void setStageTitle(String title) {
        if (!title.equals(stage.getTitle())) {
            stage.setTitle(title);
        }
    }
}
