package com.aiinventory.ai;

import java.util.ArrayList;
import java.util.List;

public class AlertGenerator {

    public String generateLowStockAlert(String productName,
                                        int currentStock,
                                        int reorderLevel) {

        if (currentStock > 0 && currentStock <= reorderLevel) {
            return productName + " stock is low. Current stock: "
                    + currentStock + ". Reorder level: " + reorderLevel;
        }

        return null;
    }

    public String generateOutOfStockAlert(String productName,
                                          int currentStock) {

        if (currentStock <= 0) {
            return productName + " is out of stock. Immediate restocking is required.";
        }

        return null;
    }

    public String generateOverStockAlert(String productName,
                                         int currentStock,
                                         int reorderLevel) {

        if (reorderLevel > 0 && currentStock >= reorderLevel * 10) {
            return productName + " has overstock. Current stock: "
                    + currentStock + ". Consider reducing future purchases.";
        }

        return null;
    }

    public String generateExpiryAlert(String productName,
                                      int daysRemaining) {

        if (daysRemaining >= 0 && daysRemaining <= 30) {
            return productName + " will expire in "
                    + daysRemaining + " days.";
        }

        return null;
    }

    public String generateDeadStockAlert(String productName,
                                         int totalSold) {

        if (totalSold == 0) {
            return productName + " has no sales records. Consider discount or promotion.";
        }

        return null;
    }

    public String generateHighDemandAlert(String productName,
                                          int totalSold) {

        if (totalSold >= 50) {
            return productName + " has high demand. Total sold: "
                    + totalSold + ". Increase safety stock.";
        }

        return null;
    }

    public String generateSalesDropAlert(String productName,
                                         int previousSales,
                                         int currentSales) {

        if (previousSales > 0 && currentSales < previousSales / 2) {
            return productName + " sales dropped significantly. Previous: "
                    + previousSales + ", Current: " + currentSales;
        }

        return null;
    }

    public List<String> generateAllAlerts(String productName,
                                          int currentStock,
                                          int reorderLevel,
                                          int totalSold,
                                          int daysRemaining) {

        List<String> alerts = new ArrayList<String>();

        addIfNotNull(alerts, generateOutOfStockAlert(productName, currentStock));
        addIfNotNull(alerts, generateLowStockAlert(productName, currentStock, reorderLevel));
        addIfNotNull(alerts, generateOverStockAlert(productName, currentStock, reorderLevel));
        addIfNotNull(alerts, generateExpiryAlert(productName, daysRemaining));
        addIfNotNull(alerts, generateDeadStockAlert(productName, totalSold));
        addIfNotNull(alerts, generateHighDemandAlert(productName, totalSold));

        return alerts;
    }

    private void addIfNotNull(List<String> alerts, String message) {
        if (message != null && !message.trim().isEmpty()) {
            alerts.add(message);
        }
    }
}