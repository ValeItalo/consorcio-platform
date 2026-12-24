package com.consorcioplatform.cota;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

@Entity
@Table(
        name = "cota",
        uniqueConstraints = @UniqueConstraint(name = "uk_cota_grupo_numero", columnNames = {"grupo_id", "numero"})
)
public class Cota {

    @Id
    private UUID id;

    @Column(name = "grupo_id", nullable = false, updatable = false)
    private UUID grupoId;

    @Column(nullable = false, updatable = false)
    private int numero;

    @Embedded
    private Consorciado consorciado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoCota situacao;

    @Column(nullable = false)
    private boolean contemplada;

    @Column(name = "contemplada_na_assembleia")
    private Integer contempladaNaAssembleia;

    @Column(name = "credito_liberado", nullable = false)
    private boolean creditoLiberado;

    protected Cota() {
    }

    public Cota(UUID id, UUID grupoId, int numero, Consorciado consorciado) {
        this.id = id;
        this.grupoId = grupoId;
        this.numero = numero;
        this.consorciado = consorciado;
        this.situacao = SituacaoCota.ADIMPLENTE;
        this.contemplada = false;
        this.contempladaNaAssembleia = null;
        this.creditoLiberado = false;
    }

    public void alterarSituacao(SituacaoCota novaSituacao) {
        this.situacao = novaSituacao;
    }

    public void marcarContemplada(int numeroAssembleia) {
        this.contemplada = true;
        this.contempladaNaAssembleia = numeroAssembleia;
    }

    public UUID getId() {
        return id;
    }

    public UUID getGrupoId() {
        return grupoId;
    }

    public int getNumero() {
        return numero;
    }

    public Consorciado getConsorciado() {
        return consorciado;
    }

    public SituacaoCota getSituacao() {
        return situacao;
    }

    public boolean isContemplada() {
        return contemplada;
    }

    public Integer getContempladaNaAssembleia() {
        return contempladaNaAssembleia;
    }

    public boolean isCreditoLiberado() {
        return creditoLiberado;
    }
}
