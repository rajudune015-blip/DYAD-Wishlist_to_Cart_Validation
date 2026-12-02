package models;

import java.math.BigDecimal;

public record CartItem(String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
}
