package com.unl.automata.service;

import com.unl.automata.model.Step;
import com.unl.automata.model.ValidationResult;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para el Autómata de Telemetría IoT.
 * AFD optimizado: 4 estados (q0, q1, q2, q3)
 * Estado de Aceptación: q2
 * Alfabeto: r (HDR), h (HUM), t (TEMP), c (CRC)
 * Flujo: q0(r)->q1, q1(h/t)->q3, q1(c)->q2, q3(h/t)->q3, q3(c)->q2
 */
@Service("telemetryService")
public class TelemetryService implements AutomataService {

    @Override
    public ValidationResult validate(String entrada) {
        List<Step> recorrido = new ArrayList<>();
        String currentState = "q0";
        boolean aceptado = false;

        if (entrada == null || entrada.isEmpty()) {
            return new ValidationResult(false, "Entrada vacía no válida", recorrido);
        }

        for (int i = 0; i < entrada.length(); i++) {
            char symbol = entrada.charAt(i);
            String nextState = transition(currentState, symbol);

            recorrido.add(new Step(currentState, String.valueOf(symbol), nextState, false));

            if (nextState.equals("q_error")) {
                return new ValidationResult(false, "Símbolo o transición inválida: " + symbol, recorrido);
            }
            currentState = nextState;
        }

        if (currentState.equals("q2")) {
            aceptado = true;
            // Actualizar el último paso para indicar que llegó a un estado de aceptación
            if (!recorrido.isEmpty()) {
                recorrido.get(recorrido.size() - 1).setAceptado(true);
            }
            return new ValidationResult(true, "Cadena válida: Transacción completada", recorrido);
        } else {
            return new ValidationResult(false, "Cadena incompleta. Estado final: " + currentState, recorrido);
        }
    }

    private String transition(String state, char symbol) {
        return switch (state) {
            case "q0" -> (symbol == 'r') ? "q1" : "q_error"; // Inicio de trama (HDR)
            case "q1" -> (symbol == 'h' || symbol == 't') ? "q3" : // Lectura de sensores
                    (symbol == 'c') ? "q2" : "q_error"; // Aceptación directa (cero sensores)
            case "q3" -> (symbol == 'h' || symbol == 't') ? "q3" : // Bucle determinista de lecturas
                    (symbol == 'c') ? "q2" : "q_error"; // Cierre de trama (CRC)
            case "q2" -> "q_error"; // Estado de aceptación final
            default -> "q_error";
        };
    }
}
