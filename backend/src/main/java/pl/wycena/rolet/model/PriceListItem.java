package pl.wycena.rolet.model;

import java.math.BigDecimal;

// pozycja cennika z cenami PA39/PA43 i metadanymi
public class PriceListItem {

    private static final BigDecimal EMPTY_PRICE = BigDecimal.ZERO;

    private Long id;
    private String category;
    private String name;
    private String description;
    private BigDecimal pa39Price = BigDecimal.ZERO;
    private BigDecimal pa43Price = BigDecimal.ZERO;
    private String priceType;
    private Integer torqueNm;
    private String colorGroup;
    private Integer boxHeightMm;

    public PriceListItem() {
    }

    public PriceListItem(String name, BigDecimal pa39Price, BigDecimal pa43Price, String priceType) {
        this.name = name;
        this.pa39Price = pa39Price;
        this.pa43Price = pa43Price;
        this.priceType = priceType;
    }

    public PriceListItem(String name, BigDecimal price, String priceType) {
        this.name = name;
        this.pa39Price = price;
        this.pa43Price = price;
        this.priceType = priceType;
    }

    // stawka dla wybranego profilu (domyślnie PA39)
    public BigDecimal getPriceForProfile(BlindProfile profile) {
        boolean pa43Selected = profile == BlindProfile.PA43;
        if (profile == BlindProfile.PA43 && pa43Price != null && pa43Price.compareTo(BigDecimal.ZERO) > 0) {
            return pa43Price;
        }
        return pa39Price != null ? pa39Price : BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPa39Price() {
        return pa39Price;
    }

    public void setPa39Price(BigDecimal pa39Price) {
        this.pa39Price = pa39Price;
    }

    public BigDecimal getPa43Price() {
        return pa43Price;
    }

    public void setPa43Price(BigDecimal pa43Price) {
        this.pa43Price = pa43Price;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }

    public Integer getTorqueNm() {
        return torqueNm;
    }

    public void setTorqueNm(Integer torqueNm) {
        this.torqueNm = torqueNm;
    }

    public String getColorGroup() {
        return colorGroup;
    }

    public void setColorGroup(String colorGroup) {
        this.colorGroup = colorGroup;
    }

    public Integer getBoxHeightMm() {
        return boxHeightMm;
    }

    public void setBoxHeightMm(Integer boxHeightMm) {
        this.boxHeightMm = boxHeightMm;
    }
}
