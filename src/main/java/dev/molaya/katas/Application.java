package dev.molaya.katas;

import java.io.IOException;

import dev.molaya.katas.legacy.LegacyUnusualSpendTrigger;

public class Application {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Application <payments_file.csv> <userId>");
            System.exit(1);
        }

        String filePath = args[0];
        String userId = args[1];

        IUnusualSpendTrigger trigger = new LegacyUnusualSpendTrigger();
        
        try {
            String alert = trigger.checkUnusualSpending(filePath, userId);
            
            if (alert != null && !alert.isEmpty()) {
                System.out.println(alert);
            } else {
                System.out.println("No unusual spending detected for user: " + userId);
            }
        } catch (IOException e) {
            System.err.println("Error reading payments file: " + e.getMessage());
            System.exit(1);
        }
    }
}
