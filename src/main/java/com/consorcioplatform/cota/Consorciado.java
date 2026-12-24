package com.consorcioplatform.cota;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Consorciado {

    @Column(name = "consorciado_nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "consorciado_email", length = 255)
    private String email;

    protected Consorciado() {
    }

    public Consorciado(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }
}
