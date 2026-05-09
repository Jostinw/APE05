package com.unl.automata.controller;

import com.unl.automata.model.ValidationResult;
import com.unl.automata.service.AutomataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST que expone los endpoints para validar cadenas
 * contra los diferentes autómatas.
 */
@RestController
@RequestMapping("/api/automata")
public class AutomataController {

    private final AutomataService telemetryService;
    private final AutomataService geneticsService;
    private final AutomataService ecommerceService;

    @Autowired
    public AutomataController(
            @Qualifier("telemetryService") AutomataService telemetryService,
            @Qualifier("geneticsService") AutomataService geneticsService,
            @Qualifier("ecommerceService") AutomataService ecommerceService) {
        this.telemetryService = telemetryService;
        this.geneticsService = geneticsService;
        this.ecommerceService = ecommerceService;
    }

    /**
     * Endpoint centralizado que rutea las peticiones de validación hacia el
     * servicio correspondiente basado en el tipo de autómata (Factory Pattern implícito).
     * 
     * @param payload Mapa JSON conteniendo el "type" (ej. telemetry) y el "input".
     * @return Objeto ValidationResult que Spring Boot serializa automáticamente a JSON.
     */
    @PostMapping("/validate")
    public ValidationResult validateAutomata(@RequestBody Map<String, String> payload) {
        String type = payload.get("type");
        String input = payload.get("input");

        if (type == null || input == null) {
            return new ValidationResult(false, "Petición malformada. Se requiere 'type' e 'input'", null);
        }

        return switch (type.toLowerCase()) {
            case "telemetry" -> telemetryService.validate(input);
            case "genetics" -> geneticsService.validate(input);
            case "ecommerce" -> ecommerceService.validate(input);
            default -> new ValidationResult(false, "Tipo de autómata desconocido: " + type, null);
        };
    }
}
