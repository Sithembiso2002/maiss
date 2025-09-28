package com.whiteboard;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Controller {
    @FXML private Canvas canvas;
    @FXML private ColorPicker colorPicker;
    @FXML private Slider brushSize;
    @FXML private Button clearBtn;
    @FXML private Button undoBtn;
    @FXML private Button addTextBtn;
    @FXML private Button insertImageBtn;
    @FXML private Button insertMediaBtn;
    @FXML private Button savePngBtn;
    @FXML private Pane layerPane;
    @FXML private Label statusLabel;

    @FXML private Button penBtn;
    @FXML private Button eraserBtn;
    @FXML private Button notesBtn;
    @FXML private Canvas whiteboard;
    @FXML private VBox mediaPanel;

    private boolean eraserMode = false;



    private GraphicsContext gc;
    private boolean drawing = false;
    private List<javafx.scene.Node> addedNodes = new ArrayList<>();
    private List<WritableImage> historyImages = new ArrayList<>();

    private MediaPlayer mediaPlayer;

    @FXML
    public void initialize() {
        gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(4);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.setStroke(Color.BLUEVIOLET);
        colorPicker.setValue(Color.BLACK);
        brushSize.setValue(4);
        setupCanvasHandlers();
        saveHistory();

        notesBtn.setOnAction(e -> {
            TextArea note = new TextArea("New Note");
            note.setPrefRowCount(5);
            ((VBox) notesBtn.getParent()).getChildren().add(note);
        });

        gc = canvas.getGraphicsContext2D();

        gc.setLineWidth(brushSize.getValue());

        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.stroke();
        });

        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            gc.setLineWidth(brushSize.getValue());
            if (eraserMode) {
                gc.setStroke(Color.WHITE);
            } else {
                gc.setStroke(colorPicker.getValue());
            }
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });

        penBtn.setOnAction(e -> eraserMode = false);

        eraserBtn.setOnAction(e -> eraserMode = true);




    }

    private void setupCanvasHandlers() {
        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            drawing = true;
            gc.beginPath();
            gc.moveTo(e.getX(), e.getY());
            gc.stroke();
        });
        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if (!drawing) return;
            gc.setStroke(colorPicker.getValue());
            gc.setLineWidth(brushSize.getValue());
            gc.lineTo(e.getX(), e.getY());
            gc.stroke();
        });
        canvas.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            drawing = false;
            saveHistory();
        });
    }

    @FXML
    void onClear(ActionEvent event) {
        gc.clearRect(0,0,canvas.getWidth(),canvas.getHeight());
        layerPane.getChildren().removeIf(n -> n != canvas);
        addedNodes.clear();
        saveHistory();
        statusLabel.setText("Cleared");
    }

    @FXML
    void onUndo(ActionEvent event) {
        if (historyImages.size() <= 1) {
            statusLabel.setText("Nothing to undo");
            return;
        }
        historyImages.remove(historyImages.size()-1);
        WritableImage last = historyImages.get(historyImages.size()-1);
        gc.clearRect(0,0,canvas.getWidth(),canvas.getHeight());
        gc.drawImage(last, 0, 0);
        if (!addedNodes.isEmpty()) {
            javafx.scene.Node node = addedNodes.remove(addedNodes.size()-1);
            layerPane.getChildren().remove(node);
        }
        statusLabel.setText("Undone");
    }

    @FXML
    void onAddText(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Add text to whiteboard");
        dialog.setContentText("Enter text:");
        dialog.showAndWait().ifPresent(text -> {
            Label lbl = new Label(text);
            lbl.setFont(new Font(22));
            lbl.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-padding: 6px;");
            makeDraggable(lbl);
            layerPane.getChildren().add(lbl);
            addedNodes.add(lbl);
            saveHistory();
            statusLabel.setText("Text added");
        });
    }

    @FXML
    void onInsertImage(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Image");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png","*.jpg","*.jpeg","*.gif")
        );
        File f = chooser.showOpenDialog(getStage());
        if (f == null) return;
        javafx.scene.image.Image img = new javafx.scene.image.Image(f.toURI().toString());
        javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
        iv.setPreserveRatio(true);
        iv.setFitWidth(400);

        makeDraggable(iv);
        layerPane.getChildren().add(iv);
        addedNodes.add(iv);
        saveHistory();
        statusLabel.setText("Image inserted");
    }

    @FXML
    void onInsertMedia(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Audio/Video");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Media Files", "*.mp3","*.mp4","*.m4a","*.wav","*.aac","*.flv","*.mkv","*.mov")
        );
        File f = chooser.showOpenDialog(getStage());
        if (f == null) return;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        try {
            Media media = new Media(f.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            MediaControl control = new MediaControl(mediaPlayer);
            makeDraggable(control);
            layerPane.getChildren().add(control);
            addedNodes.add(control);
            mediaPlayer.play();
            saveHistory();
            statusLabel.setText("Media playing");
        } catch (Exception ex) {
            ex.printStackTrace();
            statusLabel.setText("Error loading media: " + ex.getMessage());
        }
    }

    @FXML
    void onSavePng(ActionEvent event) {
        WritableImage wi = new WritableImage((int)canvas.getWidth(), (int)canvas.getHeight());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        layerPane.snapshot(params, wi);
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Whiteboard PNG");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Files","*.png"));
        File out = chooser.showSaveDialog(getStage());
        if (out == null) return;
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(wi, null), "png", out);
            statusLabel.setText("Saved: " + out.getName());
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Save failed: " + e.getMessage());
        }
    }

    private Stage getStage() {
        return (Stage) canvas.getScene().getWindow();
    }

    private void makeDraggable(javafx.scene.Node node) {
        final Delta dragDelta = new Delta();
        node.setOnMousePressed(e -> {
            dragDelta.x = node.getLayoutX() - e.getSceneX();
            dragDelta.y = node.getLayoutY() - e.getSceneY();
            node.toFront();
        });
        node.setOnMouseDragged(e -> {
            node.setLayoutX(e.getSceneX() + dragDelta.x);
            node.setLayoutY(e.getSceneY() + dragDelta.y);
        });
        node.setOnScroll(e -> {
            double factor = e.getDeltaY() > 0 ? 1.1 : 0.9;
            node.setScaleX(node.getScaleX() * factor);
            node.setScaleY(node.getScaleY() * factor);
        });
    }

    private void saveHistory() {
        WritableImage snapshot = new WritableImage((int)canvas.getWidth(), (int)canvas.getHeight());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        layerPane.snapshot(params, snapshot);
        historyImages.add(snapshot);
        if (historyImages.size() > 50) historyImages.remove(0);
    }

    private static class Delta { double x,y; }

}
