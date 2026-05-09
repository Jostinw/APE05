package com.unl.automata.model;

import java.util.List;

/**
 * Objeto que envuelve el resultado completo de la evaluación de una cadena
 * en cualquiera de los Autómatas.
 */
public class ValidationResult {
    private boolean esValida;
    private String mensaje;
    private List<Step> recorrido;

    public ValidationResult() {}

    public ValidationResult(boolean esValida, String mensaje, List<Step> recorrido) {
        this.esValida = esValida;
        this.mensaje = mensaje;
        this.recorrido = recorrido;
    }

    public boolean isEsValida() { return esValida; }
    public void setEsValida(boolean esValida) { this.esValida = esValida; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public List<Step> getRecorrido() { return recorrido; }
    public void setRecorrido(List<Step> recorrido) { this.recorrido = recorrido; }
}
