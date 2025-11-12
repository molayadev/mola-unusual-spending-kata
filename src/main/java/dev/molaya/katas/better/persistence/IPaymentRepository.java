package dev.molaya.katas.better.persistence;

import java.io.IOException;
import java.util.List;

import dev.molaya.katas.better.model.Payment;

/**
 * Interface for payment repository.
 * Implements Dependency Inversion Principle.
 */
public interface IPaymentRepository {
    
    /**
     * Finds all payments for a user from a file.
     * 
     * @param filePath Path to the payments file
     * @param userId User ID
     * @return List of user payments
     * @throws IOException If there's an error reading the file
     */
    List<Payment> findByUserIdFromFile(String filePath, String userId) throws IOException;
}
