package pl.wycena.rolet.service;

import org.springframework.stereotype.Service;
import pl.wycena.rolet.model.Offer;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OfferJsonService {

    private final JsonMapper jsonMapper;
    private final PricingService pricingService;

    public OfferJsonService(JsonMapper jsonMapper, PricingService pricingService) {
        this.jsonMapper = jsonMapper;
        this.pricingService = pricingService;
    }

    public String exportOffer(Offer offer) {
        pricingService.calculateOffer(offer);
        return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(offer);
    }

    public Offer importOffer(String json) {
        Offer offer = jsonMapper.readValue(json, Offer.class);
        return pricingService.calculateOffer(offer);
    }
}
