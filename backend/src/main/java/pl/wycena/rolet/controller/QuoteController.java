package pl.wycena.rolet.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.service.PricingService;

// kalkulacja cen na żywo bez zapisu w bazie
@RestController
@RequestMapping("/api/v1/quote")
public class QuoteController {

    private final PricingService pricingService;

    public QuoteController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    // wycena pojedynczej pozycji rolety
    @PostMapping("/calculate")
    public OfferItem calculateItem(@RequestBody OfferItem item) {
        return pricingService.calculateItem(item);
    }

    // wycena całej oferty
    @PostMapping("/calculate-offer")
    public Offer calculateOffer(@RequestBody Offer offer) {
        return pricingService.calculateOffer(offer);
    }
}
