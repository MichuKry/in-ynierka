package pl.wycena.rolet.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.wycena.rolet.model.PriceListItem;
import pl.wycena.rolet.service.PriceListService;

import java.util.List;

// endpointy cennika z PostgreSQL
@RestController
@RequestMapping("/api/v1/pricelist")
public class PricelistController {

    private final PriceListService priceListService;

    public PricelistController(PriceListService priceListService) {
        this.priceListService = priceListService;
    }

    // aktywne pozycje cennika (wszystkie lub z wybranej kategorii)
    @GetMapping
    public List<PriceListItem> getPricelist(@RequestParam(required = false) String category) {
        if (category != null && !category.isBlank()) {
            return priceListService.findByCategory(category);
        }
        return priceListService.findAllActive();
    }
}
