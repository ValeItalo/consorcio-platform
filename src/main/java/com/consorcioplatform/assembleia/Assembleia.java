package com.consorcioplatform.assembleia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "assembleia",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_assembleia_grupo_numero",
                columnNames = {"grupo_id", "numero"}
        )
)
public class Assembleia {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "grupo_id", nullable = false, updatable = false)
    private UUID grupoId;

    @Column(nullable = false, updatable = false)
    private int numero;

    @Column(name = "data_assembleia", nullable = false, updatable = false)
    private LocalDate dataAssembleia;

    @Column(name = "apurada_em", nullable = false, updatable = false)
    private Instant apuradaEm;

    @Column(name = "versao_regras", nullable = false, length = 20, updatable = false)
    private String versaoRegras;

    @Column(name = "premios_loteria_federal", nullable = false, length = 255, updatable = false)
    private String premiosLoteriaFederal;

    @Lob
    @Column(name = "entrada_json", nullable = false, updatable = false)
    private String entradaJson;

    @Lob
    @Column(name = "resultado_json", nullable = false, updatable = false)
    private String resultadoJson;

    @Column(name = "criada_em", nullable = false, updatable = false)
    private Instant criadaEm;

    protected Assembleia() {
    }

    public Assembleia(
            UUID id,
            UUID grupoId,
            int numero,
            LocalDate dataAssembleia,
            Instant apuradaEm,
            String versaoRegras,
            String premiosLoteriaFederal,
            String entradaJson,
            String resultadoJson,
            Instant criadaEm) {
        this.id = id;
        this.grupoId = grupoId;
        this.numero = numero;
        this.dataAssembleia = dataAssembleia;
        this.apuradaEm = apuradaEm;
        this.versaoRegras = versaoRegras;
        this.premiosLoteriaFederal = premiosLoteriaFederal;
        this.entradaJson = entradaJson;
        this.resultadoJson = resultadoJson;
        this.criadaEm = criadaEm;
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

    public LocalDate getDataAssembleia() {
        return dataAssembleia;
    }

    public Instant getApuradaEm() {
        return apuradaEm;
    }

    public String getVersaoRegras() {
        return versaoRegras;
    }

    public String getPremiosLoteriaFederal() {
        return premiosLoteriaFederal;
    }

    public String getEntradaJson() {
        return entradaJson;
    }

    public String getResultadoJson() {
        return resultadoJson;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}
