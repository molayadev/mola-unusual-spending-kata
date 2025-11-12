package dev.molaya.katas.better.persistence;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import dev.molaya.katas.better.model.Category;
import dev.molaya.katas.better.model.Money;
import dev.molaya.katas.better.model.Payment;

/**
 * PaymentRepository implementation for CSV files.
 * Single responsibility: read and parse CSV payment files.
 */
public class CsvPaymentRepository implements IPaymentRepository {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int EXPECTED_FIELDS = 5;

    @Override
    public List<Payment> findByUserIdFromFile(String filePath, String userId) throws IOException {
        Path path = Paths.get(filePath);

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1) // Skip header
                    .map(this::parsePayment)
                    .flatMap(Optional::stream)
                    .filter(payment -> payment.userId().equals(userId))
                    .collect(Collectors.toList());
        }
    }

    private Optional<Payment> parsePayment(String line) {
        return Optional.ofNullable(line)
                .filter(l -> !l.isBlank())
                .map(l -> l.split(","))
                .filter(parts -> parts.length >= EXPECTED_FIELDS)
                .flatMap(this::createPaymentFromParts);
    }
    
    private Optional<Payment> createPaymentFromParts(String[] parts) {
        try {
            String product = parts[0].trim();
            Category category = new Category(parts[1].trim());
            Money price = new Money(new BigDecimal(parts[2].trim()));
            LocalDate date = LocalDate.parse(parts[3].trim(), DATE_FORMATTER);
            String userId = parts[4].trim();

            return Optional.of(new Payment(product, category, price, date, userId));
            
        } catch (DateTimeParseException | IllegalArgumentException e) {
            // In production: logger.warn("Failed to parse payment: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
