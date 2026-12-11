package pl.wycena.rolet.model;

import java.math.BigDecimal;

// skrócony widok oferty na listę
public class OfferListItem {

    private Long id;
    private String offerNumber;
    private String clientName;
    private String status;
    private BigDecimal totalGross;

    public OfferListItem() {
    }

    public OfferListItem(Long id, String offerNumber, String clientName, String status, BigDecimal totalGross) {
        boolean hasNumber = offerNumber != null && !offerNumber.isBlank();
        this.id = id;
        this.offerNumber = offerNumber;
        this.clientName = clientName;
        this.status = status;
        this.totalGross = totalGross;
    }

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

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalGross() {
        return totalGross;
    }

    public void setTotalGross(BigDecimal totalGross) {
        this.totalGross = totalGross;
    }
}
