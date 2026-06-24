-- ============================================================
--  ArmazémOS - Schema Inicial
-- ============================================================

-- Usuários do sistema
CREATE TABLE usuarios (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(150)        NOT NULL,
    email       VARCHAR(150)        NOT NULL UNIQUE,
    senha       VARCHAR(255)        NOT NULL,
    perfil      VARCHAR(30)         NOT NULL DEFAULT 'OPERADOR', -- ADMIN, OPERADOR, VISUALIZADOR
    ativo       BOOLEAN             NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP           NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP         NOT NULL DEFAULT NOW()
);

-- Categorias de produto
CREATE TABLE categorias (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(100)        NOT NULL UNIQUE,
    descricao   VARCHAR(255),
    ativo       BOOLEAN             NOT NULL DEFAULT TRUE
);

-- Fornecedores
CREATE TABLE fornecedores (
    id          BIGSERIAL PRIMARY KEY,
    razao_social VARCHAR(200)       NOT NULL,
    nome_fantasia VARCHAR(200),
    cnpj        VARCHAR(18)         UNIQUE,
    telefone    VARCHAR(20),
    email       VARCHAR(150),
    contato     VARCHAR(150),
    observacoes TEXT,
    ativo       BOOLEAN             NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- Produtos
CREATE TABLE produtos (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(50)     NOT NULL UNIQUE,
    nome            VARCHAR(200)    NOT NULL,
    descricao       TEXT,
    unidade         VARCHAR(20)     NOT NULL DEFAULT 'UN', -- UN, KG, M, M2, M3, L, PC, CX, SC
    preco_custo     NUMERIC(12,2)   NOT NULL DEFAULT 0,
    preco_venda     NUMERIC(12,2)   NOT NULL DEFAULT 0,
    estoque_minimo  NUMERIC(12,3)   NOT NULL DEFAULT 0,
    estoque_maximo  NUMERIC(12,3),
    localizacao     VARCHAR(50),    -- ex: "Prateleira A-3"
    categoria_id    BIGINT          REFERENCES categorias(id),
    fornecedor_id   BIGINT          REFERENCES fornecedores(id),
    ativo           BOOLEAN         NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP       NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Estoque atual (saldo por produto)
CREATE TABLE estoque (
    id              BIGSERIAL PRIMARY KEY,
    produto_id      BIGINT          NOT NULL UNIQUE REFERENCES produtos(id),
    quantidade      NUMERIC(12,3)   NOT NULL DEFAULT 0,
    atualizado_em   TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Movimentações de estoque
CREATE TABLE movimentacoes_estoque (
    id              BIGSERIAL PRIMARY KEY,
    produto_id      BIGINT          NOT NULL REFERENCES produtos(id),
    usuario_id      BIGINT          REFERENCES usuarios(id),
    tipo            VARCHAR(20)     NOT NULL, -- ENTRADA, SAIDA, AJUSTE, DEVOLUCAO
    quantidade      NUMERIC(12,3)   NOT NULL,
    custo_unitario  NUMERIC(12,2),
    motivo          VARCHAR(255),
    documento_ref   VARCHAR(100),   -- NF, pedido, etc.
    saldo_anterior  NUMERIC(12,3)   NOT NULL DEFAULT 0,
    saldo_posterior NUMERIC(12,3)   NOT NULL DEFAULT 0,
    criado_em       TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Índices
CREATE INDEX idx_produtos_categoria    ON produtos(categoria_id);
CREATE INDEX idx_produtos_fornecedor   ON produtos(fornecedor_id);
CREATE INDEX idx_produtos_ativo        ON produtos(ativo);
CREATE INDEX idx_movimentacoes_produto ON movimentacoes_estoque(produto_id);
CREATE INDEX idx_movimentacoes_tipo    ON movimentacoes_estoque(tipo);
CREATE INDEX idx_movimentacoes_data    ON movimentacoes_estoque(criado_em);
