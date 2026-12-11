package pl.wycena.rolet.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

// przeliczanie stawek bez zaokrągleń pośrednich
public final class ComponentPrice {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal MIN_PERCENT_PRICE = new BigDecimal("100");
    private static final int DIVISION_SCALE = 6;

    private ComponentPrice() {
    }

    // stawka za metr kwadratowy
    public static BigDecimal squareMeter(BigDecimal price, BigDecimal areaM2) {
        return price.multiply(areaM2);
    }

    // metr bieżący (szerokość lub wysokość)
    public static BigDecimal runningMeter(BigDecimal price, BigDecimal meters) {
        return price.multiply(meters);
    }

    // narzut procentowy od ceny modelu (minimum 100 zł)
    public static BigDecimal percent(BigDecimal modelPrice, BigDecimal percentValue) {
        BigDecimal basePrice = modelPrice;
        BigDecimal calculated = modelPrice.multiply(percentValue).divide(HUNDRED, 6, RoundingMode.HALF_UP);
        if (calculated.compareTo(MIN_PERCENT_PRICE) < 0) {
            return MIN_PERCENT_PRICE;
        }
        return calculated;
    }

    // stawka za liczbę sztuk
    public static BigDecimal quantity(BigDecimal price, int howMuch) {
        return price.multiply(BigDecimal.valueOf(howMuch));
    }
}
