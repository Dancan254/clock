package com.champez.clock;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

public final class SandTimer extends Region {
    private final Canvas canvas = new Canvas();
    private double progress;
    private boolean running;
    private double streamPhase;

    public SandTimer() {
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        widthProperty().addListener((observable, oldValue, newValue) -> draw());
        heightProperty().addListener((observable, oldValue, newValue) -> draw());
        setPrefSize(240, 270);
        setMaxSize(240, 270);
    }

    public void setProgress(double progress) {
        this.progress = Math.clamp(progress, 0, 1);
        draw();
    }

    public void setRunning(boolean running) {
        this.running = running;
        draw();
    }

    private void draw() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        if (running) {
            streamPhase = (streamPhase + 0.12) % 1;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);
        double centerX = width / 2;
        double top = 18;
        double bottom = height - 18;
        double middle = height / 2;
        double radius = Math.min(width * 0.34, height * 0.29);

        gc.setFill(Color.web("#111923", 0.72));
        glassPath(gc, centerX, top, middle, bottom, radius);
        gc.fill();

        drawSand(gc, centerX, top, middle, bottom, radius);

        gc.setStroke(Color.web("#8190a1", 0.65));
        gc.setLineWidth(1.5);
        glassPath(gc, centerX, top, middle, bottom, radius);
        gc.stroke();

        gc.setStroke(Color.web("#ffffff", 0.12));
        gc.setLineWidth(2);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(centerX - radius + 12, top + 15, centerX - radius + 12, top + 42);
        gc.strokeLine(centerX + radius - 12, bottom - 42, centerX + radius - 12, bottom - 15);

        gc.setStroke(Color.web("#b58b53"));
        gc.setLineWidth(8);
        gc.strokeLine(centerX - radius - 8, top, centerX + radius + 8, top);
        gc.strokeLine(centerX - radius - 8, bottom, centerX + radius + 8, bottom);
        gc.setStroke(Color.web("#e2bb7e"));
        gc.setLineWidth(2);
        gc.strokeLine(centerX - radius - 5, top - 2, centerX + radius + 5, top - 2);
        gc.strokeLine(centerX - radius - 5, bottom - 2, centerX + radius + 5, bottom - 2);
    }

    private void drawSand(GraphicsContext gc, double centerX, double top, double middle,
                          double bottom, double radius) {
        Color sand = Color.web("#d9aa62");
        double topSurface = top + 5 + (middle - top - 8) * progress;

        gc.save();
        topBulbPath(gc, centerX, top, middle, radius);
        gc.clip();
        gc.setFill(sand);
        gc.fillRect(centerX - radius, topSurface, radius * 2, middle - topSurface + 2);
        gc.setFill(Color.web("#f0cb8d"));
        gc.fillRect(centerX - radius, topSurface, radius * 2, 2);
        gc.restore();

        double bottomSurface = bottom - 4 - (bottom - middle - 8) * progress;
        gc.save();
        bottomBulbPath(gc, centerX, middle, bottom, radius);
        gc.clip();
        gc.setFill(sand);
        gc.fillRect(centerX - radius, bottomSurface, radius * 2, bottom - bottomSurface);
        double moundWidth = radius * (0.35 + progress * 0.5);
        gc.fillPolygon(new double[]{centerX - moundWidth, centerX, centerX + moundWidth},
                new double[]{bottom - 4, Math.max(middle, bottomSurface - 16), bottom - 4}, 3);
        gc.restore();

        if (running && progress < 1) {
            gc.setStroke(Color.web("#e8be7a"));
            gc.setLineWidth(1.4);
            gc.strokeLine(centerX, middle - 2, centerX, bottomSurface - 3);
            gc.setFill(Color.web("#f5d79f"));
            for (int grain = 0; grain < 5; grain++) {
                double phase = (streamPhase + grain * 0.2) % 1;
                double y = middle + phase * Math.max(0, bottomSurface - middle - 4);
                gc.fillOval(centerX - 1.2, y, 2.4, 2.4);
            }
        }
    }

    private void glassPath(GraphicsContext gc, double centerX, double top, double middle,
                           double bottom, double radius) {
        gc.beginPath();
        gc.moveTo(centerX - radius, top);
        gc.bezierCurveTo(centerX - radius, top + (middle - top) * 0.45,
                centerX - radius * 0.35, middle - (middle - top) * 0.2, centerX, middle);
        gc.bezierCurveTo(centerX + radius * 0.35, middle + (bottom - middle) * 0.2,
                centerX + radius, bottom - (bottom - middle) * 0.45, centerX + radius, bottom);
        gc.lineTo(centerX - radius, bottom);
        gc.bezierCurveTo(centerX - radius, bottom - (bottom - middle) * 0.45,
                centerX - radius * 0.35, middle + (bottom - middle) * 0.2, centerX, middle);
        gc.bezierCurveTo(centerX + radius * 0.35, middle - (middle - top) * 0.2,
                centerX + radius, top + (middle - top) * 0.45, centerX + radius, top);
        gc.closePath();
    }

    private void topBulbPath(GraphicsContext gc, double centerX, double top, double middle,
                             double radius) {
        gc.beginPath();
        gc.moveTo(centerX - radius, top);
        gc.lineTo(centerX + radius, top);
        gc.bezierCurveTo(centerX + radius, top + (middle - top) * 0.45,
                centerX + radius * 0.35, middle - (middle - top) * 0.2, centerX, middle);
        gc.bezierCurveTo(centerX - radius * 0.35, middle - (middle - top) * 0.2,
                centerX - radius, top + (middle - top) * 0.45, centerX - radius, top);
        gc.closePath();
    }

    private void bottomBulbPath(GraphicsContext gc, double centerX, double middle, double bottom,
                                double radius) {
        gc.beginPath();
        gc.moveTo(centerX, middle);
        gc.bezierCurveTo(centerX + radius * 0.35, middle + (bottom - middle) * 0.2,
                centerX + radius, bottom - (bottom - middle) * 0.45, centerX + radius, bottom);
        gc.lineTo(centerX - radius, bottom);
        gc.bezierCurveTo(centerX - radius, bottom - (bottom - middle) * 0.45,
                centerX - radius * 0.35, middle + (bottom - middle) * 0.2, centerX, middle);
        gc.closePath();
    }
}
