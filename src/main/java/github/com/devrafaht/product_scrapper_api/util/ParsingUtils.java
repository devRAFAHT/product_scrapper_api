package github.com.devrafaht.product_scrapper_api.util;

import java.math.BigDecimal;

public final class ParsingUtils {

    public static BigDecimal parseBigDecimal(String text) {
        if (text == null || text.isEmpty()) {
            return BigDecimal.ZERO;
        }
        String cleanText = text.replaceAll("[^0-9,]", "").replace(",", ".");
        if (cleanText.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(cleanText);
    }
}