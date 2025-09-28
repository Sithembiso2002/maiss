package com.whiteboard;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

public class MediaControl extends VBox {
    private final MediaPlayer player;
    private final MediaView mediaView;
    private final Button playBtn = new Button("Play");
    private final Button closeBtn = new Button("Close");
    private final Slider timeSlider = new Slider();
    private final Slider volSlider = new Slider();

    public MediaControl(MediaPlayer player) {
        this.player = player;
        this.mediaView = new MediaView(player);

        setSpacing(6);
        getStyleClass().add("media-control");

        // --- FIXED SIZE for video ---
        mediaView.setPreserveRatio(true);
        mediaView.setFitWidth(640);   // fixed width
        mediaView.setFitHeight(360);  // fixed height

        // --- Styling hooks ---
        playBtn.getStyleClass().add("play-button");
        closeBtn.getStyleClass().add("close-button");
        timeSlider.getStyleClass().add("time-slider");
        volSlider.getStyleClass().add("volume-slider");

        // --- Control bar ---
        HBox row = new HBox(6, playBtn, timeSlider, volSlider, closeBtn);
        row.setAlignment(Pos.CENTER_LEFT);

        // --- Layout ---
        getChildren().addAll(mediaView, row);

        // Play/Pause
        playBtn.setOnAction(e -> {
            MediaPlayer.Status s = player.getStatus();
            if (s == MediaPlayer.Status.PLAYING) {
                player.pause();
                playBtn.setText("Play");
            } else {
                player.play();
                playBtn.setText("Pause");
            }
        });

        // Close → stop + dispose + remove
        closeBtn.setOnAction(e -> {
            player.stop();
            player.dispose();
            getChildren().clear();
        });

        // Volume
        volSlider.setMin(0);
        volSlider.setMax(1);
        volSlider.setValue(0.5);
        player.volumeProperty().bind(volSlider.valueProperty());

        // Time slider sync
        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!timeSlider.isValueChanging()) {
                Duration tot = player.getTotalDuration();
                if (tot != null && !tot.isUnknown()) {
                    timeSlider.setValue(newTime.toMillis() / tot.toMillis() * 100.0);
                }
            }
        });

        // Scrubbing
        timeSlider.valueChangingProperty().addListener((obs, was, isNow) -> {
            if (!isNow) {
                Duration tot = player.getTotalDuration();
                if (tot != null && !tot.isUnknown()) {
                    double pos = timeSlider.getValue() / 100.0;
                    player.seek(tot.multiply(pos));
                }
            }
        });

        // End of media → pause (don’t close automatically)
        player.setOnEndOfMedia(() -> {
            player.pause();
            playBtn.setText("Replay");
        });

        setOnMouseClicked((MouseEvent e) -> this.toFront());
    }

    public MediaView getMediaView() {
        return mediaView;
    }
}
