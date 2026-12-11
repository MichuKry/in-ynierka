package pl.wycena.rolet.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// pojedyncza pozycja oferty (roleta standardowa lub nadrzędna przy podziale)
public class OfferItem {

    private int positionIndex;
    private PriceListItem model;
    private int boxHeightMm;
    private int widthMm;
    private int heightWithBoxMm;
    private int blindHeightMm;
    private BigDecimal weightKg = BigDecimal.ZERO;
    private int count = 1;
    private PriceListItem colourType;
    private BlindColours colours = new BlindColours();
    private BlindProfile profile = BlindProfile.PA39;
    private boolean profileLocked;
    private PriceListItem motor;
    private int suggestedMotorNm;
    private boolean minAreaApplied;
    private List<OfferItemAddon> addons = new ArrayList<>();
    private List<OfferItemAddon> extras = new ArrayList<>();
    private List<OfferItemPart> parts = new ArrayList<>();
    private BigDecimal unitPriceNet = BigDecimal.ZERO;
    private BigDecimal itemTotalNet = BigDecimal.ZERO;

    public int getPositionIndex() {
        return positionIndex;
    }

    public void setPositionIndex(int positionIndex) {
        this.positionIndex = positionIndex;
    }

    public PriceListItem getModel() {
        return model;
    }

    public void setModel(PriceListItem model) {
        this.model = model;
    }

    public int getBoxHeightMm() {
        return boxHeightMm;
    }

    public void setBoxHeightMm(int boxHeightMm) {
        this.boxHeightMm = boxHeightMm;
    }

    public int getWidthMm() {
        return widthMm;
    }

    public void setWidthMm(int widthMm) {
        this.widthMm = widthMm;
    }

    public int getHeightWithBoxMm() {
        return heightWithBoxMm;
    }

    public void setHeightWithBoxMm(int heightWithBoxMm) {
        this.heightWithBoxMm = heightWithBoxMm;
    }

    public int getBlindHeightMm() {
        return blindHeightMm;
    }

    public void setBlindHeightMm(int blindHeightMm) {
        this.blindHeightMm = blindHeightMm;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public PriceListItem getColourType() {
        return colourType;
    }

    public void setColourType(PriceListItem colourType) {
        this.colourType = colourType;
    }

    public BlindColours getColours() {
        return colours;
    }

    public void setColours(BlindColours colours) {
        this.colours = colours;
    }

    public BlindProfile getProfile() {
        return profile;
    }

    public void setProfile(BlindProfile profile) {
        this.profile = profile;
    }

    public boolean isProfileLocked() {
        return profileLocked;
    }

    public void setProfileLocked(boolean profileLocked) {
        this.profileLocked = profileLocked;
    }

    public PriceListItem getMotor() {
        return motor;
    }

    public void setMotor(PriceListItem motor) {
        this.motor = motor;
    }

    public int getSuggestedMotorNm() {
        return suggestedMotorNm;
    }

    public void setSuggestedMotorNm(int suggestedMotorNm) {
        this.suggestedMotorNm = suggestedMotorNm;
    }

    public boolean isMinAreaApplied() {
        return minAreaApplied;
    }

    public void setMinAreaApplied(boolean minAreaApplied) {
        this.minAreaApplied = minAreaApplied;
    }

    public List<OfferItemAddon> getAddons() {
        return addons;
    }

    public void setAddons(List<OfferItemAddon> addons) {
        this.addons = addons;
    }

    public List<OfferItemAddon> getExtras() {
        return extras;
    }

    public void setExtras(List<OfferItemAddon> extras) {
        this.extras = extras;
    }

    public List<OfferItemPart> getParts() {
        return parts;
    }

    public void setParts(List<OfferItemPart> parts) {
        this.parts = parts;
    }

    public BigDecimal getUnitPriceNet() {
        return unitPriceNet;
    }

    public void setUnitPriceNet(BigDecimal unitPriceNet) {
        this.unitPriceNet = unitPriceNet;
    }

    public BigDecimal getItemTotalNet() {
        return itemTotalNet;
    }

    public void setItemTotalNet(BigDecimal itemTotalNet) {
        this.itemTotalNet = itemTotalNet;
    }
}
