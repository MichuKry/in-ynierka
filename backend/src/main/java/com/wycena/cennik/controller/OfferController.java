package com.wycena.cennik.controller;

import com.wycena.cennik.entity.Client;
import com.wycena.cennik.entity.Offer;
import com.wycena.cennik.repository.ClientRepository;
import com.wycena.cennik.repository.OfferRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferRepository offerRepository;
    private final ClientRepository clientRepository;

    public OfferController(OfferRepository offerRepository, ClientRepository clientRepository) {
        this.offerRepository = offerRepository;
        this.clientRepository = clientRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getAllOffers() {
        return offerRepository.findAll().stream().map(o -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", o.getId());
            m.put("name", o.getName());
            m.put("clientId", o.getClientId());
            m.put("createdAt", o.getCreatedAt());
            m.put("clientName", clientName(o.getClientId()));
            m.put("total", total(o));
            return m;
        }).toList();
    }

    @GetMapping("/{id}")
    public Offer getOfferById(@PathVariable Long id) {
        return offerRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Offer createOffer(@RequestBody Offer offer) {
        return offerRepository.save(offer);
    }

    private String clientName(Long clientId) {
        if (clientId == null) return null;
        return clientRepository.findById(clientId).map(c ->
                (c.getFirma() != null && !c.getFirma().isBlank())
                        ? c.getFirma()
                        : (c.getImie() + " " + c.getNazwisko()).trim()
        ).orElse(null);
    }

    private double total(Offer o) {
        if (o.getItems() == null) return 0;
        double sum = 0;
        for (Map<String, Object> item : o.getItems()) {
            Object t = item.get("totalPrice");
            if (t == null) t = item.get("price");
            if (t instanceof Number n) sum += n.doubleValue();
        }
        return sum;
    }
}
