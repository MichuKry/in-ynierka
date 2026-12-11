package pl.wycena.rolet.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// główny model oferty (klient, VAT, waluta, pozycje, sumy)
public class Offer {

    private static final int DEFAULT_VAT_RATE = 23;

    private Long id;
    private String offerNumber;
    private String status = "SZKIC";
    private Long clientId;
    private String clientName;
    private String currency = "PLN";
    private int vatRate = 23;
    private BigDecimal exchangeRate = BigDecimal.ONE;
    private String customOrder = "";
    private BigDecimal customOrderValue = BigDecimal.ZERO;
    private LocalDate offerDate = LocalDate.now();
    private List<OfferItem> items = new ArrayList<OfferItem>();
    private BigDecimal totalNet = BigDecimal.ZERO;
    private BigDecimal totalGross = BigDecimal.ZERO;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOfferNumber() {
        return offerNumber;
    }

    public void setOfferNumber(String offerNumber) {
        this.offerNumber = offerNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public int getVatRate() {
        return vatRate;
    }

    public void setVatRate(int vatRate) {
        this.vatRate = vatRate;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public String getCustomOrder() {
        return customOrder;
    }

    public void setCustomOrder(String customOrder) {
        this.customOrder = customOrder;
    }

    public BigDecimal getCustomOrderValue() {
        return customOrderValue;
    }

    public void setCustomOrderValue(BigDecimal customOrderValue) {
        this.customOrderValue = customOrderValue;
    }

    public LocalDate getOfferDate() {
        return offerDate;
    }

    public void setOfferDate(LocalDate offerDate) {
        this.offerDate = offerDate;
    }

    public List<OfferItem> getItems() {
        return items;
    }

    public void setItems(List<OfferItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalNet() {
        return totalNet;
    }

    public void setTotalNet(BigDecimal totalNet) {
        this.totalNet = totalNet;
    }

    public BigDecimal getTotalGross() {
        return totalGross;
    }

    public void setTotalGross(BigDecimal totalGross) {
        this.totalGross = totalGross;
    }
}
