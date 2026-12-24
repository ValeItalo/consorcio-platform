package com.consorcioplatform.grupo;

import com.consorcioplatform.apuracao.dominio.TipoEstrategiaAproximacao;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "grupo")
public class Grupo {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, updatable = false)
    private int tamanho;

    @Column(name = "valor_credito", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal valorCredito;

    @Column(name = "fundo_disponivel", nullable = false, precision = 19, scale = 2)
    private BigDecimal fundoDisponivel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "grupo_modalidade", joinColumns = @JoinColumn(name = "grupo_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "modalidade", nullable = false, length = 30)
    private Set<ModalidadeContemplacao> modalidadesPermitidas = EnumSet.noneOf(ModalidadeContemplacao.class);

    @Enumerated(EnumType.STRING)
    @Column(name = "estrategia_aproximacao", nullable = false, length = 40)
    private TipoEstrategiaAproximacao estrategiaAproximacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "sessao_id", nullable = false, length = 64, updatable = false)
    private String sessaoId;

    @Version
    @Column(nullable = false)
    private Long versao;

    protected Grupo() {
    }

    public Grupo(
            UUID id,
            String nome,
            int tamanho,
            BigDecimal valorCredito,
            BigDecimal fundoDisponivel,
            Set<ModalidadeContemplacao> modalidadesPermitidas,
            TipoEstrategiaAproximacao estrategiaAproximacao,
            Instant criadoEm) {
        this(id, nome, tamanho, valorCredito, fundoDisponivel,
                modalidadesPermitidas, estrategiaAproximacao, criadoEm, "default");
    }

    public Grupo(
            UUID id,
            String nome,
            int tamanho,
            BigDecimal valorCredito,
            BigDecimal fundoDisponivel,
            Set<ModalidadeContemplacao> modalidadesPermitidas,
            TipoEstrategiaAproximacao estrategiaAproximacao,
            Instant criadoEm,
            String sessaoId) {
        this.id = id;
        this.nome = nome;
        this.tamanho = tamanho;
        this.valorCredito = valorCredito.setScale(2, RoundingMode.UNNECESSARY);
        this.fundoDisponivel = fundoDisponivel.setScale(2, RoundingMode.UNNECESSARY);
        this.modalidadesPermitidas = EnumSet.copyOf(modalidadesPermitidas);
        this.estrategiaAproximacao = estrategiaAproximacao;
        this.criadoEm = criadoEm;
        this.sessaoId = sessaoId;
    }

    public void atualizarFundoDisponivel(BigDecimal novoFundo) {
        this.fundoDisponivel = novoFundo.setScale(2, RoundingMode.UNNECESSARY);
    }

    public boolean permiteModalidade(ModalidadeContemplacao modalidade) {
        return modalidadesPermitidas.contains(modalidade);
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getTamanho() {
        return tamanho;
    }

    public BigDecimal getValorCredito() {
        return valorCredito;
    }

    public BigDecimal getFundoDisponivel() {
        return fundoDisponivel;
    }

    public Set<ModalidadeContemplacao> getModalidadesPermitidas() {
        return Collections.unmodifiableSet(modalidadesPermitidas);
    }

    public TipoEstrategiaAproximacao getEstrategiaAproximacao() {
        return estrategiaAproximacao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Long getVersao() {
        return versao;
    }
}
