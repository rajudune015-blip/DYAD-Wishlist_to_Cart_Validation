package utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceParser {

    private PriceParser() {
    }

    /** Converts display text such as "1,234.50" or "$24.00" into a BigDecimal with scale 2. */
    public static BigDecimal parse(String priceText) {
        String numeric = priceText == null ? "" : priceText.replaceAll("[^0-9.]", "");
        if (numeric.isEmpty()) {
            throw new IllegalArgumentException("No numeric price found in text: '" + priceText + "'");
        }
        return new BigDecimal(numeric).setScale(2, RoundingMode.HALF_UP);
    }
}
