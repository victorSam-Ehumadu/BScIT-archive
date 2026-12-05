package pims.model;

import java.math.BigDecimal;

/** One line on the point of sale screen, before the sale is committed. */
public class CartItem {

    private final int medicineId;
    private final String name;
    private final BigDecimal unitPrice;
    private int quantity;

    public CartItem(int medicineId, String name, BigDecimal unitPrice, int quantity) {
        this.medicineId = medicineId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void addQuantity(int extra) {
        this.quantity += extra;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
