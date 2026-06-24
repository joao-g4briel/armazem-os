package com.armazemos.armazem.enums;

public enum UnidadeMedida {
    UN("UN", "Unidade"),
    KG("KG", "Quilograma"),
    G("G",   "Grama"),
    M("M",   "Metro"),
    M2("M2", "Metro quadrado"),
    M3("M3", "Metro cúbico"),
    L("L",   "Litro"),
    PC("PC", "Peça"),
    CX("CX", "Caixa"),
    SC("SC", "Saco"),
    VB("VB", "Verba"),
    BR("BR", "Barra"),
    FD("FD", "Fardo");

    private final String codigo;
    private final String descricao;

    UnidadeMedida(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }
    public String getCodigo()    { return codigo; }
    public String getDescricao() { return descricao; }
    public String getLabel()     { return codigo + " – " + descricao; }
}
