package pl.wycena.rolet.service;

import org.junit.jupiter.api.Test;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.PriceListItem;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

// testy generatora PDF (OpenPDF)
class PdfServiceTest {

    // generowanie poprawnego pliku %PDF w pamięci dla oferty z polskimi znakami
    @Test
    void generatesValidPdfBytesInMemory() {
        PricingService pricingService = new PricingService();
        PdfService pdfService = new PdfService(pricingService);

        OfferItem item = new OfferItem();
        item.setPositionIndex(1);
        item.setModel(new PriceListItem("RONDO", new BigDecimal("200.00"), new BigDecimal("220.00"), "m2"));
        item.setBoxHeightMm(180);
        item.setWidthMm(1500);
        item.setHeightWithBoxMm(2000);
        item.setCount(2);
        item.setColours(new BlindColours("Antracyt (RAL 7016)"));
        item.setMotor(new PriceListItem("Silnik kablowy 10 Nm", new BigDecimal("190.00"), "szt"));

        Offer offer = new Offer();
        offer.setOfferNumber("WYC/2026/12/001");
        offer.setClientName("OknoBud Sp. z o.o.");
        offer.setItems(List.of(item));

        byte[] pdfBytes = pdfService.generateOfferPdf(offer);
        String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);

        assertTrue(pdfBytes.length > 500);
        assertTrue(header.startsWith("%PDF-"));
    }
}
