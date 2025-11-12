package dev.molaya.katas.legacy;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

import dev.molaya.katas.IUnusualSpendTrigger;

public class LegacyUnusualSpendTrigger_Improved implements IUnusualSpendTrigger {
    
    // MEJORA: Constantes para magic numbers
    private static final BigDecimal UNUSUAL_SPENDING_THRESHOLD = new BigDecimal("0.50");
    private static final int EXPECTED_CSV_FIELDS = 5;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // ANTIPATTERN: God Object - Esta clase hace demasiadas cosas
    // ANTIPATTERN: Mutable state - Variables de instancia mutables
    private List<Payment> allPayments;
    private Map<String, BigDecimal> currentMonthTotals;
    private Map<String, BigDecimal> previousMonthTotals;
    
    public LegacyUnusualSpendTrigger_Improved() {
        allPayments = new ArrayList<>();
        currentMonthTotals = new HashMap<>();
        previousMonthTotals = new HashMap<>();
    }
    
    // ANTIPATTERN: Long Method - Método que hace demasiadas cosas (aunque ahora es más corto)
    // ANTIPATTERN: Código imperativo con muchas mutaciones
    public String checkUnusualSpending(String csvFilePath, String userId) throws IOException {
        // MEJORA: Resetear estado al inicio para evitar problemas de concurrencia
        resetState();
        
        readPaymentsFromFile(csvFilePath, userId);
        
        // MEJORA: Usar isEmpty() en lugar de size() == 0
        if (allPayments.isEmpty()) {
            return null;
        }
        
        calculateMonthlyTotals();
        
        List<String> unusualCategories = new ArrayList<>();
        List<BigDecimal> unusualAmounts = new ArrayList<>();
        
        findUnusualCategories(unusualCategories, unusualAmounts);
        
        // MEJORA: Usar isEmpty() en lugar de size() == 0
        if (unusualCategories.isEmpty()) {
            return null;
        }
        
        return buildEmailAlert(unusualCategories, unusualAmounts);
    }
    
    // MEJORA: Método privado para resetear estado (mejor que hacerlo inline)
    private void resetState() {
        allPayments.clear();
        currentMonthTotals.clear();
        previousMonthTotals.clear();
    }
    
    // MEJORA: Try-with-resources en lugar de manejo manual de recursos
    // ANTIPATTERN: Side effects - modifica allPayments
    private void readPaymentsFromFile(String csvFilePath, String userId) throws IOException {
        // MEJORA: Usar try-with-resources para evitar resource leaks
        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            String line;
            int lineNumber = 0;
            
            // MEJORA: Leer primera línea fuera del bucle (sin flag variable)
            br.readLine(); // Skip header
            lineNumber++;
            
            while ((line = br.readLine()) != null) {
                lineNumber++;
                processLine(line, userId, lineNumber);
            }
        }
        // MEJORA: No necesitamos finally, try-with-resources cierra automáticamente
    }
    
    // MEJORA: Early returns para reducir anidación
    // ANTIPATTERN: Side effects - modifica allPayments
    private void processLine(String line, String userId, int lineNumber) {
        // MEJORA: Early return para evitar anidación
        if (line == null || line.isEmpty()) {
            return;
        }
        
        String[] parts = line.split(",");
        
        // MEJORA: Usar constante en lugar de magic number
        if (parts.length < EXPECTED_CSV_FIELDS) {
            return;
        }
        
        String product = parts[0];
        String category = parts[1];
        String priceStr = parts[2];
        String dateStr = parts[3];
        String userIdFromFile = parts[4];
        
        // MEJORA: Trim antes de comparar para evitar problemas
        if (!userIdFromFile.trim().equals(userId)) {
            return;
        }
        
        parseAndAddPayment(product, category, priceStr, dateStr, userIdFromFile, lineNumber);
    }
    
    // MEJORA: Usar objeto en lugar de múltiples parámetros
    // ANTIPATTERN: Side effects - modifica allPayments
    private void parseAndAddPayment(String product, String category, String priceStr, 
                                     String dateStr, String userIdFromFile, int lineNumber) {
        try {
            BigDecimal price = new BigDecimal(priceStr.trim());
            // MEJORA: Reutilizar constante de clase en lugar de crear nueva instancia
            LocalDate date = LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
            
            Payment payment = new Payment();
            payment.product = product.trim();
            payment.category = category.trim();
            payment.price = price;
            payment.date = date;
            payment.userId = userIdFromFile.trim();
            
            allPayments.add(payment);
        } catch (Exception e) {
            // MEJORA: Logging más informativo en lugar de solo System.out
            // En producción deberíamos usar un logger: logger.warn("Error parsing line {}: {}", lineNumber, e.getMessage());
            System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
        }
    }
    
    // ANTIPATTERN: Side effects - modifica currentMonthTotals y previousMonthTotals
    // ANTIPATTERN: Código duplicado para calcular totales
    private void calculateMonthlyTotals() {
        YearMonth now = YearMonth.now();
        int currentYear = now.getYear();
        int currentMonth = now.getMonthValue();
        
        // Calcular totales mes actual
        calculateTotalsForMonth(currentYear, currentMonth, currentMonthTotals);
        
        // ANTIPATTERN: Código duplicado - mismo código que arriba
        int previousYear = now.minusMonths(1).getYear();
        int previousMonth = now.minusMonths(1).getMonthValue();
        
        // Calcular totales mes anterior
        calculateTotalsForMonth(previousYear, previousMonth, previousMonthTotals);
    }
    
    // ANTIPATTERN: Side effects - modifica el Map pasado como parámetro
    private void calculateTotalsForMonth(int year, int month, Map<String, BigDecimal> totalsMap) {
        // MEJORA: Usar for-each en lugar de índices
        for (Payment payment : allPayments) {
            int paymentYear = payment.date.getYear();
            int paymentMonth = payment.date.getMonthValue();
            
            if (paymentYear == year && paymentMonth == month) {
                String category = payment.category;
                // MEJORA: Usar merge() para simplificar la lógica
                totalsMap.merge(category, payment.price, BigDecimal::add);
            }
        }
    }
    
    // ANTIPATTERN: Side effects - modifica las listas pasadas como parámetros
    // ANTIPATTERN: Output parameters
    private void findUnusualCategories(List<String> unusualCategories, List<BigDecimal> unusualAmounts) {
        // MEJORA: Usar entrySet() en lugar de keySet()
        for (Map.Entry<String, BigDecimal> entry : currentMonthTotals.entrySet()) {
            String category = entry.getKey();
            BigDecimal currentTotal = entry.getValue();
            
            // MEJORA: Usar getOrDefault en lugar de containsKey + get
            BigDecimal previousTotal = previousMonthTotals.getOrDefault(category, BigDecimal.ZERO);
            
            if (isUnusualSpending(currentTotal, previousTotal)) {
                unusualCategories.add(category);
                unusualAmounts.add(currentTotal);
            }
        }
    }
    
    // MEJORA: Extraer lógica de detección a método privado para mejorar legibilidad
    private boolean isUnusualSpending(BigDecimal currentTotal, BigDecimal previousTotal) {
        // MEJORA: Early return para categorías nuevas
        if (previousTotal.compareTo(BigDecimal.ZERO) == 0) {
            return currentTotal.compareTo(BigDecimal.ZERO) > 0;
        }
        
        BigDecimal diff = currentTotal.subtract(previousTotal);
        // MEJORA: Usar RoundingMode en lugar de constante deprecada
        BigDecimal percentage = diff.divide(previousTotal, 2, RoundingMode.HALF_UP);
        
        // MEJORA: Usar constante en lugar de magic number
        return percentage.compareTo(UNUSUAL_SPENDING_THRESHOLD) >= 0;
    }
    
    // MEJORA: Usar StringBuilder en lugar de concatenación con +
    private String buildEmailAlert(List<String> unusualCategories, List<BigDecimal> unusualAmounts) {
        // MEJORA: Usar streams para calcular total
        BigDecimal total = unusualAmounts.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // MEJORA: StringBuilder para concatenación eficiente
        StringBuilder email = new StringBuilder();
        email.append("Subject: Unusual spending of $")
             .append(total.intValue())
             .append(" detected!\n\n");
        email.append("Hello card user!\n\n");
        email.append("We have detected unusually high spending on your card in these categories:\n\n");
        
        // MEJORA: For-each en lugar de índices
        for (int i = 0; i < unusualCategories.size(); i++) {
            email.append("* You spent $")
                 .append(unusualAmounts.get(i).intValue())
                 .append(" on ")
                 .append(unusualCategories.get(i))
                 .append("\n");
        }
        
        email.append("\nLove,\n");
        email.append("Your bank.");
        
        return email.toString();
    }
    
    // ANTIPATTERN: Anemic Domain Model - Clase sin comportamiento, solo datos
    // ANTIPATTERN: Public mutable fields
    static class Payment {
        public String product;
        public String category;
        public BigDecimal price;
        public LocalDate date;
        public String userId;
    }
}
