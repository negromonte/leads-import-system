CREATE TABLE leads (
    id          UUID            PRIMARY KEY,
    nome        VARCHAR(255)    NOT NULL,
    email       VARCHAR(255)    UNIQUE NOT NULL,
    telefone    VARCHAR(20),
    origem      VARCHAR(100),
    data_cadastro DATE,
    lote_id     UUID,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_leads_email   ON leads (email);
CREATE INDEX idx_leads_nome    ON leads (nome);
CREATE INDEX idx_leads_origem  ON leads (origem);
CREATE INDEX idx_leads_lote_id ON leads (lote_id);
