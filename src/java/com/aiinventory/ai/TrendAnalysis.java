package com.aiinventory.ai;

public class TrendAnalysis {

    public String analyzeTrend(double currentSales,
                               double previousSales) {

        if (currentSales > previousSales) {
            return "INCREASING";

        } else if (currentSales < previousSales) {
            return "DECREASING";

        } else {
            return "STABLE";
        }
    }

    public String getTrendMessage(double currentSales,
                                  double previousSales) {

        String trend = analyzeTrend(currentSales, previousSales);

        if ("INCREASING".equals(trend)) {

            double percentage =
                    calculateGrowthPercentage(currentSales, previousSales);

            return "Sales are increasing by "
                    + String.format("%.2f", percentage)
                    + "% compared to the previous period.";

        } else if ("DECREASING".equals(trend)) {

            double percentage =
                    calculateGrowthPercentage(previousSales, currentSales);

            return "Sales are decreasing by "
                    + String.format("%.2f", percentage)
                    + "% compared to the previous period.";

        } else {
            return "Sales are stable compared to the previous period.";
        }
    }

    public String getRecommendation(double currentSales,
                                    double previousSales) {

        String trend = analyzeTrend(currentSales, previousSales);

        if ("INCREASING".equals(trend)) {
            return "Maintain stock levels and prepare for higher demand.";

        } else if ("DECREASING".equals(trend)) {
            return "Review promotions, pricing, and slow-moving products.";

        } else {
            return "Continue current sales strategy.";
        }
    }

    public double calculateGrowthPercentage(double higherValue,
                                            double lowerValue) {

        if (lowerValue <= 0) {
            return higherValue > 0 ? 100.0 : 0.0;
        }

        return ((higherValue - lowerValue) / lowerValue) * 100;
    }

    public String analyzeDailyTrend(double todaySales,
                                    double yesterdaySales) {

        return getTrendMessage(todaySales, yesterdaySales);
    }

    public String analyzeWeeklyTrend(double currentWeekSales,
                                     double previousWeekSales) {

        return getTrendMessage(currentWeekSales, previousWeekSales);
    }

    public String analyzeMonthlyTrend(double currentMonthSales,
                                      double previousMonthSales) {

        return getTrendMessage(currentMonthSales, previousMonthSales);
    }

    public double predictNextPeriodSales(double currentSales,
                                         double previousSales) {

        String trend = analyzeTrend(currentSales, previousSales);

        if ("INCREASING".equals(trend)) {

            double growth =
                    calculateGrowthPercentage(currentSales, previousSales);

            return currentSales + (currentSales * growth / 100);

        } else if ("DECREASING".equals(trend)) {

            double drop =
                    calculateGrowthPercentage(previousSales, currentSales);

            return currentSales - (currentSales * drop / 100);

        } else {
            return currentSales;
        }
    }

    public String getFuturePredictionMessage(double currentSales,
                                             double previousSales) {

        double predictedSales =
                predictNextPeriodSales(currentSales, previousSales);

        return "Predicted next period sales value is approximately Rs. "
                + String.format("%.2f", predictedSales) + ".";
    }

    public String analyzeWeekendDemand(int weekdaySales,
                                       int weekendSales) {

        if (weekendSales > weekdaySales) {
            return "Sales are higher during weekends.";

        } else if (weekendSales < weekdaySales) {
            return "Sales are higher during weekdays.";

        } else {
            return "Sales are balanced between weekdays and weekends.";
        }
    }

    public boolean hasSuddenSalesDrop(double currentSales,
                                      double previousSales) {

        if (previousSales <= 0) {
            return false;
        }

        double dropPercentage =
                ((previousSales - currentSales) / previousSales) * 100;

        return dropPercentage >= 50;
    }

    public String getSuddenDropMessage(double currentSales,
                                       double previousSales) {

        if (hasSuddenSalesDrop(currentSales, previousSales)) {
            return "Sudden sales drop detected. Sales decreased by more than 50%.";
        }

        return null;
    }
}