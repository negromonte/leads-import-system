CREATE TABLE lotes (
    id              UUID            PRIMARY KEY,
    nome_arquivo    VARCHAR(500)    NOT NULL,
    status          VARCHAR(50)     NOT NULL DEFAULT 'AGUARDANDO_PROCESSAMENTO',
    total_linhas    INT             NOT NULL DEFAULT 0,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

ALTER TABLE leads
    ADD CONSTRAINT fk_leads_lote
    FOREIGN KEY (lote_id) REFERENCES lotes (id);
