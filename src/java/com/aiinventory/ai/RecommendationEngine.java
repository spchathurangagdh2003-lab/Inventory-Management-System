package com.aiinventory.ai;

public class RecommendationEngine {

    public String getStockRecommendation(int currentStock,
                                         int reorderLevel) {

        if (currentStock <= 0) {

            return "Product is out of stock. Place an urgent purchase order.";

        } else if (currentStock <= reorderLevel) {

            return "Stock is low. Restock this product soon.";

        } else if (currentStock > reorderLevel * 5) {

            return "Stock level is high. Avoid over-purchasing.";

        } else {

            return "Stock level is healthy.";
        }
    }

    public String getSalesRecommendation(int totalSold) {

        if (totalSold >= 50) {

            return "Product has high demand. Increase stock and monitor sales regularly.";

        } else if (totalSold <= 5) {

            return "Product has low demand. Use promotions or discounts.";

        } else {

            return "Product sales are normal. Continue current strategy.";
        }
    }

    public String getProfitRecommendation(double profit) {

        if (profit >= 50000) {

            return "Profit performance is excellent. Maintain current sales strategy.";

        } else if (profit >= 10000) {

            return "Profit performance is good. Continue monitoring expenses.";

        } else if (profit > 0) {

            return "Profit is low. Review pricing and product cost.";

        } else {

            return "No profit detected. Check sales, cost price, and discount strategy.";
        }
    }

    public String getTrendRecommendation(String trend) {

        if ("INCREASING".equals(trend)) {

            return "Sales are increasing. Prepare additional stock for future demand.";

        } else if ("DECREASING".equals(trend)) {

            return "Sales are decreasing. Consider promotions and review product pricing.";

        } else if ("STABLE".equals(trend)) {

            return "Sales are stable. Maintain current inventory strategy.";

        } else {

            return "Not enough trend data. Continue collecting sales records.";
        }
    }

    public String getDemandRecommendation(String demandLevel) {

        if ("HIGH_DEMAND".equals(demandLevel)) {

            return "High demand expected. Increase purchasing and maintain safety stock.";

        } else if ("MEDIUM_DEMAND".equals(demandLevel)) {

            return "Medium demand expected. Keep normal stock levels.";

        } else if ("LOW_DEMAND".equals(demandLevel)) {

            return "Low demand expected. Avoid overstocking.";

        } else {

            return "No demand detected. Restock only when sales increase.";
        }
    }

    public String getGeneralBusinessSuggestion(int lowStockCount,
                                               int deadStockCount,
                                               double monthlySales) {

        if (lowStockCount > 10) {

            return "Many products are low in stock. Review inventory purchasing immediately.";

        } else if (deadStockCount > 5) {

            return "Several products are not selling. Apply discounts or remove dead stock.";

        } else if (monthlySales > 100000) {

            return "Monthly sales are strong. Focus on fast-moving products.";

        } else {

            return "Business condition is normal. Continue monitoring inventory and sales.";
        }
    }
}