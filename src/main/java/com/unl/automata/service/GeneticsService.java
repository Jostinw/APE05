package com.unl.automata.service;

import com.unl.automata.model.Step;
import com.unl.automata.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para el Autómata de Marcadores Genéticos.
 * Búsqueda de subcadena (DFA Subconjuntos):
 * q0 {0}, q1 {1, 0}, q2 {2, 0}, q3 {2, 1, 0}, q4 {2, 3, 0}
 * Alfabeto: k, g, f, x (cualquier otro)
 */
@Service("geneticsService")
public class GeneticsService implements AutomataService {

    /**
     * Procesa la cadena genética símbolo a símbolo buscando el patrón determinista.
     * Este autómata incluye bucles de retorno por lo que no se detiene ante caracteres inesperados.
     * 
     * @param entrada Cadena de texto con la secuencia genética a evaluar (case-insensitive).
     * @return ValidationResult indicando si la cadena termina en el estado de aceptación (q4).
     */
    @Override
    public ValidationResult validate(String entrada) {
        List<Step> recorrido = new ArrayList<>();
        String currentState = "q0";
        boolean aceptado = false;

        if (entrada == null || entrada.isEmpty()) {
            return new ValidationResult(false, "Entrada vacía no válida", recorrido);
        }

        for (int i = 0; i < entrada.length(); i++) {
            // Conversión estricta a minúsculas (case-insensitive)
            char symbol = Character.toLowerCase(entrada.charAt(i));
            String nextState = transition(currentState, symbol);

            recorrido.add(new Step(currentState, String.valueOf(symbol), nextState, false));

            // El autómata no se detiene prematuramente. Ante secuencias que rompen 
            // el patrón, los bucles de retorno lo regresan a q0 o q2 para seguir buscando.
            currentState = nextState;
        }

        if (currentState.equals("q4")) {
            aceptado = true;
            if (!recorrido.isEmpty()) {
                recorrido.get(recorrido.size() - 1).setAceptado(true);
            }
            return new ValidationResult(true, "Secuencia genética válida", recorrido);
        } else {
            return new ValidationResult(false, "Secuencia incompleta. Estado final: " + currentState, recorrido);
        }
    }

    /**
     * Matriz de transiciones DFA por subconjuntos para el patrón genético.
     * 
     * @param state El estado actual en la simulación.
     * @param symbol El símbolo genético actual (convertido a minúsculas).
     * @return El siguiente estado según la tabla de transiciones determinista.
     */
    private String transition(String state, char symbol) {
        return switch (state) {
            case "q0" -> (symbol == 'k') ? "q1" : "q0"; // Busca la K inicial, caso contrario sigue en q0
            case "q1" -> (symbol == 'k') ? "q1" : (symbol == 'g') ? "q2" : "q0"; // K mantiene, G avanza a q2, resto a q0
            case "q2" -> (symbol == 'k') ? "q3" : (symbol == 'f') ? "q4" : "q2"; // K a q3, F a q4 (acepta), resto cicla en q2
            case "q3" -> (symbol == 'k') ? "q3" : (symbol == 'f') ? "q4" : "q2"; // K mantiene, F a q4 (acepta), resto a q2
            case "q4" -> (symbol == 'f') ? "q4" : (symbol == 'k') ? "q3" : "q2"; // F mantiene aceptación, K a q3, resto a q2
            default -> "q0";
        };
    }
}
