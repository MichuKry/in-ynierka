package com.wycena.cennik.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PricelistController {

    @GetMapping("/pricelist")
    public Map<String, List<Map<String, Object>>> getPricelist() {
        Map<String, Object> model = new HashMap<>();
        model.put("id", 1);
        model.put("name", "SN/SR ALU NATYNKOWA");
        model.put("category", "ROLETY");

        Map<String, Object> color = new HashMap<>();
        color.put("id", 1);
        color.put("name", "Biały");
        color.put("hex", "#FFFFFF");

        Map<String, Object> motor = new HashMap<>();
        motor.put("id", 1);
        motor.put("name", "Somfy Ilmo 6/17");
        motor.put("nm", 6);

        Map<String, Object> doplaty = new HashMap<>();
        doplaty.put("id", 1);
        doplaty.put("name", "Pilot 5-kanałowy");
        doplaty.put("price", 150);

        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        result.put("modele", Arrays.asList(model));
        result.put("kolory", Arrays.asList(color));
        result.put("silniki", Arrays.asList(motor));
        result.put("doplaty", Arrays.asList(doplaty));

        return result;
    }
}
