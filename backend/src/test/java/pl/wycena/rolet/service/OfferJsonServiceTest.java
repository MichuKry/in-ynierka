package pl.wycena.rolet.service;

import org.junit.jupiter.api.Test;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.PriceListItem;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// testy eksportu i importu ofert w JSON
class OfferJsonServiceTest {

    // zachowanie numeru i sum oferty po eksporcie i imporcie JSON
    @Test
    void exportsAndImportsOfferPreservingCalculations() {
        PricingService pricingService = new PricingService();
        OfferJsonService jsonService = new OfferJsonService(JsonMapper.builder().findAndAddModules().build(), pricingService);

        OfferItem item = new OfferItem();
        item.setPositionIndex(1);
        item.setModel(new PriceListItem("SN/SR ALU NATYNKOWA", new BigDecimal("190.00"), new BigDecimal("210.00"), "m2"));
        item.setBoxHeightMm(165);
        item.setWidthMm(1500);
        item.setHeightWithBoxMm(2000);
        item.setColours(new BlindColours("Złoty Dąb"));

        Offer offer = new Offer();
        offer.setOfferNumber("WYC/2026/12/002");
        offer.setClientName("Jan Kowalski");
        offer.setItems(List.of(item));

        String json = jsonService.exportOffer(offer);
        Offer restored = jsonService.importOffer(json);

        assertEquals(offer.getOfferNumber(), restored.getOfferNumber());
        assertEquals(offer.getTotalNet(), restored.getTotalNet());
        assertEquals(offer.getTotalGross(), restored.getTotalGross());
    }
}
