package com.group32.sexual_health_app.controllers;

import com.github.sarxos.webcam.Webcam;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class QRScannerController {

    @FXML private ImageView cameraView;
    @FXML private Label statusLabel;

    private Webcam webcam;
    private volatile boolean isScanning = false;
    private volatile boolean isCancelled = false; // Add this!
    private Thread scannerThread;



    @FXML
    public void initialize() {
        new Thread(() -> {
            webcam = Webcam.getDefault();
            if (webcam != null) {
                webcam.setViewSize(new Dimension(640, 480));
                webcam.open();

                if (isCancelled) {
                    webcam.close();
                    return;
                }

                isScanning = true;
                Platform.runLater(() -> statusLabel.setText("Align QR Code within the frame."));
                startScanning();
            } else {
                Platform.runLater(() -> statusLabel.setText("Error: No webcam found!"));
            }
        }).start();
    }

    private void startScanning() {
        scannerThread = new Thread(() -> {
            MultiFormatReader reader = new MultiFormatReader();

            while (isScanning) {
                try {
                    BufferedImage image = webcam.getImage();
                    if (image != null) {
                        Image fxImage = SwingFXUtils.toFXImage(image, null);
                        Platform.runLater(() -> cameraView.setImage(fxImage));

                        LuminanceSource source = new BufferedImageLuminanceSource(image);
                        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                        try {
                            Result result = reader.decode(bitmap);
                            if (result != null) {
                                String qrText = result.getText();

                                if (qrText.startsWith("ORDER:")) {
                                    isScanning = false;
                                    int orderId = Integer.parseInt(qrText.split(":")[1]);

                                    Platform.runLater(() -> {
                                        statusLabel.setText("Found Order ID: " + orderId + "\nFetching from database...");
                                        processScannedOrder(orderId);
                                    });
                                }
                            }
                        } catch (NotFoundException e) {}
                    }
                    Thread.sleep(50);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (webcam != null) {
                webcam.close();
            }
        });

        scannerThread.setDaemon(true);
        scannerThread.start();
    }

    private void processScannedOrder(int orderId) {
        OrderService.getInstance().getOrderById(orderId).thenAccept(order -> {
            Platform.runLater(() -> {
                if (order != null) {
                    openUpdateOrderView(order);
                } else {
                    statusLabel.setText("Error: Order " + orderId + " not found in database!");
                    isScanning = true;
                    startScanning();
                }
            });
        });
    }

    private void openUpdateOrderView(Order order) {
        try {
            FXMLLoader loader = new FXMLLoader(SexualHealthApp.class.getResource("update-order-view.fxml"));
            Parent root = loader.load();

            UpdateOrderController controller = loader.getController();
            controller.setOrderData(order);

            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Failed to load order screen.");
        }
    }

    @FXML
    public void onCancelClick(ActionEvent event) {
        isCancelled = true;
        isScanning = false;

        if (webcam != null) {
            new Thread(() -> {
                if (webcam.isOpen()) {
                    webcam.close();
                }
            }).start();
        }

        try {
            FXMLLoader loader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}