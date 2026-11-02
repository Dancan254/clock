package com.champez.clock;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.time.LocalTime;

public final class AnalogClock extends Region {
    private final Canvas canvas = new Canvas();
    private LocalTime time = LocalTime.now();

    public AnalogClock() {
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        widthProperty().addListener((observable, oldValue, newValue) -> draw());
        heightProperty().addListener((observable, oldValue, newValue) -> draw());
        setPrefSize(270, 270);
        setMaxSize(270, 270);
    }

    public void setTime(LocalTime time) {
        this.time = time;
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
        double centerX = width / 2;
        double centerY = height / 2;
        double radius = Math.min(width, height) / 2 - 24;
        double second = time.getSecond() + time.getNano() / 1_000_000_000.0;

        double pulse = 0.5 + 0.5 * Math.sin(second * Math.PI * 2);
        gc.setStroke(Color.web("#d9aa62", 0.07 + pulse * 0.07));
        gc.setLineWidth(3);
        gc.strokeOval(centerX - radius - 5, centerY - radius - 5,
                (radius + 5) * 2, (radius + 5) * 2);
        gc.setFill(new RadialGradient(0, 0, centerX, centerY, radius, false,
                CycleMethod.NO_CYCLE, new Stop(0, Color.web("#222e3c")),
                new Stop(1, Color.web("#151c26"))));
        gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.setStroke(Color.web("#3a4655"));
        gc.setLineWidth(1.5);
        gc.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        double orbitRadius = radius + 15;
        gc.setStroke(Color.web("#728095", 0.18));
        gc.setLineWidth(1);
        gc.strokeOval(centerX - orbitRadius, centerY - orbitRadius,
                orbitRadius * 2, orbitRadius * 2);
        gc.setFont(Font.font("DejaVu Sans Mono", FontWeight.NORMAL, 10));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        String[] javaSymbols = {"</>", "{ }", ";"};
        for (int index = 0; index < javaSymbols.length; index++) {
            double angle = Math.toRadians(second * 3 + index * 120);
            gc.setFill(Color.web("#d9aa62", 0.55));
            gc.fillText(javaSymbols[index], centerX + Math.sin(angle) * orbitRadius,
                    centerY - Math.cos(angle) * orbitRadius);
        }

        for (int tick = 0; tick < 60; tick++) {
            double angle = Math.toRadians(tick * 6);
            boolean hourTick = tick % 5 == 0;
            double outer = radius - 12;
            double inner = outer - (hourTick ? 11 : 5);
            gc.setStroke(hourTick ? Color.web("#d7d9dc") : Color.web("#566170"));
            gc.setLineWidth(hourTick ? 2.2 : 1);
            gc.strokeLine(centerX + Math.sin(angle) * inner, centerY - Math.cos(angle) * inner,
                    centerX + Math.sin(angle) * outer, centerY - Math.cos(angle) * outer);
        }

        gc.setFill(Color.web("#9ca8b7"));
        gc.setFont(Font.font("Ubuntu", FontWeight.MEDIUM, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        double numberRadius = radius - 38;
        for (int number : new int[]{12, 3, 6, 9}) {
            double angle = Math.toRadians(number * 30);
            gc.fillText(String.valueOf(number), centerX + Math.sin(angle) * numberRadius,
                    centerY - Math.cos(angle) * numberRadius);
        }

        double minute = time.getMinute() + second / 60;
        double hour = (time.getHour() % 12) + minute / 60;
        drawHand(gc, centerX, centerY, hour * 30, radius * 0.48, 6, Color.web("#f2eee6"));
        drawHand(gc, centerX, centerY, minute * 6, radius * 0.68, 4, Color.web("#f2eee6"));
        drawHand(gc, centerX, centerY, second * 6, radius * 0.75, 1.5, Color.web("#d9aa62"));

        gc.setFill(Color.web("#d9aa62"));
        gc.fillOval(centerX - 4, centerY - 4, 8, 8);
        gc.setFill(Color.web("#f8e5c2"));
        gc.fillOval(centerX - 1.5, centerY - 1.5, 3, 3);
    }

    private void drawHand(GraphicsContext gc, double centerX, double centerY, double angle,
                          double length, double lineWidth, Color color) {
        double radians = Math.toRadians(angle);
        gc.setStroke(color);
        gc.setLineWidth(lineWidth);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(centerX, centerY, centerX + Math.sin(radians) * length,
                centerY - Math.cos(radians) * length);
    }
}
