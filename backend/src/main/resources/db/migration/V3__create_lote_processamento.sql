CREATE TABLE lote_processamento (
    id          UUID        PRIMARY KEY,
    lote_id     UUID        NOT NULL UNIQUE,
    total_linhas INT        NOT NULL DEFAULT 0,
    sucesso     INT         NOT NULL DEFAULT 0,
    erro        INT         NOT NULL DEFAULT 0,
    tempo_ms    BIGINT      NOT NULL DEFAULT 0,
    updated_at  TIMESTAMP   NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_lote_processamento_lote
        FOREIGN KEY (lote_id) REFERENCES lotes (id)
);
