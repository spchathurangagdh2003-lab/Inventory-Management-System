package com.aiinventory.ai;

public class DemandForecast {

    public int forecastNextWeekDemand(int totalSold,
                                      int numberOfDays) {

        if (totalSold <= 0 || numberOfDays <= 0) {
            return 0;
        }

        double averageDailySales = (double) totalSold / numberOfDays;

        return (int) Math.ceil(averageDailySales * 7);
    }

    public int forecastNextMonthDemand(int totalSold,
                                       int numberOfDays) {

        if (totalSold <= 0 || numberOfDays <= 0) {
            return 0;
        }

        double averageDailySales = (double) totalSold / numberOfDays;

        return (int) Math.ceil(averageDailySales * 30);
    }

    public int estimateDaysLeft(int currentStock,
                                int totalSold,
                                int numberOfDays) {

        if (currentStock <= 0) {
            return 0;
        }

        if (totalSold <= 0 || numberOfDays <= 0) {
            return 999;
        }

        double averageDailySales = (double) totalSold / numberOfDays;

        if (averageDailySales <= 0) {
            return 999;
        }

        return (int) Math.ceil(currentStock / averageDailySales);
    }

    public int calculateRecommendedRestockQuantity(int currentStock,
                                                   int reorderLevel,
                                                   int totalSold,
                                                   int numberOfDays) {

        int forecastNextMonth =
                forecastNextMonthDemand(totalSold, numberOfDays);

        int safetyStock = reorderLevel * 2;

        int recommendedQuantity =
                (forecastNextMonth + safetyStock) - currentStock;

        if (recommendedQuantity < reorderLevel) {
            recommendedQuantity = reorderLevel;
        }

        return recommendedQuantity;
    }

    public String getDemandLevel(int forecastQuantity) {

        if (forecastQuantity >= 100) {
            return "HIGH_DEMAND";

        } else if (forecastQuantity >= 30) {
            return "MEDIUM_DEMAND";

        } else if (forecastQuantity > 0) {
            return "LOW_DEMAND";

        } else {
            return "NO_DEMAND";
        }
    }

    public String getDemandMessage(String productName,
                                   int forecastQuantity) {

        String level = getDemandLevel(forecastQuantity);

        if ("HIGH_DEMAND".equals(level)) {
            return productName
                    + " is expected to have high demand next month.";

        } else if ("MEDIUM_DEMAND".equals(level)) {
            return productName
                    + " is expected to have medium demand next month.";

        } else if ("LOW_DEMAND".equals(level)) {
            return productName
                    + " is expected to have low demand next month.";

        } else {
            return productName
                    + " has no clear demand forecast.";
        }
    }

    public String getStockOutMessage(String productName,
                                     int daysLeft) {

        if (daysLeft == 0) {
            return productName + " is already out of stock.";

        } else if (daysLeft <= 5) {
            return productName + " may run out within "
                    + daysLeft + " days.";

        } else if (daysLeft <= 14) {
            return productName + " may need restocking soon. Estimated days left: "
                    + daysLeft;

        } else if (daysLeft == 999) {
            return productName + " has no clear stock-out prediction.";

        } else {
            return productName + " stock is enough for about "
                    + daysLeft + " days.";
        }
    }

    public String getRecommendation(int forecastQuantity) {

        String level = getDemandLevel(forecastQuantity);

        if ("HIGH_DEMAND".equals(level)) {
            return "Increase purchasing and maintain safety stock.";

        } else if ("MEDIUM_DEMAND".equals(level)) {
            return "Keep normal stock level and monitor sales.";

        } else if ("LOW_DEMAND".equals(level)) {
            return "Avoid overstocking this product.";

        } else {
            return "Do not restock unless demand increases.";
        }
    }
}