package dev.molaya.katas.better;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.molaya.katas.IUnusualSpendTrigger;
import dev.molaya.katas.better.email.AlertEmailComposerText;
import dev.molaya.katas.better.email.IEmailComposer;
import dev.molaya.katas.better.model.Category;
import dev.molaya.katas.better.model.CategoryAlert;
import dev.molaya.katas.better.model.Payment;
import dev.molaya.katas.better.persistence.CsvPaymentRepository;
import dev.molaya.katas.better.persistence.IPaymentRepository;

/**
 * Improved implementation of unusual spending detector.
 * 
 * This class orchestrates the detection process using:
 * - Separation of responsibilities
 * - Dependency injection
 * - Functional programming
 * - Immutable Value Objects
 */
public class BetterUnusualSpendTrigger implements IUnusualSpendTrigger, ISpendingAnalyzer {

    private static final BigDecimal UNUSUAL_SPENDING_THRESHOLD = new BigDecimal("0.50");

    private final IPaymentRepository paymentRepository;
    private final IEmailComposer emailComposer;

    /**
     * Default constructor with standard implementations.
     */
    public BetterUnusualSpendTrigger() {
        this(new CsvPaymentRepository(), new AlertEmailComposerText());
    }

    /**
     * Constructor with dependency injection for testability.
     */
    public BetterUnusualSpendTrigger(
            IPaymentRepository paymentRepository,
            AlertEmailComposerText emailComposer) {
        this.paymentRepository = paymentRepository;
        this.emailComposer = emailComposer;
    }

    @Override
    public String checkUnusualSpending(String csvFilePath, String userId) throws IOException {
        return checkUnusualSpendingOpt(csvFilePath, userId).orElse(null);
    }

    public Optional<String> checkUnusualSpendingOpt(String csvFilePath, String userId) throws IOException {
        List<Payment> payments = paymentRepository.findByUserIdFromFile(csvFilePath, userId);

        return Optional.of(payments)
                .filter(list -> !list.isEmpty())
                .map(this::findUnusualCategoriesInPayments)
                .filter(alerts -> !alerts.isEmpty())
                .map(emailComposer::compose);
    }

    private List<CategoryAlert> findUnusualCategoriesInPayments(List<Payment> paymentsData) {
        YearMonth currentMonth = YearMonth.now();
        YearMonth previousMonth = currentMonth.minusMonths(1);

        Map<Category, BigDecimal> currentMonthTotals = 
            this.calculateTotalsByCategory(paymentsData, currentMonth);
        Map<Category, BigDecimal> previousMonthTotals = 
            this.calculateTotalsByCategory(paymentsData, previousMonth);

        return this.findUnusualSpending(
                currentMonthTotals,
                previousMonthTotals,
                UNUSUAL_SPENDING_THRESHOLD);
    }
}
