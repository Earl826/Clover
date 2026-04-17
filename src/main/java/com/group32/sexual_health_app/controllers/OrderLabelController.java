package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.utils.QRCodeGenerator;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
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
            String userAddress = order.getOrderedBy().getAddress();
            addressLabel.setText(userAddress != null ? userAddress : "No address provided.");
        }

        String orderIdStr = String.valueOf(order.getID());
        orderIdLabel.setText("Order ID: " + orderIdStr);

        Image qrCode = QRCodeGenerator.generateQRCode("ORDER:" + orderIdStr, 200, 200);
        qrCodeImage.setImage(qrCode);
    }


}