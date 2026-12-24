CREATE TABLE assembleia (
    id UUID PRIMARY KEY,
    grupo_id UUID NOT NULL,
    numero INTEGER NOT NULL,
    data_assembleia DATE NOT NULL,
    apurada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    versao_regras VARCHAR(20) NOT NULL,
    premios_loteria_federal VARCHAR(255) NOT NULL,
    entrada_json CLOB NOT NULL,
    resultado_json CLOB NOT NULL,
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_assembleia_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id),
    CONSTRAINT uk_assembleia_grupo_numero UNIQUE (grupo_id, numero)
);
