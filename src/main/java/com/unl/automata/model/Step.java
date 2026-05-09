package com.unl.automata.model;

/**
 * Representa un paso individual dentro del recorrido del Autómata (AFD).
 * Ayuda a visualizar el historial en la tabla de transiciones del Frontend.
 */
public class Step {
    private String estadoActual;
    private String entrada;
    private String estadoSiguiente;
    private boolean aceptado;

    public Step() {}

    public Step(String estadoActual, String entrada, String estadoSiguiente, boolean aceptado) {
        this.estadoActual = estadoActual;
        this.entrada = entrada;
        this.estadoSiguiente = estadoSiguiente;
        this.aceptado = aceptado;
    }

    public String getEstadoActual() { return estadoActual; }
    public void setEstadoActual(String estadoActual) { this.estadoActual = estadoActual; }

    public String getEntrada() { return entrada; }
    public void setEntrada(String entrada) { this.entrada = entrada; }

    public String getEstadoSiguiente() { return estadoSiguiente; }
    public void setEstadoSiguiente(String estadoSiguiente) { this.estadoSiguiente = estadoSiguiente; }

    public boolean isAceptado() { return aceptado; }
    public void setAceptado(boolean aceptado) { this.aceptado = aceptado; }
}
