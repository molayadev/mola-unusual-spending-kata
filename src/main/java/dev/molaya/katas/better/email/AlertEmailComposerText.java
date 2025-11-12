package dev.molaya.katas.better.email;

import java.util.List;

import dev.molaya.katas.better.model.CategoryAlert;
import dev.molaya.katas.better.model.Money;

/**
 * Class with single responsibility: alert email composition.
 * Generates email format according to specification.
 */
public class AlertEmailComposerText implements IEmailComposer {

    /**
     * Composes an alert email with unusual spending categories.
     */
    @Override
    public String compose(List<CategoryAlert> alerts) {
        Money totalUnusual = alerts.stream()
                .map(CategoryAlert::amount)
                .reduce(Money.zero(), Money::add);

        StringBuilder email = new StringBuilder();
        email.append(String.format("Subject: Unusual spending of $%d detected!\n\n", totalUnusual.toIntValue()));
        email.append("Hello card user!\n\n");
        email.append("We have detected unusually high spending on your card in these categories:\n\n");

        for (CategoryAlert alert : alerts) {
            email.append(String.format("* You spent $%d on %s\n",
                    alert.amount().toIntValue(),
                    alert.category().name()));
        }

        email.append("\nLove,\n");
        email.append("Your bank.");

        return email.toString();
    }
}
