package com.armazemos.armazem.enums;

public enum PerfilUsuario {
    ADMIN("Administrador"),
    OPERADOR("Operador"),
    VISUALIZADOR("Visualizador");

    private final String label;

    PerfilUsuario(String label) { this.label = label; }
    public String getLabel() { return label; }
}
