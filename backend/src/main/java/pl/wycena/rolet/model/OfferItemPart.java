package pl.wycena.rolet.model;

import java.math.BigDecimal;

// pojedyncza sekcja rolety dzielonej
public class OfferItemPart {

    private int partIndex;
    private int widthMm;
    private int heightWithBoxMm;
    private int boxHeightMm;
    private int blindHeightMm;
    private BigDecimal weightKg = BigDecimal.ZERO;
    private BlindProfile profile = BlindProfile.PA39;
    private PriceListItem motor;
    private boolean transferDrive;
    private int suggestedMotorNm;
    private boolean minAreaApplied;
    private BigDecimal partPriceNet = BigDecimal.ZERO;

    public int getPartIndex() {
        return partIndex;
    }

    public void setPartIndex(int partIndex) {
        this.partIndex = partIndex;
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

    public int getBoxHeightMm() {
        return boxHeightMm;
    }

    public void setBoxHeightMm(int boxHeightMm) {
        this.boxHeightMm = boxHeightMm;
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

    public BlindProfile getProfile() {
        return profile;
    }

    public void setProfile(BlindProfile profile) {
        this.profile = profile;
    }

    public PriceListItem getMotor() {
        return motor;
    }

    public void setMotor(PriceListItem motor) {
        this.motor = motor;
    }

    public boolean isTransferDrive() {
        return transferDrive;
    }

    public void setTransferDrive(boolean transferDrive) {
        this.transferDrive = transferDrive;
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

    public BigDecimal getPartPriceNet() {
        return partPriceNet;
    }

    public void setPartPriceNet(BigDecimal partPriceNet) {
        this.partPriceNet = partPriceNet;
    }
}
