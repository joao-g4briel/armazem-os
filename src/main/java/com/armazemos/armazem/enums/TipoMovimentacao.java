package com.armazemos.armazem.enums;

public enum TipoMovimentacao {
    ENTRADA("Entrada",     "success"),
    SAIDA("Saída",         "danger"),
    AJUSTE("Ajuste",       "warning"),
    DEVOLUCAO("Devolução", "info");

    private final String label;
    private final String badgeClass;

    TipoMovimentacao(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }
    public String getLabel()      { return label; }
    public String getBadgeClass() { return badgeClass; }
}
