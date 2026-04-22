package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.utils.QRCodeGenerator;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class OrderLabelController {

    @FXML private VBox printableLabel;
    @FXML private ImageView qrCodeImage;
    @FXML private Label orderIdLabel;
    @FXML private Label addressLabel;

    private Order currentOrder;
    private String companyAddress;

    @FXML
    public void initialize() {
        // Load the company address from your config file
        try (InputStream input = getClass().getResourceAsStream("/config.properties")) {
            Properties props = new Properties();
            if (input != null) {
                props.load(input);
                companyAddress = props.getProperty("company.address", "Default Company Address\n123 Health Way");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void setOrderData(Order order, boolean isReturnLabel) {
        this.currentOrder = order;

        if (isReturnLabel) {
            addressLabel.setText(companyAddress);
        } else {
            addressLabel.setText(order.getAddress());
        }

        String orderIdStr = String.valueOf(order.getID());
        orderIdLabel.setText("Order ID: " + orderIdStr);

        Image qrCode = QRCodeGenerator.generateQRCode("ORDER:" + orderIdStr, 200, 200);
        qrCodeImage.setImage(qrCode);
    }


    public void onBackClicked(ActionEvent actionEvent) throws IOException {

        if (UserSession.getInstance().getUser().isAdmin()) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/update-order-view.fxml"));
            javafx.scene.Parent root = loader.load();
            UpdateOrderController controller = loader.getController();
            controller.setOrderData(currentOrder);

            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) orderIdLabel.getScene().getWindow();
            stage.setScene(scene);
        }
        else{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("user-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) orderIdLabel.getScene().getWindow()).setScene(scene);
        }

    }
}