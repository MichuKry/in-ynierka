package pl.wycena.rolet.model;

import java.math.BigDecimal;

// dodatek konstrukcyjny lub element automatyki
public class OfferItemAddon {

    private String addonKind;
    private String name;
    private BigDecimal unitPrice = BigDecimal.ZERO;
    private String priceType;
    private int quantity = 1;

    public OfferItemAddon() {
    }

    public OfferItemAddon(String addonKind, String name, BigDecimal unitPrice, String priceType, int quantity) {
        int minQty = Math.max(1, quantity);
        this.addonKind = addonKind;
        this.name = name;
        this.unitPrice = unitPrice;
        this.priceType = priceType;
        this.quantity = quantity;
    }

    public String getAddonKind() {
        return addonKind;
    }

    public void setAddonKind(String addonKind) {
        this.addonKind = addonKind;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
