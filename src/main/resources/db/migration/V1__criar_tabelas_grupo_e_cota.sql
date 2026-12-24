CREATE TABLE grupo (
    id UUID PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tamanho INTEGER NOT NULL,
    valor_credito NUMERIC(19, 2) NOT NULL,
    fundo_disponivel NUMERIC(19, 2) NOT NULL,
    estrategia_aproximacao VARCHAR(40) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    versao BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE grupo_modalidade (
    grupo_id UUID NOT NULL,
    modalidade VARCHAR(30) NOT NULL,
    PRIMARY KEY (grupo_id, modalidade),
    CONSTRAINT fk_grupo_modalidade_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id)
);

CREATE TABLE cota (
    id UUID PRIMARY KEY,
    grupo_id UUID NOT NULL,
    numero INTEGER NOT NULL,
    consorciado_nome VARCHAR(120) NOT NULL,
    consorciado_email VARCHAR(255),
    situacao VARCHAR(20) NOT NULL,
    contemplada BOOLEAN NOT NULL,
    contemplada_na_assembleia INTEGER,
    credito_liberado BOOLEAN NOT NULL,
    CONSTRAINT fk_cota_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id),
    CONSTRAINT uk_cota_grupo_numero UNIQUE (grupo_id, numero)
);
