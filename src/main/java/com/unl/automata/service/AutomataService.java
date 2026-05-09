package com.unl.automata.service;

import com.unl.automata.model.ValidationResult;

/**
 * Interfaz base para unifique la ejecución de la validación determinista.
 */
public interface AutomataService {
    
    /**
     * Valida una secuencia de entrada (cadena) según las reglas del AFD.
     * 
     * @param entrada Cadena de texto a procesar.
     * @return ValidationResult conteniendo si fue exitosa, mensaje y pasos.
     */
    ValidationResult validate(String entrada);
}
