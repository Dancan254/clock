package com.champez.clock;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.time.LocalTime;

public final class CoffeeCup extends Region {
    private final Canvas canvas = new Canvas();
    private double seconds;

    public CoffeeCup() {
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        widthProperty().addListener((observable, oldValue, newValue) -> draw());
        heightProperty().addListener((observable, oldValue, newValue) -> draw());
        setPrefSize(38, 38);
        setMaxSize(38, 38);
    }

    public void setTime(LocalTime time) {
        seconds = time.getSecond() + time.getNano() / 1_000_000_000.0;
        draw();
    }

    private void draw() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);
        gc.save();
        gc.scale(width / 38, height / 38);
        gc.setLineCap(StrokeLineCap.ROUND);

        for (int steam = 0; steam < 2; steam++) {
            double phase = seconds / 3 + steam * 0.37;
            double sway = Math.sin(phase * Math.PI * 2) * 1.4;
            double rise = (phase % 1) * 2;
            double x = 14 + steam * 8;
            gc.setStroke(Color.web("#e2bb7e", 0.35 + 0.15 * Math.sin(phase * Math.PI)));
            gc.setLineWidth(1.3);
            gc.beginPath();
            gc.moveTo(x, 14 - rise);
            gc.bezierCurveTo(x - 3 + sway, 11 - rise, x + 3 + sway, 8 - rise,
                    x + sway, 4 - rise);
            gc.stroke();
        }

        gc.setFill(Color.web("#d9aa62", 0.14));
        gc.fillRoundRect(7, 17, 22, 13, 5, 5);
        gc.setStroke(Color.web("#d9aa62"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(7, 17, 22, 13, 5, 5);
        gc.strokeOval(26, 19, 8, 8);
        gc.setStroke(Color.web("#9c7a4b"));
        gc.strokeLine(5, 32, 33, 32);
        gc.setFill(Color.web("#e2bb7e"));
        gc.setFont(Font.font("DejaVu Sans Mono", 9));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(";", 18, 27);
        gc.restore();
    }
}
