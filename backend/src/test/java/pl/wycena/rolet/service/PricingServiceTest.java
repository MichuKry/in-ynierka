package pl.wycena.rolet.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.BlindProfile;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.OfferItemAddon;
import pl.wycena.rolet.model.OfferItemPart;
import pl.wycena.rolet.model.PriceListItem;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// testy logiki wyceny i scenariusze referencyjne
class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    private PriceListItem snSrModel() {
        PriceListItem model = new PriceListItem("SN/SR ALU NATYNKOWA", new BigDecimal("190.00"), new BigDecimal("210.00"), "m2");
        model.setBoxHeightMm(165);
        return model;
    }

    private PriceListItem rondoModel() {
        PriceListItem model = new PriceListItem("RONDO", new BigDecimal("200.00"), new BigDecimal("220.00"), "m2");
        model.setBoxHeightMm(180);
        return model;
    }

    // zaokrąglenie dopiero na końcowej sumie netto i brutto oferty
    @Test
    void roundsOnlyAtFinalOfferTotal() {
        OfferItem item = new OfferItem();
        item.setModel(snSrModel());
        item.setBoxHeightMm(165);
        item.setWidthMm(1011);
        item.setHeightWithBoxMm(1511);
        item.setCount(3);

        Offer offer = new Offer();
        offer.setItems(List.of(item));

        pricingService.calculateOffer(offer);

        // 1.011 * 1.511 = 1.527621 m2 * 190 = 290.24799 -> * 3 = 870.74397 -> 870.74 (nie 290.25 * 3 = 870.75)
        // Brutto z niezaokrąglonego netto: 870.74397 * 1.23 = 1071.0150831 -> 1071.02
        assertEquals(new BigDecimal("870.74"), offer.getTotalNet());
        assertEquals(new BigDecimal("1071.02"), offer.getTotalGross());
    }

    // minimalna powierzchnia rozliczeniowa 1,5 m²
    @Test
    void appliesMinimumAreaOf1500000Mm2() {
        OfferItem item = new OfferItem();
        item.setModel(rondoModel());
        item.setBoxHeightMm(180);
        item.setWidthMm(1000);
        item.setHeightWithBoxMm(1000);
        item.setCount(1);

        Offer offer = new Offer();
        offer.setItems(List.of(item));

        pricingService.calculateOffer(offer);

        assertTrue(item.isMinAreaApplied());
        assertEquals(new BigDecimal("300.00"), offer.getTotalNet());
        assertEquals(new BigDecimal("369.00"), offer.getTotalGross());
    }

    // przełączenie na profil PA43 (> 6 m² lub > 2,5 m) z wyjątkiem ręcznej blokady
    @Test
    void switchesProfileToPa43WhenOverThresholdUnlessLocked() {
        OfferItem byWidth = new OfferItem();
        byWidth.setModel(snSrModel());
        byWidth.setBoxHeightMm(165);
        byWidth.setWidthMm(2501);
        byWidth.setHeightWithBoxMm(1000);
        pricingService.calculateItem(byWidth);
        assertEquals(BlindProfile.PA43, byWidth.getProfile());

        OfferItem byArea = new OfferItem();
        byArea.setModel(snSrModel());
        byArea.setBoxHeightMm(165);
        byArea.setWidthMm(2500);
        byArea.setHeightWithBoxMm(2401);
        pricingService.calculateItem(byArea);
        assertEquals(BlindProfile.PA43, byArea.getProfile());

        OfferItem exactBoundary = new OfferItem();
        exactBoundary.setModel(snSrModel());
        exactBoundary.setBoxHeightMm(165);
        exactBoundary.setWidthMm(2500);
        exactBoundary.setHeightWithBoxMm(2400);
        pricingService.calculateItem(exactBoundary);
        assertEquals(BlindProfile.PA39, exactBoundary.getProfile());

        OfferItem locked = new OfferItem();
        locked.setModel(snSrModel());
        locked.setBoxHeightMm(165);
        locked.setWidthMm(2800);
        locked.setHeightWithBoxMm(2500);
        locked.setProfile(BlindProfile.PA39);
        locked.setProfileLocked(true);
        pricingService.calculateItem(locked);
        assertEquals(BlindProfile.PA39, locked.getProfile());
    }

    // dobór mocy silnika (6–30 Nm) na podstawie ciężaru pancerza
    @Test
    void suggestsMotorTorqueByWeightThresholds() {
        assertEquals(6, pricingService.suggestMotorNm(new BigDecimal("6.00")));
        assertEquals(10, pricingService.suggestMotorNm(new BigDecimal("6.01")));
        assertEquals(10, pricingService.suggestMotorNm(new BigDecimal("10.00")));
        assertEquals(15, pricingService.suggestMotorNm(new BigDecimal("10.01")));
        assertEquals(15, pricingService.suggestMotorNm(new BigDecimal("15.00")));
        assertEquals(20, pricingService.suggestMotorNm(new BigDecimal("15.01")));
        assertEquals(20, pricingService.suggestMotorNm(new BigDecimal("20.00")));
        assertEquals(30, pricingService.suggestMotorNm(new BigDecimal("20.01")));
    }

    // obsługa 5 typów cen (m2, mbS, mbW, szt, %) i minimum 100 zł dla narzutu %
    @Test
    void supportsAllFivePriceTypesAndMinimum100PlnForPercent() {
        OfferItem item = new OfferItem();
        item.setModel(rondoModel()); // 2.0 * 2.0 * 200 = 800
        item.setBoxHeightMm(200);
        item.setWidthMm(2000);
        item.setHeightWithBoxMm(2000);
        item.setColourType(new PriceListItem("OKLEINA", new BigDecimal("15"), "%")); // 15% z 800 = 120
        item.setAddons(List.of(
                new OfferItemAddon("ADDON", "Listwa szerokości", new BigDecimal("50"), "mbS", 1), // 50 * 2.0 = 100
                new OfferItemAddon("ADDON", "Prowadnice", new BigDecimal("40"), "mbW", 1) // 40 * (2.0 - 0.2) = 72
        ));
        item.setExtras(List.of(
                new OfferItemAddon("AUTOMATION", "Pilot 1-kan", new BigDecimal("45"), "szt", 2) // 90
        ));

        Offer offer = new Offer();
        offer.setItems(List.of(item));
        pricingService.calculateOffer(offer);

        assertEquals(new BigDecimal("1182.00"), offer.getTotalNet());

        // Mały model 2.5 m2 * 200 = 500 -> 15% = 75 -> minimum 100 zł
        OfferItem smallForPercent = new OfferItem();
        smallForPercent.setModel(rondoModel());
        smallForPercent.setBoxHeightMm(200);
        smallForPercent.setWidthMm(1250);
        smallForPercent.setHeightWithBoxMm(2000);
        smallForPercent.setColourType(new PriceListItem("OKLEINA", new BigDecimal("15"), "%"));
        Offer smallOffer = new Offer();
        smallOffer.setItems(List.of(smallForPercent));
        pricingService.calculateOffer(smallOffer);
        assertEquals(new BigDecimal("600.00"), smallOffer.getTotalNet());
    }

    // roleta dzielona: próg PA43 i min. 1,5 m² osobno na część + przeniesienie napędu
    @Test
    void calculatesDividedBlindPerPartWithTransferDrive() {
        OfferItem item = new OfferItem();
        item.setModel(rondoModel());
        item.setBoxHeightMm(180);
        item.setWidthMm(4000);
        item.setHeightWithBoxMm(2000);
        item.setAddons(List.of(new OfferItemAddon("ADDON", "Wieszak blokada", new BigDecimal("18"), "szt", 2)));

        OfferItemPart p1 = new OfferItemPart();
        p1.setPartIndex(1);
        p1.setWidthMm(2600);
        p1.setHeightWithBoxMm(2000);
        p1.setMotor(new PriceListItem("Silnik 20 Nm", new BigDecimal("280"), "szt"));

        OfferItemPart p2 = new OfferItemPart();
        p2.setPartIndex(2);
        p2.setWidthMm(1400);
        p2.setHeightWithBoxMm(1000);
        p2.setTransferDrive(true);

        item.setParts(List.of(p1, p2));

        Offer offer = new Offer();
        offer.setItems(List.of(item));
        pricingService.calculateOffer(offer);

        // Część 1: width 2.6 > 2.5 -> PA43 (220 zł/m2) * 5.2 = 1144 + 280 = 1424
        assertEquals(BlindProfile.PA43, p1.getProfile());
        assertFalse(p1.isMinAreaApplied());
        assertEquals(0, p1.getPartPriceNet().compareTo(new BigDecimal("1424")));

        // Część 2: rawArea 1.4 < 1.5 -> min 1.5 m2, PA39 (200 zł/m2) * 1.5 = 300 + 100 (przeniesienie) = 400
        assertEquals(BlindProfile.PA39, p2.getProfile());
        assertTrue(p2.isMinAreaApplied());
        assertEquals(0, p2.getPartPriceNet().compareTo(new BigDecimal("400")));

        // Razem: 1424 + 400 + 36 (wieszaki) = 1860.00
        assertEquals(new BigDecimal("1860.00"), offer.getTotalNet());
    }

    // odrzucenie podziału, gdy suma szerokości części przekracza szerokość rolety
    @Test
    void rejectsDividedBlindWhenPartsExceedTotalWidth() {
        OfferItem item = new OfferItem();
        item.setModel(rondoModel());
        item.setBoxHeightMm(180);
        item.setWidthMm(2000);
        item.setHeightWithBoxMm(2000);

        OfferItemPart p1 = new OfferItemPart();
        p1.setWidthMm(1200);
        p1.setHeightWithBoxMm(2000);

        OfferItemPart p2 = new OfferItemPart();
        p2.setWidthMm(900);
        p2.setHeightWithBoxMm(2000);

        item.setParts(List.of(p1, p2));

        assertThrows(IllegalArgumentException.class, () -> pricingService.calculateItem(item));
    }

    // przeliczenie waluty EUR po zadanym kursie oraz stawki VAT 8%
    @Test
    void convertsCurrencyToEurAndApplies8PercentVat() {
        OfferItem item = new OfferItem();
        item.setModel(rondoModel()); // 2.0 * 2.5 = 5.0 * 200 = 1000
        item.setBoxHeightMm(180);
        item.setWidthMm(2000);
        item.setHeightWithBoxMm(2500);

        Offer offer = new Offer();
        offer.setItems(List.of(item));
        offer.setCustomOrderValue(new BigDecimal("200.00"));
        offer.setCurrency("EUR");
        offer.setExchangeRate(new BigDecimal("4.2500"));
        offer.setVatRate(8);

        pricingService.calculateOffer(offer);

        // 1200 / 4.25 = 282.352941 -> 282.35 EUR netto
        // 282.352941 * 1.08 = 304.941176 -> 304.94 EUR brutto
        assertEquals(new BigDecimal("282.35"), offer.getTotalNet());
        assertEquals(new BigDecimal("304.94"), offer.getTotalGross());
    }

    // głębokie duplikowanie oferty jako niezależny szkic
    @Test
    void duplicatesOfferAsIndependentDraft() {
        OfferItem item = new OfferItem();
        item.setModel(snSrModel());
        item.setBoxHeightMm(165);
        item.setWidthMm(1500);
        item.setHeightWithBoxMm(2000);
        item.setColours(new BlindColours("Antracyt"));

        Offer source = new Offer();
        source.setId(42L);
        source.setOfferNumber("WYC/2026/12/001");
        source.setStatus("ZAKOŃCZONA");
        source.setClientId(7L);
        source.setClientName("OknoBud Sp. z o.o.");
        source.setItems(List.of(item));
        pricingService.calculateOffer(source);

        Offer copy = pricingService.duplicateOffer(source);

        assertNotSame(source, copy);
        assertEquals("SZKIC", copy.getStatus());
        assertEquals(source.getTotalNet(), copy.getTotalNet());
        assertEquals(source.getTotalGross(), copy.getTotalGross());
        assertNotSame(source.getItems().get(0), copy.getItems().get(0));
    }

    // 20 scenariuszy referencyjnych (wymiary, progi PA39/PA43, waluta, VAT, dopłata)
    @ParameterizedTest(name = "Golden-master #{0}: {1}x{2}mm x{3} ({4}, VAT {5}%) -> netto={10}, brutto={11}")
    @CsvSource({
            "1,  1000, 1000, 1, PLN, 23, 190, 210, 0,   0,   285.00,  350.55",
            "2,  1200, 1200, 1, PLN, 23, 190, 210, 0,   0,   285.00,  350.55",
            "3,  1500, 1000, 1, PLN, 23, 190, 210, 160, 0,   445.00,  547.35",
            "4,  1500, 2000, 1, PLN, 23, 190, 210, 190, 0,   760.00,  934.80",
            "5,  1500, 2000, 2, PLN, 23, 190, 210, 190, 0,   1520.00, 1869.60",
            "6,  2000, 2000, 1, PLN, 23, 200, 220, 230, 0,   1030.00, 1266.90",
            "7,  2500, 2400, 1, PLN, 23, 190, 210, 280, 0,   1420.00, 1746.60",
            "8,  2500, 2401, 1, PLN, 23, 190, 210, 280, 0,   1540.53, 1894.85",
            "9,  2501, 1500, 1, PLN, 23, 190, 210, 230, 0,   1017.82, 1251.91",
            "10, 3000, 2500, 1, PLN, 23, 200, 220, 350, 0,   2000.00, 2460.00",
            "11, 1600, 2200, 3, PLN, 23, 190, 210, 230, 0,   2696.40, 3316.57",
            "12, 1800, 2000, 1, PLN, 8,  200, 220, 230, 0,   950.00,  1026.00",
            "13, 1800, 2000, 2, PLN, 8,  200, 220, 230, 100, 2000.00, 2160.00",
            "14, 2200, 2500, 1, PLN, 23, 210, 230, 280, 50,  1485.00, 1826.55",
            "15, 1000, 1500, 4, PLN, 23, 190, 210, 160, 0,   1780.00, 2189.40",
            "16, 2000, 1500, 1, EUR, 23, 200, 220, 190, 0,   197.50,  242.93",
            "17, 2600, 2200, 1, EUR, 23, 200, 220, 280, 0,   384.60,  473.06",
            "18, 1250, 1100, 2, PLN, 23, 200, 220, 160, 0,   920.00,  1131.60",
            "19, 1450, 2150, 1, PLN, 8,  190, 210, 190, 0,   782.33,  844.91",
            "20, 2800, 2600, 2, PLN, 23, 200, 220, 350, 150, 4053.20, 4985.44"
    })
    void goldenMasterTwentyOfferScenarios(
            int scenarioNo,
            int widthMm,
            int heightWithBoxMm,
            int count,
            String currency,
            int vatRate,
            String pa39Price,
            String pa43Price,
            String motorPrice,
            String customOrderValue,
            String expectedNet,
            String expectedGross
    ) {
        OfferItem item = new OfferItem();
        item.setModel(new PriceListItem("Model testowy", new BigDecimal(pa39Price), new BigDecimal(pa43Price), "m2"));
        item.setBoxHeightMm(165);
        item.setWidthMm(widthMm);
        item.setHeightWithBoxMm(heightWithBoxMm);
        item.setCount(count);
        if (new BigDecimal(motorPrice).compareTo(BigDecimal.ZERO) > 0) {
            item.setMotor(new PriceListItem("Silnik testowy", new BigDecimal(motorPrice), "szt"));
        }

        Offer offer = new Offer();
        offer.setItems(List.of(item));
        offer.setCurrency(currency);
        offer.setVatRate(vatRate);
        offer.setExchangeRate(new BigDecimal("4.0000"));
        offer.setCustomOrderValue(new BigDecimal(customOrderValue));

        pricingService.calculateOffer(offer);

        assertEquals(new BigDecimal(expectedNet), offer.getTotalNet(), "Błąd netto dla scenariusza #" + scenarioNo);
        assertEquals(new BigDecimal(expectedGross), offer.getTotalGross(), "Błąd brutto dla scenariusza #" + scenarioNo);
    }
}
