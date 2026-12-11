package pl.wycena.rolet.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.wycena.rolet.model.Client;
import pl.wycena.rolet.model.PriceListItem;
import pl.wycena.rolet.service.ClientService;
import pl.wycena.rolet.service.PriceListService;
import pl.wycena.rolet.service.PricingService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// testy jednostkowe kontrolerów REST (/api/v1)
class ApiControllersTest {

    // odczyt cennika filtrowanego po kategorii
    @Test
    void returnsPricelistByCategory() throws Exception {
        PriceListService priceListService = mock(PriceListService.class);
        when(priceListService.findByCategory("modele")).thenReturn(List.of(
                new PriceListItem("RONDO", new BigDecimal("200.00"), new BigDecimal("220.00"), "m2")
        ));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new PricelistController(priceListService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        mvc.perform(get("/api/v1/pricelist").param("category", "modele"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("RONDO"));
    }

    // obsługa 404 przy braku kontrahenta
    @Test
    void returns404WhenClientMissing() throws Exception {
        ClientService clientService = mock(ClientService.class);
        when(clientService.findById(99L)).thenThrow(new NoSuchElementException("Brak klienta"));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ClientController(clientService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        mvc.perform(get("/api/v1/clients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Brak klienta"));
    }

    // walidacja pustej nazwy firmy (400 Bad Request)
    @Test
    void rejectsEmptyCompanyNameWhenCreatingClient() throws Exception {
        ClientService clientService = mock(ClientService.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ClientController(clientService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        mvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Nazwa firmy jest wymagana"));
    }

    // wycena pojedynczej rolety przez POST /api/v1/quote/calculate
    @Test
    void calculatesQuoteItemViaRest() throws Exception {
        PricingService pricingService = new PricingService();
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new QuoteController(pricingService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        String body = """
                {
                  "model": {"name": "RONDO", "pa39Price": 200, "pa43Price": 220, "priceType": "m2"},
                  "boxHeightMm": 180,
                  "widthMm": 1500,
                  "heightWithBoxMm": 2000,
                  "count": 1
                }
                """;

        mvc.perform(post("/api/v1/quote/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile").value("PA39"))
                .andExpect(jsonPath("$.unitPriceNet").value(600.00));
    }
}
