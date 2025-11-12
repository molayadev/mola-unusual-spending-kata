package dev.molaya.katas;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.molaya.katas.legacy.LegacyUnusualSpendTrigger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnusualSpendTriggerTest {
    private IUnusualSpendTrigger trigger = new LegacyUnusualSpendTrigger();

    @Test
    void testUnusualSpendingDetected(@TempDir Path tempDir) throws IOException {
        // Create test CSV
        Path csvFile = tempDir.resolve("test_payments.csv");
        List<String> lines = List.of(
                "product,category,price,date,userId",
                "Movie,entertainment,50,2025-10-15,user1",
                "Concert,entertainment,100,2025-11-15,user1",
                "Dinner,restaurants,80,2025-10-20,user1",
                "Lunch,restaurants,150,2025-11-20,user1"
        );
        Files.write(csvFile, lines);

        String result = trigger.checkUnusualSpending(csvFile.toString(), "user1");

        assertNotNull(result);
        assertTrue(result.contains("Unusual spending"));
        assertTrue(result.contains("entertainment") || result.contains("restaurants"));
    }

    @Test
    void testNoUnusualSpending(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("test_payments.csv");
        List<String> lines = List.of(
                "product,category,price,date,userId",
                "Movie,entertainment,50,2025-10-15,user1",
                "Concert,entertainment,50,2025-11-15,user1"
        );
        Files.write(csvFile, lines);

        String result = trigger.checkUnusualSpending(csvFile.toString(), "user1");

        assertNull(result);
    }

    @Test
    @DisplayName("Case 1: Multiple categories with unusual spending (>50% increase)")
    void testCase1_MultipleCategoriesWithUnusualSpending() throws IOException {
        // CASO 1: Varias categorías con incrementos significativos
        // entertainment: 15.99 -> 120.00 (651% increase)
        // restaurants: 80.00 -> 250.00 (212% increase)
        // golf: 200.00 -> 450.00 (125% increase)
        // groceries: 100.00 -> 105.00 (5% increase) - NO unusual
        
        String filePath = Paths.get("payments-case1.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user1");
        
        // Verificar que el email contiene el subject
        assertTrue(email.contains("Unusual spending"), "Should contain subject line");
        assertTrue(email.contains("detected!"), "Should contain detected message");
        
        // Verificar que contiene las categorías con unusual spending
        assertTrue(email.contains("entertainment"), "Should detect unusual spending in entertainment");
        assertTrue(email.contains("restaurants"), "Should detect unusual spending in restaurants");
        assertTrue(email.contains("golf"), "Should detect unusual spending in golf");
        
        // Verificar que NO contiene groceries (solo 5% de incremento)
        assertFalse(email.contains("groceries"), "Should NOT detect groceries as unusual (only 5% increase)");
        
        // Verificar estructura del email
        assertTrue(email.contains("Hello card user!"), "Should contain greeting");
        assertTrue(email.contains("Love,"), "Should contain closing");
        assertTrue(email.contains("Your bank."), "Should contain signature");
    }

    @Test
    @DisplayName("Case 2: New categories in current month that didn't exist before")
    void testCase2_NewCategoriesInCurrentMonth() throws IOException {
        // CASO 2: Mes anterior: entertainment, restaurants, transport
        //         Mes actual: entertainment, restaurants, transport, travel (NUEVA)
        // travel: 0 -> 1300.00 (nueva categoría = unusual spending)
        // entertainment: 50.00 -> 150.00 (200% increase)
        // restaurants: 40.00 -> 200.00 (400% increase)
        // transport: 60.00 -> 90.00 (50% increase)
        
        String filePath = Paths.get("payments-case2.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user2");

        // Verificar categorías nuevas
        assertTrue(email.contains("travel"), "Should detect new category 'travel' as unusual");
        
        // Verificar categorías con incremento significativo
        assertTrue(email.contains("entertainment"), "Should detect entertainment increase");
        assertTrue(email.contains("restaurants"), "Should detect restaurants increase");
        assertTrue(email.contains("transport"), "Should detect transport increase (exactly 50%)");
        
        System.out.println("Case 2 Email:\n" + email);
    }

    @Test
    @DisplayName("Case 3: More categories in current month with multiple new expensive categories")
    void testCase3_MultipleNewExpensiveCategories() throws IOException {
        // CASO 3: Mes anterior: groceries, transport, bills, shopping
        //         Mes actual: groceries, transport, bills, shopping, electronics (NUEVA), entertainment (NUEVA)
        // electronics: 0 -> 1200.00 (nueva categoría costosa)
        // entertainment: 0 -> 400.00 (nueva categoría)
        // shopping: 300.00 -> 750.00 (150% increase)
        // groceries: 150.00 -> 160.00 (6.67% increase) - NO unusual
        // transport: 80.00 -> 85.00 (6.25% increase) - NO unusual
        // bills: 120.00 -> 125.00 (4.17% increase) - NO unusual
        
        String filePath = Paths.get("payments-case3.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user3");

        assertTrue(email.contains("electronics"), "Should detect new expensive category 'electronics'");
        assertTrue(email.contains("entertainment"), "Should detect new category 'entertainment'");
        
        // Verificar nuevas categorías costosas
        assertTrue(email.contains("electronics"), "Should detect new expensive category 'electronics'");
        assertTrue(email.contains("entertainment"), "Should detect new category 'entertainment'");
        
        // Verificar categoría con incremento alto
        assertTrue(email.contains("shopping"), "Should detect shopping increase");
        
        // Verificar que NO contiene categorías con incremento bajo
        assertFalse(email.contains("groceries"), "Should NOT detect groceries (only 6.67% increase)");
        assertFalse(email.contains("transport"), "Should NOT detect transport (only 6.25% increase)");
        assertFalse(email.contains("bills"), "Should NOT detect bills (only 4.17% increase)");
        
        // Verificar que el total es significativo
        assertTrue(email.contains("$"), "Should contain dollar amounts");
        
        System.out.println("Case 3 Email:\n" + email);
    }

    @Test
    @DisplayName("Case 4: No unusual spending - all categories below 50% threshold")
    void testCase4_NoUnusualSpending() throws IOException {
        // CASO 4: Ninguna categoría supera el 50% de incremento
        // entertainment: 25.00 -> 20.00 (DISMINUCIÓN)
        // food: 15.00 -> 12.00 (DISMINUCIÓN)
        // education: 80.00 -> 75.00 (DISMINUCIÓN)
        // health: 100.00 -> 95.00 (DISMINUCIÓN)
        
        String filePath = Paths.get("payments-case4.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user4");

        assertNull(email, "Should NOT detect unusual spending when all categories decreased or stayed similar");
    }

    @Test
    @DisplayName("Edge case: Categories that existed before but have no spending in current month")
    void testCase5_CategoriesDisappearInCurrentMonth() throws IOException {
        // CASO 1 también cubre esto indirectamente
        // Firebase,electronics,200.00,2025-10-25,user1 exits on previous month but not in current one.
        // Si una categoría existía antes pero no aparece en el mes actual, no debería causar problemas
        
        String filePath = Paths.get("payments-case1.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user1");

        
        assertNotNull(email);
        assertFalse(email.contains("electronics"), "Should handle categories that disappear in current month");
        // El sistema solo alerta sobre gastos ALTOS, no sobre gastos que desaparecen
    }

    @Test
    @DisplayName("Email format validation")
    void testEmailFormatIsCorrect() throws IOException {
        String filePath = Paths.get("payments-case1.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user1");

        // Verificar formato del subject
        assertTrue(email.startsWith("Subject: Unusual spending of $"), "Should start with subject line");
        
        // Verificar estructura con regex básico
        assertTrue(email.contains("\n\n"), "Should have proper line breaks");
        
        // Verificar que las cantidades están en formato bullet point
        assertTrue(email.contains("* You spent $"), "Should have bullet points with amounts");
        
        // Verificar orden de las secciones
        int subjectIndex = email.indexOf("Subject:");
        int greetingIndex = email.indexOf("Hello card user!");
        int detectedIndex = email.indexOf("We have detected");
        int loveIndex = email.indexOf("Love,");
        int bankIndex = email.indexOf("Your bank.");
        
        assertTrue(subjectIndex < greetingIndex, "Subject should come before greeting");
        assertTrue(greetingIndex < detectedIndex, "Greeting should come before detection message");
        assertTrue(detectedIndex < loveIndex, "Detection message should come before closing");
        assertTrue(loveIndex < bankIndex, "Love should come before bank signature");
        
        System.out.println("\nFormatted Email:\n" + email);
    }

    @Test
    @DisplayName("Non-existent user returns empty")
    void testNonExistentUserReturnsEmpty() throws IOException {
        String filePath = Paths.get("payments-case1.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "nonexistent-user");

        assertNull(email, "Should return empty for non-existent user");
    }

    @Test
    @DisplayName("Non unusual spending return null")
    void testNonUnusualSpending() throws IOException {
        String filePath = Paths.get("payments-case1.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user0");

        assertNull(email, "Should return empty for non-existent user");
    }

    @Test
    @DisplayName("Exact 50% increase should trigger alert")
    void testExact50PercentIncreaseTriggers() throws IOException {
        // Case 2 tiene transport: 60.00 -> 90.00 (exactamente 50% de incremento)
        String filePath = Paths.get("payments-case2.csv").toAbsolutePath().toString();
        String email = trigger.checkUnusualSpending(filePath, "user2");

        assertTrue(email.contains("transport"), "Should trigger alert for exactly 50% increase");
    }
}
