CREATE TABLE lote_erros (
    id          UUID            PRIMARY KEY,
    lote_id     UUID            NOT NULL,
    linha       INT             NOT NULL,
    email       VARCHAR(255),
    motivo      VARCHAR(255)    NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_lote_erros_lote
        FOREIGN KEY (lote_id) REFERENCES lotes (id) ON DELETE CASCADE
);

CREATE INDEX idx_lote_erros_lote_id ON lote_erros (lote_id);
