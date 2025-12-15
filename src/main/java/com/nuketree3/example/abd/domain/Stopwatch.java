package com.nuketree3.example.abd.domain;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;

public class Stopwatch {
    private Timeline timeline;
    private long startTime;
    private long elapsedTime;
    private boolean isRunning;

    // Для привязки к UI
    private StringProperty displayTime = new SimpleStringProperty("00:00:00.000");

    public Stopwatch() {
        timeline = new Timeline(
                new KeyFrame(Duration.millis(10), event -> updateDisplay())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() {
        if (!isRunning) {
            startTime = System.currentTimeMillis() - elapsedTime;
            timeline.play();
            isRunning = true;
        }
    }

    public void pause() {
        if (isRunning) {
            timeline.pause();
            elapsedTime = System.currentTimeMillis() - startTime;
            isRunning = false;
        }
    }

    public void reset() {
        timeline.stop();
        elapsedTime = 0;
        isRunning = false;
        displayTime.set("00:00:00.000");
    }

    private void updateDisplay() {
        elapsedTime = System.currentTimeMillis() - startTime;
        displayTime.set(formatTime(elapsedTime));
    }

    private String formatTime(long millis) {
        long hours = millis / 3600000;
        long minutes = (millis % 3600000) / 60000;
        long seconds = (millis % 60000) / 1000;
        long ms = millis % 1000;

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);
    }

    // Для привязки к UI
    public StringProperty displayTimeProperty() {
        return displayTime;
    }

    public long getElapsedMillis() {
        return elapsedTime;
    }

    public boolean isRunning() {
        return isRunning;
    }
}