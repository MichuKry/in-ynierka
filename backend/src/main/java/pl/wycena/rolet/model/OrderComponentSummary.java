package pl.wycena.rolet.model;

import java.math.BigDecimal;

// pozycja zestawienia składników wyceny (np. do PDF)
public class OrderComponentSummary {

    private String name;
    private BigDecimal size;
    private String type;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    public OrderComponentSummary(String name, BigDecimal size, String type, BigDecimal unitPrice, BigDecimal totalPrice) {
        this.name = name;
        this.size = size;
        this.type = type;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getSize() {
        return size;
    }

    public void setSize(BigDecimal size) {
        this.size = size;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}
