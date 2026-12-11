package pl.wycena.rolet.service;

import org.springframework.stereotype.Service;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.BlindProfile;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.OfferItemAddon;
import pl.wycena.rolet.model.OfferItemPart;
import pl.wycena.rolet.model.OrderComponentSummary;
import pl.wycena.rolet.model.PriceListItem;
import pl.wycena.rolet.model.PriceType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// silnik wyceny rolet (obliczenia na BigDecimal)
@Service
public class PricingService {

    public static final BigDecimal MIN_AREA_M2 = new BigDecimal("1.5");
    public static final BigDecimal PA43_AREA_THRESHOLD_M2 = new BigDecimal("6");
    public static final BigDecimal PA43_WIDTH_THRESHOLD_M = new BigDecimal("2.5");
    public static final BigDecimal WEIGHT_PER_M2_KG = new BigDecimal("3");
    public static final BigDecimal TRANSFER_DRIVE_PRICE_PLN = new BigDecimal("100");
    private static final BigDecimal THOUSAND = new BigDecimal("1000");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // suma netto i brutto całej oferty (zaokrąglenie dopiero na końcu)
    public Offer calculateOffer(Offer offer) {
        int itemsCount = offer.getItems() != null ? offer.getItems().size() : 0;
        BigDecimal sumNetPln = BigDecimal.ZERO;

        if (offer.getItems() != null) {
            for (OfferItem item : offer.getItems()) {
                calculateItem(item);
                sumNetPln = sumNetPln.add(item.getItemTotalNet());
            }
        }

        if (offer.getCustomOrderValue() != null) {
            sumNetPln = sumNetPln.add(offer.getCustomOrderValue());
        }

        BigDecimal totalNetInCurrency = sumNetPln;
        if ("EUR".equalsIgnoreCase(offer.getCurrency())) {
            if (offer.getExchangeRate() == null || offer.getExchangeRate().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Kurs EUR musi być większy od zera");
            }
            totalNetInCurrency = sumNetPln.divide(offer.getExchangeRate(), 6, RoundingMode.HALF_UP);
        }

        BigDecimal vatMultiplier = BigDecimal.ONE.add(
                BigDecimal.valueOf(offer.getVatRate()).divide(HUNDRED, 4, RoundingMode.HALF_UP)
        );
        BigDecimal totalGrossInCurrency = totalNetInCurrency.multiply(vatMultiplier);

        offer.setTotalNet(totalNetInCurrency.setScale(2, RoundingMode.HALF_UP));
        offer.setTotalGross(totalGrossInCurrency.setScale(2, RoundingMode.HALF_UP));
        return offer;
    }

    // parametry techniczne i cena netto jednej pozycji
    public OfferItem calculateItem(OfferItem item) {
        validatePositiveDimensions(item.getWidthMm(), item.getHeightWithBoxMm(), "rolety");
        if (item.getCount() <= 0) {
            throw new IllegalArgumentException("Ilość rolet musi być większa od zera");
        }

        int blindHeightMm = Math.max(0, item.getHeightWithBoxMm() - item.getBoxHeightMm());
        item.setBlindHeightMm(blindHeightMm);

        BigDecimal widthM = mmToMeters(item.getWidthMm());
        BigDecimal heightWithBoxM = mmToMeters(item.getHeightWithBoxMm());
        BigDecimal rawAreaM2 = widthM.multiply(heightWithBoxM);

        BigDecimal weightKg = rawAreaM2.multiply(WEIGHT_PER_M2_KG);
        item.setWeightKg(weightKg);
        item.setSuggestedMotorNm(suggestMotorNm(weightKg));

        if (item.getParts() != null && !item.getParts().isEmpty()) {
            calculateDividedItem(item);
            return item;
        }

        boolean minAreaApplied = rawAreaM2.compareTo(MIN_AREA_M2) < 0;
        item.setMinAreaApplied(minAreaApplied);
        BigDecimal billingAreaM2 = minAreaApplied ? MIN_AREA_M2 : rawAreaM2;
        BigDecimal billingHeightWithBoxM = minAreaApplied
                ? MIN_AREA_M2.divide(widthM, 6, RoundingMode.HALF_UP)
                : heightWithBoxM;
        BigDecimal billingBlindHeightM = billingHeightWithBoxM.subtract(mmToMeters(item.getBoxHeightMm()));
        if (billingBlindHeightM.compareTo(BigDecimal.ZERO) < 0) {
            billingBlindHeightM = BigDecimal.ZERO;
        }

        if (!item.isProfileLocked()) {
            item.setProfile(pickProfile(rawAreaM2, widthM));
        }

        BigDecimal modelPrice = calculatePriceListElement(
                item.getModel(),
                item.getProfile(),
                widthM,
                billingBlindHeightM,
                billingAreaM2,
                BigDecimal.ZERO
        );

        BigDecimal unitPriceNet = BigDecimal.ZERO;
        unitPriceNet = unitPriceNet.add(modelPrice);
        unitPriceNet = unitPriceNet.add(calculatePriceListElement(
                item.getColourType(),
                item.getProfile(),
                widthM,
                billingBlindHeightM,
                billingAreaM2,
                modelPrice
        ));
        unitPriceNet = unitPriceNet.add(calculatePriceListElement(
                item.getMotor(),
                item.getProfile(),
                widthM,
                billingBlindHeightM,
                billingAreaM2,
                modelPrice
        ));
        unitPriceNet = unitPriceNet.add(calculateAddons(item.getAddons(), widthM, billingBlindHeightM, billingAreaM2, modelPrice));
        unitPriceNet = unitPriceNet.add(calculateAddons(item.getExtras(), widthM, billingBlindHeightM, billingAreaM2, modelPrice));

        item.setUnitPriceNet(unitPriceNet);
        item.setItemTotalNet(unitPriceNet.multiply(BigDecimal.valueOf(item.getCount())));
        return item;
    }

    // roleta dzielona (próg PA43 i min. 1,5 m² osobno dla każdej części)
    private void calculateDividedItem(OfferItem item) {
        int sumPartsWidthMm = 0;
        BigDecimal partsPrice = BigDecimal.ZERO;
        BigDecimal wholeAreaM2 = mmToMeters(item.getWidthMm()).multiply(mmToMeters(item.getHeightWithBoxMm()));
        BigDecimal wholeWidthM = mmToMeters(item.getWidthMm());
        BigDecimal wholeBlindHeightM = mmToMeters(item.getBlindHeightMm());

        if (!item.isProfileLocked()) {
            item.setProfile(pickProfile(wholeAreaM2, wholeWidthM));
        }
        item.setMinAreaApplied(false);

        for (OfferItemPart part : item.getParts()) {
            validatePositiveDimensions(part.getWidthMm(), part.getHeightWithBoxMm(), "części rolety");
            sumPartsWidthMm += part.getWidthMm();

            int partBoxMm = part.getBoxHeightMm() > 0 ? part.getBoxHeightMm() : item.getBoxHeightMm();
            part.setBoxHeightMm(partBoxMm);
            part.setBlindHeightMm(Math.max(0, part.getHeightWithBoxMm() - partBoxMm));

            BigDecimal partWidthM = mmToMeters(part.getWidthMm());
            BigDecimal partHeightWithBoxM = mmToMeters(part.getHeightWithBoxMm());
            BigDecimal partRawArea = partWidthM.multiply(partHeightWithBoxM);

            BigDecimal partWeightKg = partRawArea.multiply(WEIGHT_PER_M2_KG);
            part.setWeightKg(partWeightKg);
            part.setSuggestedMotorNm(suggestMotorNm(partWeightKg));

            boolean partMinArea = partRawArea.compareTo(MIN_AREA_M2) < 0;
            part.setMinAreaApplied(partMinArea);
            BigDecimal partBillingArea = partMinArea ? MIN_AREA_M2 : partRawArea;
            BigDecimal partBillingHeightWithBoxM = partMinArea
                    ? MIN_AREA_M2.divide(partWidthM, 6, RoundingMode.HALF_UP)
                    : partHeightWithBoxM;
            BigDecimal partBillingBlindHeightM = partBillingHeightWithBoxM.subtract(mmToMeters(partBoxMm));
            if (partBillingBlindHeightM.compareTo(BigDecimal.ZERO) < 0) {
                partBillingBlindHeightM = BigDecimal.ZERO;
            }

            // Dla każdej części z osobna sprawdzamy próg PA39/PA43
            part.setProfile(pickProfile(partRawArea, partWidthM));

            BigDecimal partModelPrice = calculatePriceListElement(
                    item.getModel(),
                    part.getProfile(),
                    partWidthM,
                    partBillingBlindHeightM,
                    partBillingArea,
                    BigDecimal.ZERO
            );
            BigDecimal partColourPrice = calculatePriceListElement(
                    item.getColourType(),
                    part.getProfile(),
                    partWidthM,
                    partBillingBlindHeightM,
                    partBillingArea,
                    partModelPrice
            );

            BigDecimal partDrivePrice;
            if (part.isTransferDrive()) {
                partDrivePrice = TRANSFER_DRIVE_PRICE_PLN;
            } else {
                partDrivePrice = calculatePriceListElement(
                        part.getMotor(),
                        part.getProfile(),
                        partWidthM,
                        partBillingBlindHeightM,
                        partBillingArea,
                        partModelPrice
                );
            }

            BigDecimal partTotal = partModelPrice.add(partColourPrice).add(partDrivePrice);
            part.setPartPriceNet(partTotal);
            partsPrice = partsPrice.add(partTotal);
        }

        if (sumPartsWidthMm > item.getWidthMm()) {
            throw new IllegalArgumentException(
                    "Suma szerokości części (" + sumPartsWidthMm + " mm) przekracza szerokość rolety (" + item.getWidthMm() + " mm)"
            );
        }

        BigDecimal referenceModelPrice = calculatePriceListElement(
                item.getModel(),
                item.getProfile(),
                wholeWidthM,
                wholeBlindHeightM,
                wholeAreaM2,
                BigDecimal.ZERO
        );

        BigDecimal addonsPrice = calculateAddons(item.getAddons(), wholeWidthM, wholeBlindHeightM, wholeAreaM2, referenceModelPrice);
        BigDecimal extrasPrice = calculateAddons(item.getExtras(), wholeWidthM, wholeBlindHeightM, wholeAreaM2, referenceModelPrice);

        BigDecimal unitPriceNet = partsPrice.add(addonsPrice).add(extrasPrice);
        item.setUnitPriceNet(unitPriceNet);
        item.setItemTotalNet(unitPriceNet.multiply(BigDecimal.valueOf(item.getCount())));
    }

    // dobór profilu PA43 (> 6 m² lub > 2,5 m) albo PA39
    public BlindProfile pickProfile(BigDecimal areaWithBoxM2, BigDecimal widthM) {
        if (areaWithBoxM2.compareTo(PA43_AREA_THRESHOLD_M2) > 0 || widthM.compareTo(PA43_WIDTH_THRESHOLD_M) > 0) {
            return BlindProfile.PA43;
        }
        return BlindProfile.PA39;
    }

    // dobór mocy silnika (Nm) według ciężaru pancerza
    public int suggestMotorNm(BigDecimal weightKg) {
        if (weightKg.compareTo(new BigDecimal("6")) <= 0) {
            return 6;
        }
        if (weightKg.compareTo(new BigDecimal("10")) <= 0) {
            return 10;
        }
        if (weightKg.compareTo(new BigDecimal("15")) <= 0) {
            return 15;
        }
        if (weightKg.compareTo(new BigDecimal("20")) <= 0) {
            return 20;
        }
        return 30;
    }

    // suma dodatków lub automatyki dla pozycji
    public BigDecimal calculateAddons(
            List<OfferItemAddon> list,
            BigDecimal widthM,
            BigDecimal blindHeightM,
            BigDecimal areaM2,
            BigDecimal modelPrice
    ) {
        if (list == null || list.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (OfferItemAddon addon : list) {
            int qty = Math.max(1, addon.getQuantity());
            BigDecimal single = calculateRawPrice(addon.getUnitPrice(), addon.getPriceType(), widthM, blindHeightM, areaM2, modelPrice, qty);
            sum = sum.add(single);
        }
        return sum;
    }

    // koszt pojedynczej pozycji cennika
    public BigDecimal calculatePriceListElement(
            PriceListItem element,
            BlindProfile profile,
            BigDecimal widthM,
            BigDecimal blindHeightM,
            BigDecimal areaM2,
            BigDecimal modelPrice
    ) {
        if (element == null || element.getPriceType() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal price = element.getPriceForProfile(profile);
        return calculateRawPrice(price, element.getPriceType(), widthM, blindHeightM, areaM2, modelPrice, 1);
    }

    // przeliczenie stawki według typu ceny (m2, mbS, mbW, szt, %)
    private BigDecimal calculateRawPrice(
            BigDecimal price,
            String priceTypeCode,
            BigDecimal widthM,
            BigDecimal blindHeightM,
            BigDecimal areaM2,
            BigDecimal modelPrice,
            int quantity
    ) {
        if (price == null || priceTypeCode == null) {
            return BigDecimal.ZERO;
        }
        PriceType type = PriceType.fromCode(priceTypeCode);
        return switch (type) {
            case M2 -> ComponentPrice.squareMeter(price, areaM2).multiply(BigDecimal.valueOf(quantity));
            case MBS -> ComponentPrice.runningMeter(price, widthM).multiply(BigDecimal.valueOf(quantity));
            case MBW -> ComponentPrice.runningMeter(price, blindHeightM).multiply(BigDecimal.valueOf(quantity));
            case SZT -> ComponentPrice.quantity(price, quantity);
            case PERCENT -> ComponentPrice.percent(modelPrice, price).multiply(BigDecimal.valueOf(quantity));
        };
    }

    // zestawienie składników oferty w PLN netto
    public List<OrderComponentSummary> buildSummary(Offer offer) {
        List<OrderComponentSummary> result = new ArrayList<>();
        if (offer.getItems() == null) {
            return result;
        }

        for (OfferItem item : offer.getItems()) {
            BigDecimal count = BigDecimal.valueOf(item.getCount());
            BigDecimal widthM = mmToMeters(item.getWidthMm());
            BigDecimal heightWithBoxM = mmToMeters(item.getHeightWithBoxMm());
            BigDecimal rawArea = widthM.multiply(heightWithBoxM);
            BigDecimal billingArea = rawArea.compareTo(MIN_AREA_M2) < 0 ? MIN_AREA_M2 : rawArea;
            BigDecimal blindHeightM = mmToMeters(item.getBlindHeightMm());

            if (item.getParts() != null && !item.getParts().isEmpty()) {
                for (OfferItemPart part : item.getParts()) {
                    BigDecimal pWidthM = mmToMeters(part.getWidthMm());
                    BigDecimal pRawArea = pWidthM.multiply(mmToMeters(part.getHeightWithBoxMm()));
                    BigDecimal pBillingArea = pRawArea.compareTo(MIN_AREA_M2) < 0 ? MIN_AREA_M2 : pRawArea;
                    BigDecimal pBlindHeightM = mmToMeters(part.getBlindHeightMm());

                    if (item.getModel() != null) {
                        addOrMergeSummary(result, "Roleta - " + item.getModel().getName(),
                                componentSize(item.getModel().getPriceType(), pWidthM, pBlindHeightM, pBillingArea, item.getCount()),
                                item.getModel().getPriceType(),
                                item.getModel().getPriceForProfile(part.getProfile()),
                                calculatePriceListElement(item.getModel(), part.getProfile(), pWidthM, pBlindHeightM, pBillingArea, BigDecimal.ZERO).multiply(count));
                    }
                    BigDecimal partModelPrice = calculatePriceListElement(item.getModel(), part.getProfile(), pWidthM, pBlindHeightM, pBillingArea, BigDecimal.ZERO);
                    BigDecimal partColourPrice = calculatePriceListElement(item.getColourType(), part.getProfile(), pWidthM, pBlindHeightM, pBillingArea, partModelPrice);
                    if (item.getColourType() != null && partColourPrice.compareTo(BigDecimal.ZERO) > 0) {
                        addOrMergeSummary(result, "Kolor - " + item.getColourType().getName(),
                                componentSize(item.getColourType().getPriceType(), pWidthM, pBlindHeightM, pBillingArea, item.getCount()),
                                item.getColourType().getPriceType(),
                                item.getColourType().getPriceForProfile(part.getProfile()),
                                partColourPrice.multiply(count));
                    }
                    if (part.isTransferDrive()) {
                        addOrMergeSummary(result, "PRZENIESIENIE NAPĘDU", count, "szt",
                                TRANSFER_DRIVE_PRICE_PLN, TRANSFER_DRIVE_PRICE_PLN.multiply(count));
                    } else if (part.getMotor() != null) {
                        addOrMergeSummary(result, part.getMotor().getName(), count, part.getMotor().getPriceType(),
                                part.getMotor().getPriceForProfile(part.getProfile()),
                                calculatePriceListElement(part.getMotor(), part.getProfile(), pWidthM, pBlindHeightM, pBillingArea, BigDecimal.ZERO).multiply(count));
                    }
                }
            } else {
                BigDecimal modelPrice = calculatePriceListElement(item.getModel(), item.getProfile(), widthM, blindHeightM, billingArea, BigDecimal.ZERO);
                if (item.getModel() != null) {
                    addOrMergeSummary(result, "Roleta - " + item.getModel().getName(),
                            componentSize(item.getModel().getPriceType(), widthM, blindHeightM, billingArea, item.getCount()),
                            item.getModel().getPriceType(),
                            item.getModel().getPriceForProfile(item.getProfile()),
                            modelPrice.multiply(count));
                }
                BigDecimal colourPrice = calculatePriceListElement(item.getColourType(), item.getProfile(), widthM, blindHeightM, billingArea, modelPrice);
                if (item.getColourType() != null && colourPrice.compareTo(BigDecimal.ZERO) > 0) {
                    addOrMergeSummary(result, "Kolor - " + item.getColourType().getName(),
                            componentSize(item.getColourType().getPriceType(), widthM, blindHeightM, billingArea, item.getCount()),
                            item.getColourType().getPriceType(),
                            item.getColourType().getPriceForProfile(item.getProfile()),
                            colourPrice.multiply(count));
                }
                if (item.getMotor() != null) {
                    addOrMergeSummary(result, item.getMotor().getName(), count, item.getMotor().getPriceType(),
                            item.getMotor().getPriceForProfile(item.getProfile()),
                            calculatePriceListElement(item.getMotor(), item.getProfile(), widthM, blindHeightM, billingArea, BigDecimal.ZERO).multiply(count));
                }
            }

            addAddonSummaries(result, item.getAddons(), widthM, blindHeightM, billingArea, item.getCount());
            addAddonSummaries(result, item.getExtras(), widthM, blindHeightM, billingArea, item.getCount());
        }
        return result;
    }

    private void addAddonSummaries(
            List<OrderComponentSummary> result,
            List<OfferItemAddon> addons,
            BigDecimal widthM,
            BigDecimal blindHeightM,
            BigDecimal billingArea,
            int itemCount
    ) {
        if (addons == null) {
            return;
        }
        for (OfferItemAddon addon : addons) {
            int totalQty = itemCount * Math.max(1, addon.getQuantity());
            BigDecimal size = componentSize(addon.getPriceType(), widthM, blindHeightM, billingArea, totalQty);
            BigDecimal totalPrice = calculateRawPrice(addon.getUnitPrice(), addon.getPriceType(), widthM, blindHeightM, billingArea, BigDecimal.ZERO, totalQty);
            addOrMergeSummary(result, addon.getName(), size, addon.getPriceType(), addon.getUnitPrice(), totalPrice);
        }
    }

    private void addOrMergeSummary(
            List<OrderComponentSummary> list,
            String name,
            BigDecimal size,
            String type,
            BigDecimal unitPrice,
            BigDecimal totalPrice
    ) {
        for (OrderComponentSummary existing : list) {
            if (Objects.equals(existing.getName(), name)
                    && Objects.equals(existing.getType(), type)
                    && existing.getUnitPrice().compareTo(unitPrice) == 0) {
                existing.setSize(existing.getSize().add(size));
                existing.setTotalPrice(existing.getTotalPrice().add(totalPrice));
                return;
            }
        }
        list.add(new OrderComponentSummary(name, size, type, unitPrice, totalPrice));
    }

    private BigDecimal componentSize(
            String priceTypeCode,
            BigDecimal widthM,
            BigDecimal blindHeightM,
            BigDecimal billingArea,
            int count
    ) {
        PriceType type = PriceType.fromCode(priceTypeCode);
        BigDecimal multiplier = BigDecimal.valueOf(count);
        return switch (type) {
            case M2 -> billingArea.multiply(multiplier);
            case MBS -> widthM.multiply(multiplier);
            case MBW -> blindHeightM.multiply(multiplier);
            case SZT, PERCENT -> multiplier;
        };
    }

    // kopia oferty jako nowy szkic
    public Offer duplicateOffer(Offer source) {
        Offer copy = new Offer();
        copy.setStatus("SZKIC");
        copy.setClientId(source.getClientId());
        copy.setClientName(source.getClientName());
        copy.setCurrency(source.getCurrency());
        copy.setVatRate(source.getVatRate());
        copy.setExchangeRate(source.getExchangeRate());
        copy.setCustomOrder(source.getCustomOrder());
        copy.setCustomOrderValue(source.getCustomOrderValue());
        copy.setOfferDate(LocalDate.now());

        List<OfferItem> copiedItems = new ArrayList<>();
        if (source.getItems() != null) {
            for (OfferItem srcItem : source.getItems()) {
                OfferItem itemCopy = new OfferItem();
                itemCopy.setPositionIndex(srcItem.getPositionIndex());
                itemCopy.setModel(copyPriceItem(srcItem.getModel()));
                itemCopy.setBoxHeightMm(srcItem.getBoxHeightMm());
                itemCopy.setWidthMm(srcItem.getWidthMm());
                itemCopy.setHeightWithBoxMm(srcItem.getHeightWithBoxMm());
                itemCopy.setCount(srcItem.getCount());
                itemCopy.setColourType(copyPriceItem(srcItem.getColourType()));
                itemCopy.setProfile(srcItem.getProfile());
                itemCopy.setProfileLocked(srcItem.isProfileLocked());
                itemCopy.setMotor(copyPriceItem(srcItem.getMotor()));

                if (srcItem.getColours() != null) {
                    BlindColours col = new BlindColours();
                    col.setBoxOut(srcItem.getColours().getBoxOut());
                    col.setBoxIn(srcItem.getColours().getBoxIn());
                    col.setProfile(srcItem.getColours().getProfile());
                    col.setBotList(srcItem.getColours().getBotList());
                    col.setLeaders(srcItem.getColours().getLeaders());
                    col.setAdapter(srcItem.getColours().getAdapter());
                    itemCopy.setColours(col);
                }

                if (srcItem.getAddons() != null) {
                    for (OfferItemAddon addon : srcItem.getAddons()) {
                        itemCopy.getAddons().add(new OfferItemAddon(
                                addon.getAddonKind(), addon.getName(), addon.getUnitPrice(), addon.getPriceType(), addon.getQuantity()
                        ));
                    }
                }
                if (srcItem.getExtras() != null) {
                    for (OfferItemAddon extra : srcItem.getExtras()) {
                        itemCopy.getExtras().add(new OfferItemAddon(
                                extra.getAddonKind(), extra.getName(), extra.getUnitPrice(), extra.getPriceType(), extra.getQuantity()
                        ));
                    }
                }
                if (srcItem.getParts() != null) {
                    for (OfferItemPart srcPart : srcItem.getParts()) {
                        OfferItemPart partCopy = new OfferItemPart();
                        partCopy.setPartIndex(srcPart.getPartIndex());
                        partCopy.setWidthMm(srcPart.getWidthMm());
                        partCopy.setHeightWithBoxMm(srcPart.getHeightWithBoxMm());
                        partCopy.setBoxHeightMm(srcPart.getBoxHeightMm());
                        partCopy.setProfile(srcPart.getProfile());
                        partCopy.setTransferDrive(srcPart.isTransferDrive());
                        partCopy.setMotor(copyPriceItem(srcPart.getMotor()));
                        itemCopy.getParts().add(partCopy);
                    }
                }
                copiedItems.add(itemCopy);
            }
        }
        copy.setItems(copiedItems);
        return calculateOffer(copy);
    }

    private PriceListItem copyPriceItem(PriceListItem src) {
        if (src == null) {
            return null;
        }
        PriceListItem item = new PriceListItem();
        item.setId(src.getId());
        item.setCategory(src.getCategory());
        item.setName(src.getName());
        item.setDescription(src.getDescription());
        item.setPa39Price(src.getPa39Price());
        item.setPa43Price(src.getPa43Price());
        item.setPriceType(src.getPriceType());
        item.setTorqueNm(src.getTorqueNm());
        item.setColorGroup(src.getColorGroup());
        item.setBoxHeightMm(src.getBoxHeightMm());
        return item;
    }

    private BigDecimal mmToMeters(int mm) {
        return BigDecimal.valueOf(mm).divide(THOUSAND, 6, RoundingMode.HALF_UP);
    }

    private void validatePositiveDimensions(int widthMm, int heightWithBoxMm, String label) {
        if (widthMm <= 0 || heightWithBoxMm <= 0) {
            throw new IllegalArgumentException("Szerokość i wysokość " + label + " muszą być większe od zera");
        }
    }
}
