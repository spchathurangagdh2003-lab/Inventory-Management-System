package com.aiinventory.ai;

public class ProductAnalyzer {

    public String getProductStatus(int totalSold) {

        if (totalSold == 0) {
            return "DEAD_STOCK";

        } else if (totalSold >= 50) {
            return "FAST_MOVING";

        } else if (totalSold <= 5) {
            return "SLOW_MOVING";

        } else {
            return "NORMAL";
        }
    }

    public String getProductStatusLabel(int totalSold) {

        String status = getProductStatus(totalSold);

        if ("DEAD_STOCK".equals(status)) {
            return "Dead Stock";

        } else if ("FAST_MOVING".equals(status)) {
            return "Fast Moving Product";

        } else if ("SLOW_MOVING".equals(status)) {
            return "Slow Moving Product";

        } else {
            return "Normal Product";
        }
    }

    public String getProductMessage(String productName,
                                    int totalSold) {

        String status = getProductStatus(totalSold);

        if ("DEAD_STOCK".equals(status)) {
            return productName + " has no sales records and may be dead stock.";

        } else if ("FAST_MOVING".equals(status)) {
            return productName + " is selling very fast. Total sold: " + totalSold;

        } else if ("SLOW_MOVING".equals(status)) {
            return productName + " has low sales movement. Total sold: " + totalSold;

        } else {
            return productName + " has normal sales performance. Total sold: " + totalSold;
        }
    }

    public String getRecommendation(int totalSold) {

        String status = getProductStatus(totalSold);

        if ("DEAD_STOCK".equals(status)) {
            return "Apply discount, promotion, or avoid restocking this product.";

        } else if ("FAST_MOVING".equals(status)) {
            return "Increase stock level and monitor weekly demand.";

        } else if ("SLOW_MOVING".equals(status)) {
            return "Use discounts, promotions, or reduce future purchasing.";

        } else {
            return "Maintain current stock level.";
        }
    }

    public boolean isDeadStock(int totalSold) {
        return totalSold == 0;
    }

    public boolean isFastMoving(int totalSold) {
        return totalSold >= 50;
    }

    public boolean isSlowMoving(int totalSold) {
        return totalSold > 0 && totalSold <= 5;
    }

    public String getDeadStockMessage(String productName) {
        return productName + " has no sales records and may be dead stock.";
    }

    public String getDeadStockRecommendation() {
        return "Apply discount, promotion, or avoid restocking this product.";
    }
}