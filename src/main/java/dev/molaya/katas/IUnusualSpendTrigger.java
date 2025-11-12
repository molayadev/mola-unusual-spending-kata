package dev.molaya.katas;

import java.io.IOException;

public interface IUnusualSpendTrigger {
    String checkUnusualSpending(String csvFilePath, String userId) throws IOException;
}
