package pl.wycena.rolet.service;

import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import pl.wycena.rolet.model.BlindColours;
import pl.wycena.rolet.model.Offer;
import pl.wycena.rolet.model.OfferItem;
import pl.wycena.rolet.model.OfferItemAddon;
import pl.wycena.rolet.model.OfferItemPart;
import pl.wycena.rolet.model.OrderComponentSummary;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

// generator ofert PDF w pamięci (OpenPDF)
@Service
public class PdfService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final PricingService pricingService;

    public PdfService(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    // wygenerowanie oferty PDF jako tablicy bajtów
    public byte[] generateOfferPdf(Offer offer) {
        pricingService.calculateOffer(offer);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(doc, output);
            doc.open();

            Font regular = loadFont(List.of("arialuni-Regular.ttf", "fonts/arialuni-Regular.ttf"), 11, Font.NORMAL);
            Font bold = loadFont(List.of("arialuni-Bold.ttf", "fonts/arialuni-Bold.ttf"), 11, Font.BOLD);

            String currencySymbol = "EUR".equalsIgnoreCase(offer.getCurrency()) ? "€" : "zł";
            String dateText = offer.getOfferDate() != null ? offer.getOfferDate().format(DATE_FORMATTER) : "";

            doc.add(paragraph("Poznań, " + dateText, Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Wycena Rolet Zewnętrznych", Element.ALIGN_LEFT, bold));
            if (offer.getClientName() != null && !offer.getClientName().isBlank()) {
                doc.add(paragraph("Klient: " + offer.getClientName(), Element.ALIGN_RIGHT, regular));
            }

            String title = "Oferta nr: " + (offer.getOfferNumber() != null ? offer.getOfferNumber() : "SZKIC");
            doc.add(paragraph(title, Element.ALIGN_CENTER, bold));
            doc.add(paragraph(" ", Element.ALIGN_LEFT, regular));

            if (offer.getItems() != null) {
                for (OfferItem item : offer.getItems()) {
                    writeOfferItem(doc, item, regular, bold, currencySymbol);
                }
            }

            if (offer.getCustomOrder() != null && !offer.getCustomOrder().isBlank()) {
                doc.add(paragraph("Uwagi: " + offer.getCustomOrder(), Element.ALIGN_LEFT, bold));
            }

            doc.add(paragraph(" ", Element.ALIGN_LEFT, regular));
            doc.add(paragraph("Podsumowanie składników (Netto PLN):", Element.ALIGN_LEFT, bold));

            List<OrderComponentSummary> summaries = pricingService.buildSummary(offer);
            for (OrderComponentSummary row : summaries) {
                String line = "- " + row.getName() + ": "
                        + formatScale(row.getSize(), 2) + " " + row.getType()
                        + " x " + formatScale(row.getUnitPrice(), 2) + " zł"
                        + " = " + formatScale(row.getTotalPrice(), 2) + " zł";
                doc.add(paragraph(line, Element.ALIGN_LEFT, regular));
            }

            doc.add(paragraph(" ", Element.ALIGN_LEFT, regular));
            doc.add(paragraph("RAZEM NETTO: " + formatScale(offer.getTotalNet(), 2) + " " + currencySymbol, Element.ALIGN_RIGHT, bold));
            doc.add(paragraph(
                    "RAZEM BRUTTO (VAT " + offer.getVatRate() + "%): " + formatScale(offer.getTotalGross(), 2) + " " + currencySymbol,
                    Element.ALIGN_RIGHT,
                    bold
            ));

            doc.close();
            return output.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("Błąd podczas generowania dokumentu PDF", e);
        }
    }

    // sekcja pojedynczej pozycji oferty w PDF
    private void writeOfferItem(Document doc, OfferItem item, Font regular, Font bold, String currencySymbol)
            throws DocumentException {
        doc.add(paragraph("Pozycja " + item.getPositionIndex() + " | Ilość: " + item.getCount(), Element.ALIGN_RIGHT, bold));
        doc.add(paragraph("Cena/szt (PLN netto): " + formatScale(item.getUnitPriceNet(), 2) + " zł", Element.ALIGN_RIGHT, bold));

        if (item.getModel() != null) {
            doc.add(paragraph("Model: " + item.getModel().getName(), Element.ALIGN_RIGHT, regular));
        }

        writeColours(doc, item.getColours(), regular);

        if (item.getParts() == null || item.getParts().isEmpty()) {
            doc.add(paragraph("Profil: " + item.getProfile(), Element.ALIGN_RIGHT, regular));
            if (item.getMotor() != null) {
                doc.add(paragraph("Napęd: " + item.getMotor().getName(), Element.ALIGN_RIGHT, regular));
            }
        } else {
            doc.add(paragraph("Roleta dzielona (" + item.getParts().size() + " części)", Element.ALIGN_RIGHT, bold));
        }

        doc.add(paragraph("Skrzynka: " + item.getBoxHeightMm() + " mm", Element.ALIGN_LEFT, regular));
        doc.add(paragraph("Szerokość: " + item.getWidthMm() + " mm", Element.ALIGN_LEFT, regular));
        doc.add(paragraph("Wysokość okna: " + item.getBlindHeightMm() + " mm", Element.ALIGN_LEFT, regular));
        doc.add(paragraph("Wysokość ze skrzynką: " + item.getHeightWithBoxMm() + " mm", Element.ALIGN_LEFT, regular));
        doc.add(paragraph("Ciężar pancerza: " + formatScale(item.getWeightKg(), 2) + " kg", Element.ALIGN_LEFT, regular));

        writeAddonGroup(doc, "Dodatki:", item.getAddons(), regular, bold);
        writeAddonGroup(doc, "Automatyka:", item.getExtras(), regular, bold);

        if (item.getParts() != null && !item.getParts().isEmpty()) {
            for (OfferItemPart part : item.getParts()) {
                doc.add(paragraph("  -- Część nr " + part.getPartIndex() + " --", Element.ALIGN_LEFT, bold));
                doc.add(paragraph("  Szerokość: " + part.getWidthMm() + " mm, Wys. ze skrzynką: " + part.getHeightWithBoxMm() + " mm", Element.ALIGN_LEFT, regular));
                doc.add(paragraph("  Profil: " + part.getProfile() + ", Ciężar: " + formatScale(part.getWeightKg(), 2) + " kg", Element.ALIGN_LEFT, regular));
                String driveName = part.isTransferDrive()
                        ? "Przeniesienie napędu"
                        : (part.getMotor() != null ? part.getMotor().getName() : "-");
                doc.add(paragraph("  Napęd: " + driveName, Element.ALIGN_LEFT, regular));
            }
        }

        doc.add(paragraph("--------------------------------------------------", Element.ALIGN_CENTER, regular));
    }

    // kolor całościowy lub 6 osobnych elementów
    private void writeColours(Document doc, BlindColours colours, Font regular) throws DocumentException {
        if (colours == null) {
            return;
        }
        if (colours.isWholeColour()) {
            doc.add(paragraph("Kolor: " + colours.getBoxOut(), Element.ALIGN_RIGHT, regular));
        } else {
            doc.add(paragraph("Kolor - skrzynka ZEW: " + colours.getBoxOut(), Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Kolor - skrzynka WEW: " + colours.getBoxIn(), Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Kolor - profil: " + colours.getProfile(), Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Kolor - dolna listwa: " + colours.getBotList(), Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Kolor - prowadnice: " + colours.getLeaders(), Element.ALIGN_RIGHT, regular));
            doc.add(paragraph("Kolor - adapter: " + colours.getAdapter(), Element.ALIGN_RIGHT, regular));
        }
    }

    private void writeAddonGroup(Document doc, String header, List<OfferItemAddon> addons, Font regular, Font bold)
            throws DocumentException {
        if (addons == null || addons.isEmpty()) {
            return;
        }
        doc.add(paragraph(header, Element.ALIGN_LEFT, bold));
        for (OfferItemAddon addon : addons) {
            doc.add(paragraph("  - " + addon.getName() + " x " + addon.getQuantity(), Element.ALIGN_LEFT, regular));
        }
    }

    private Paragraph paragraph(String text, int alignment, Font font) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(alignment);
        p.setSpacingAfter(2f);
        return p;
    }

    // osadzona czcionka TTF z obsługą polskich znaków
    private Font loadFont(List<String> classpathLocations, float size, int fallbackStyle) throws IOException, DocumentException {
        for (String location : classpathLocations) {
            ClassPathResource resource = new ClassPathResource(location);
            if (resource.exists()) {
                byte[] fontBytes = resource.getContentAsByteArray();
                BaseFont baseFont = BaseFont.createFont(location, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
                return new Font(baseFont, size);
            }
        }
        return new Font(Font.HELVETICA, size, fallbackStyle);
    }

    private String formatScale(BigDecimal value, int scale) {
        if (value == null) {
            return "0.00";
        }
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    private String safeText(String value) {
        return value != null ? value : "";
    }
}
