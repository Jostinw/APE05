package com.unl.automata.service;

import com.unl.automata.model.Step;
import com.unl.automata.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para el Autómata de E-commerce.
 * Comportamiento resiliente (DFA): h s+ c
 * q0 (Inicio), q1 (Home), q2 (Search), q3 (Cart - Aceptación)
 * Alfabeto: h, s, c, x (cualquier otro)
 */
@Service("ecommerceService")
public class EcommerceService implements AutomataService {

    /**
     * Simula el flujo de navegación de un usuario en un entorno E-commerce.
     * Emplea comportamiento resiliente que redirige al usuario ante acciones inválidas.
     * 
     * @param entrada Cadena de texto representando las acciones del usuario.
     * @return ValidationResult que confirma si el usuario logró llegar al carrito (q3).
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
            // Conversión estricta a minúsculas
            char symbol = Character.toLowerCase(entrada.charAt(i));
            String nextState = transition(currentState, symbol);

            recorrido.add(new Step(currentState, String.valueOf(symbol), nextState, false));

            // El autómata es resiliente y no se detiene ante errores.
            // Según el diagrama de estados, reinicia el flujo a q0 o q1 según corresponda.
            currentState = nextState;
        }

        if (currentState.equals("q3")) {
            aceptado = true;
            if (!recorrido.isEmpty()) {
                recorrido.get(recorrido.size() - 1).setAceptado(true);
            }
            return new ValidationResult(true, "Flujo de compra completado exitosamente", recorrido);
        } else {
            return new ValidationResult(false, "Flujo de compra incompleto. Estado final: " + currentState, recorrido);
        }
    }

    /**
     * Define las transiciones deterministas del carrito de compras.
     * Garantiza resiliencia redireccionando acciones inválidas a estados seguros.
     * 
     * @param state El estado actual de navegación (ej. "q0" Inicio).
     * @param symbol Acción ejecutada por el usuario ('h', 's', 'c', u otros).
     * @return Estado actualizado del flujo de usuario.
     */
    private String transition(String state, char symbol) {
        return switch (state) {
            case "q0" -> (symbol == 'h') ? "q1" : "q0"; // Va a Home, o espera en q0
            case "q1" -> (symbol == 'h') ? "q1" : (symbol == 's') ? "q2" : "q0"; // Repite Home, va a Search, o reinicia
            case "q2" -> (symbol == 's') ? "q2" : (symbol == 'c') ? "q3" : (symbol == 'h') ? "q1" : "q0"; // Multiples
                                                                                                          // Searches,
                                                                                                          // Cart, reset
                                                                                                          // a Home, o
                                                                                                          // reinicia
            case "q3" -> (symbol == 'h') ? "q1" : "q0"; // Nuevo ciclo a Home, o reinicia
            default -> "q0";
        };
    }
}
