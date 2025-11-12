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

public class LegacyUnusualSpendTrigger implements IUnusualSpendTrigger {
    
    // ANTIPATTERN: God Object - This class does too many things
    // ANTIPATTERN: Mutable state - Mutable instance variables
    private List<Payment> allPayments;
    private Map<String, BigDecimal> currentMonthTotals;
    private Map<String, BigDecimal> previousMonthTotals;
    private String result;
    
    public LegacyUnusualSpendTrigger() {
        allPayments = new ArrayList<>();
        currentMonthTotals = new HashMap<>();
        previousMonthTotals = new HashMap<>();
        result = "";
    }
    
    // ANTIPATTERN: Long Method - Method that does too many things (although now it's shorter)
    // ANTIPATTERN: Imperative code with many mutations
    public String checkUnusualSpending(String csvFilePath, String userId) throws IOException {
        // ANTIPATTERN: Magic Numbers
        allPayments.clear();
        currentMonthTotals.clear();
        previousMonthTotals.clear();
        result = "";
        
        readPaymentsFromFile(csvFilePath, userId);
        
        // ANTIPATTERN: Magic numbers - What does 0 mean?
        if (allPayments.size() == 0) {
            return null;
        }
        
        calculateMonthlyTotals();
        
        List<String> unusualCategories = new ArrayList<>();
        List<BigDecimal> unusualAmounts = new ArrayList<>();
        
        findUnusualCategories(unusualCategories, unusualAmounts);
        
        // ANTIPATTERN: Magic number
        if (unusualCategories.size() == 0) {
            return null;
        }
        
        return buildEmailAlert(unusualCategories, unusualAmounts);
    }
        
    // ANTIPATTERN: Long method with I/O logic
    // ANTIPATTERN: Side effects - modifies allPayments
    private void readPaymentsFromFile(String csvFilePath, String userId) throws IOException {
        // ANTIPATTERN: Primitive Obsession - Using String instead of domain objects
        BufferedReader br = null;
        FileReader fr = null;
        
        try {
            // ANTIPATTERN: Resource leak if exception occurs
            fr = new FileReader(csvFilePath);
            br = new BufferedReader(fr);
            
            String line = "";
            int lineNumber = 0;
            
            // ANTIPATTERN: Flag variables
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                lineNumber++;
                
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                processLine(line, userId, lineNumber);
            }
        } finally {
            // ANTIPATTERN: Manual resource management
            if (br != null) {
                br.close();
            }
            if (fr != null) {
                fr.close();
            }
        }
    }
    
    // ANTIPATTERN: Side effects - modifies allPayments
    // ANTIPATTERN: Nested conditions
    private void processLine(String line, String userId, int lineNumber) {
        if (line != null && !line.isEmpty()) {
            String[] parts = line.split(",");
            
            if (parts.length >= 5) {
                String product = parts[0];
                String category = parts[1];
                String priceStr = parts[2];
                String dateStr = parts[3];
                String userIdFromFile = parts[4];
                
                // ANTIPATTERN: String comparison without trim
                if (userIdFromFile.equals(userId)) {
                    parseAndAddPayment(product, category, priceStr, dateStr, userIdFromFile, lineNumber);
                }
            }
        }
    }
    
    // ANTIPATTERN: Side effects - modifies allPayments
    // ANTIPATTERN: Too many parameters
    private void parseAndAddPayment(String product, String category, String priceStr, 
                                     String dateStr, String userIdFromFile, int lineNumber) {
        // ANTIPATTERN: Try-catch for control flow
        try {
            BigDecimal price = new BigDecimal(priceStr.trim());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(dateStr.trim(), formatter);
            
            Payment payment = new Payment();
            payment.product = product.trim();
            payment.category = category.trim();
            payment.price = price;
            payment.date = date;
            payment.userId = userIdFromFile.trim();
            
            allPayments.add(payment);
        } catch (Exception e) {
            // ANTIPATTERN: Empty catch - Swallowing exceptions
        }
    }
    
    // ANTIPATTERN: Side effects - modifies currentMonthTotals and previousMonthTotals
    // ANTIPATTERN: Duplicated code to calculate totals
    private void calculateMonthlyTotals() {
        YearMonth now = YearMonth.now();
        int currentYear = now.getYear();
        int currentMonth = now.getMonthValue();
        
        // Calculate current month totals
        calculateTotalsForMonth(currentYear, currentMonth, currentMonthTotals);
        
        // ANTIPATTERN: Duplicated code - same code as above
        int previousYear = now.minusMonths(1).getYear();
        int previousMonth = now.minusMonths(1).getMonthValue();
        
        // Calculate previous month totals
        calculateTotalsForMonth(previousYear, previousMonth, previousMonthTotals);
    }
    
    // ANTIPATTERN: Side effects - modifies the Map passed as parameter
    private void calculateTotalsForMonth(int year, int month, Map<String, BigDecimal> totalsMap) {
        for (int i = 0; i < allPayments.size(); i++) {
            Payment p = allPayments.get(i);
            int paymentYear = p.date.getYear();
            int paymentMonth = p.date.getMonthValue();
            
            if (paymentYear == year && paymentMonth == month) {
                String cat = p.category;
                if (totalsMap.containsKey(cat)) {
                    BigDecimal current = totalsMap.get(cat);
                    totalsMap.put(cat, current.add(p.price));
                } else {
                    totalsMap.put(cat, p.price);
                }
            }
        }
    }
    
    // ANTIPATTERN: Side effects - modifies the lists passed as parameters
    // ANTIPATTERN: Complex nested logic
    // ANTIPATTERN: Output parameters
    private void findUnusualCategories(List<String> unusualCategories, List<BigDecimal> unusualAmounts) {
        // ANTIPATTERN: Using keySet() instead of entrySet()
        for (String category : currentMonthTotals.keySet()) {
            BigDecimal currentTotal = currentMonthTotals.get(category);
            BigDecimal previousTotal = new BigDecimal("0");
            
            if (previousMonthTotals.containsKey(category)) {
                previousTotal = previousMonthTotals.get(category);
            }
            
            // ANTIPATTERN: Magic numbers - What does 0.5 mean?
            if (previousTotal.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal diff = currentTotal.subtract(previousTotal);
                BigDecimal percentage = diff.divide(previousTotal, 2, RoundingMode.HALF_UP);
                
                if (percentage.compareTo(new BigDecimal("0.5")) >= 0) {
                    unusualCategories.add(category);
                    unusualAmounts.add(currentTotal);
                }
            } else {
                if (currentTotal.compareTo(BigDecimal.ZERO) > 0) {
                    unusualCategories.add(category);
                    unusualAmounts.add(currentTotal);
                }
            }
        }
    }
    
    // ANTIPATTERN: String concatenation instead of StringBuilder
    private String buildEmailAlert(List<String> unusualCategories, List<BigDecimal> unusualAmounts) {
        BigDecimal total = new BigDecimal("0");
        for (int i = 0; i < unusualAmounts.size(); i++) {
            total = total.add(unusualAmounts.get(i));
        }
        
        result = "Subject: Unusual spending of $" + total.intValue() + " detected!\n\n";
        result = result + "Hello card user!\n\n";
        result = result + "We have detected unusually high spending on your card in these categories:\n\n";
        
        // ANTIPATTERN: Using indices instead of iterators
        for (int i = 0; i < unusualCategories.size(); i++) {
            String category = unusualCategories.get(i);
            BigDecimal amount = unusualAmounts.get(i);
            result = result + "* You spent $" + amount.intValue() + " on " + category + "\n";
        }
        
        result = result + "\nLove,\n";
        result = result + "Your bank.";
        
        return result;
    }
    
    // ANTIPATTERN: Anemic Domain Model - Class without behavior, only data
    // ANTIPATTERN: Public mutable fields
    static class Payment {
        public String product;
        public String category;
        public BigDecimal price;
        public LocalDate date;
        public String userId;
    }
}
