package pl.wycena.rolet.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferListItem;
import pl.wycena.rolet.service.OfferJsonService;
import pl.wycena.rolet.service.OfferService;
import pl.wycena.rolet.service.PdfService;

import java.nio.charset.StandardCharsets;
import java.util.List;

// endpointy zarządzania ofertami, PDF oraz importu/eksportu JSON
@RestController
@RequestMapping("/api/v1/offers")
public class OfferController {

    private final OfferService offerService;
    private final PdfService pdfService;
    private final OfferJsonService offerJsonService;

    public OfferController(
            OfferService offerService,
            PdfService pdfService,
            OfferJsonService offerJsonService
    ) {
        this.offerService = offerService;
        this.pdfService = pdfService;
        this.offerJsonService = offerJsonService;
    }

    @GetMapping
    public List<OfferListItem> getAllOffers() {
        return offerService.findAll();
    }

    @GetMapping("/{id}")
    public Offer getOffer(@PathVariable Long id) {
        return offerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Offer createOffer(@RequestBody Offer offer) {
        return offerService.create(offer);
    }

    @PutMapping("/{id}")
    public Offer updateOffer(@PathVariable Long id, @RequestBody Offer offer) {
        return offerService.update(id, offer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOffer(@PathVariable Long id) {
        offerService.delete(id);
    }

    @PostMapping("/{id}/duplicate")
    @ResponseStatus(HttpStatus.CREATED)
    public Offer duplicateOffer(@PathVariable Long id) {
        return offerService.duplicate(id);
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateOfferPdf(@PathVariable Long id) {
        Offer offer = offerService.findById(id);
        byte[] pdf = pdfService.generateOfferPdf(offer);
        String filename = "oferta-" + offer.getId() + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping(value = "/{id}/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public String exportOffer(@PathVariable Long id) {
        Offer offer = offerService.findById(id);
        return offerJsonService.exportOffer(offer);
    }

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Offer importOffer(@RequestBody String json) {
        Offer imported = offerJsonService.importOffer(json);
        return offerService.create(imported);
    }
}
