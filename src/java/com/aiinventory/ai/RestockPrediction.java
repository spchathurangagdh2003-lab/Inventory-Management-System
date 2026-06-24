package com.aiinventory.ai;

public class RestockPrediction {

    public int predictRestockQuantity(int currentStock,
                                      int reorderLevel,
                                      int totalSold) {

        int recommendedQty;

        if (totalSold >= 100) {

            recommendedQty = reorderLevel * 5;

        } else if (totalSold >= 50) {

            recommendedQty = reorderLevel * 4;

        } else if (totalSold >= 20) {

            recommendedQty = reorderLevel * 3;

        } else {

            recommendedQty = reorderLevel * 2;
        }

        if (currentStock <= 0) {
            recommendedQty = recommendedQty + reorderLevel;
        }

        return recommendedQty;
    }

    public String getRestockMessage(String productName,
                                    int currentStock,
                                    int reorderLevel,
                                    int totalSold) {

        if (currentStock <= 0) {

            return productName
                    + " is out of stock. Immediate restocking is required.";

        } else if (currentStock <= reorderLevel) {

            return productName
                    + " stock is below reorder level. Current stock: "
                    + currentStock;

        } else if (totalSold >= 50) {

            return productName
                    + " has high sales demand. Total sold: "
                    + totalSold;

        } else {

            return productName
                    + " stock level is currently acceptable.";
        }
    }

    public String getRestockStatus(int currentStock,
                                   int reorderLevel,
                                   int totalSold) {

        if (currentStock <= 0) {

            return "OUT_OF_STOCK";

        } else if (currentStock <= reorderLevel) {

            return "RESTOCK_REQUIRED";

        } else if (totalSold >= 50) {

            return "HIGH_DEMAND";

        } else {

            return "NORMAL";
        }
    }

    public String getRecommendation(int currentStock,
                                    int reorderLevel,
                                    int totalSold) {

        int recommendedQty =
                predictRestockQuantity(
                        currentStock,
                        reorderLevel,
                        totalSold
                );

        String status =
                getRestockStatus(
                        currentStock,
                        reorderLevel,
                        totalSold
                );

        if ("OUT_OF_STOCK".equals(status)) {

            return "Order immediately. Recommended quantity: "
                    + recommendedQty
                    + " units.";

        } else if ("RESTOCK_REQUIRED".equals(status)) {

            return "Restock soon. Recommended quantity: "
                    + recommendedQty
                    + " units.";

        } else if ("HIGH_DEMAND".equals(status)) {

            return "Increase safety stock. Recommended quantity: "
                    + recommendedQty
                    + " units.";

        } else {

            return "No immediate restock needed.";
        }
    }

    public int estimateDaysLeft(int currentStock,
                                int totalSold,
                                int days) {

        if (days <= 0 || totalSold <= 0) {
            return 999;
        }

        double averageDailySales =
                (double) totalSold / days;

        if (averageDailySales <= 0) {
            return 999;
        }

        return (int) Math.round(
                currentStock / averageDailySales
        );
    }
}