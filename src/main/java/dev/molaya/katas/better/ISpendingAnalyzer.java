package dev.molaya.katas.better;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import dev.molaya.katas.better.model.Category;
import dev.molaya.katas.better.model.CategoryAlert;
import dev.molaya.katas.better.model.Money;
import dev.molaya.katas.better.model.Payment;

/**
 * Class with single responsibility: spending analysis.
 * Calculates totals by category and detects unusual spending.
 */
public interface ISpendingAnalyzer {

    /**
     * Calculates spending totals by category for a specific month.
     */
    default Map<Category, BigDecimal> calculateTotalsByCategory(List<Payment> payments, YearMonth month) {
        return payments.stream()
                .filter(payment -> YearMonth.from(payment.date()).equals(month))
                .collect(Collectors.groupingBy(
                        Payment::category,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                payment -> payment.price().amount(),
                                BigDecimal::add)));
    }

    /**
     * Finds categories with unusual spending comparing current month vs previous.
     */
    default List<CategoryAlert> findUnusualSpending(
            Map<Category, BigDecimal> currentMonthTotals,
            Map<Category, BigDecimal> previousMonthTotals,
            BigDecimal threshold) {
        
        return currentMonthTotals.entrySet().stream()
                .filter(entry -> isUnusualSpending(entry.getKey(), entry.getValue(), previousMonthTotals, threshold))
                .map(entry -> new CategoryAlert(entry.getKey(), new Money(entry.getValue())))
                .sorted()
                .collect(Collectors.toList());
    }

    private boolean isUnusualSpending(
            Category category,
            BigDecimal currentTotal,
            Map<Category, BigDecimal> previousMonthTotals,
            BigDecimal threshold) {
        
        BigDecimal previousTotal = previousMonthTotals.getOrDefault(category, BigDecimal.ZERO);

        // New category or no previous spending
        if (previousTotal.compareTo(BigDecimal.ZERO) == 0) {
            return currentTotal.compareTo(BigDecimal.ZERO) > 0;
        }

        BigDecimal increase = currentTotal.subtract(previousTotal);
        BigDecimal increasePercentage = increase.divide(previousTotal, 2, RoundingMode.HALF_UP);

        return increasePercentage.compareTo(threshold) >= 0;
    }
}
