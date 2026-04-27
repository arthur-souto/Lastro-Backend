CREATE TABLE carriers (
                          id                       UUID          PRIMARY KEY DEFAULT gen_random_uuid(),

-- Identity
                          name                     VARCHAR(200)  NOT NULL,
                          slug                     VARCHAR(100)  UNIQUE NOT NULL,
                          cnpj                     VARCHAR(14)   UNIQUE NOT NULL,
                          fantasy_name             VARCHAR(100),
                          size_range               VARCHAR(30)   CHECK (size_range IN ('1-10','11-50','51-200','201+')),

-- Plan & billing
                          plan                     VARCHAR(20)   NOT NULL DEFAULT 'ESSENCIAL'
                              CHECK (plan IN ('ESSENCIAL', 'PROFISSIONAL', 'PREMIUM', 'ENTERPRISE')),
                          trial_ends_at            TIMESTAMPTZ,

-- Contact
                          phone_number             VARCHAR(20)   NOT NULL,
                          whatsapp_number          VARCHAR(20),
                          default_email            VARCHAR(120)  UNIQUE NOT NULL,

-- Fiscal data (feeds pricing engine)
                          state_registration       VARCHAR(20),
                          municipal_registration   VARCHAR(20),
                          tax_regime               VARCHAR(20)   NOT NULL DEFAULT 'SIMPLES'
                              CHECK (tax_regime IN ('SIMPLES', 'LUCRO_PRESUMIDO', 'LUCRO_REAL')),
                          cnae                     VARCHAR(7),

-- Proposal branding
                          logo_url                 VARCHAR(500),
                          primary_color            VARCHAR(7)    DEFAULT '#1B3A5C',
                          proposal_signature_name  VARCHAR(100),
                          proposal_signature_title VARCHAR(100),
                          proposal_closing_text    TEXT,

-- Commercial defaults (pre-fill on new quotes, overridable per quote)
                          default_payment_terms    INTEGER       NOT NULL DEFAULT 30,
                          default_proposal_validity INTEGER      NOT NULL DEFAULT 5,
                          default_margin_pct       NUMERIC(5,2),
                          default_insurance_pct    NUMERIC(5,2),
                          default_gr_pct           NUMERIC(5,2),

-- Control
                          is_active                BOOLEAN       NOT NULL DEFAULT TRUE,
                          created_at               TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
                          updated_at               TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE carrier_members (
                                 id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                 carrier_id   UUID        NOT NULL REFERENCES carriers(id) ON DELETE CASCADE,
                                 user_id      UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,

                                 role         VARCHAR(30) NOT NULL DEFAULT 'SELLER'
                                     CHECK (role IN (
                                                     'OWNER',           -- dono da conta, acesso total + billing
                                                     'ADMIN',           -- administrador, acesso total exceto billing
                                                     'COMMERCIAL',      -- gestor comercial: CRM, propostas, relatórios
                                                     'SELLER',          -- vendedor: clientes, cotações e próprias propostas
                                                     'OPERATIONAL',     -- operacional: visualização de propostas aprovadas
                                                     'FINANCIAL'        -- financeiro: valores, margens e relatórios
                                         )),

    -- granular permission overrides (nullable = use role default)
                                 can_view_margin          BOOLEAN,   -- quem vê margem
                                 can_edit_pricing         BOOLEAN,   -- quem altera tabela de custos
                                 can_send_proposal        BOOLEAN,   -- quem envia proposta
                                 can_approve_discount     BOOLEAN,   -- quem aprova desconto
                                 can_access_reports       BOOLEAN,   -- quem acessa relatórios
                                 can_manage_users         BOOLEAN,   -- quem cadastra/edita usuários

                                 is_active    BOOLEAN     NOT NULL DEFAULT TRUE,
                                 created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                 updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                 UNIQUE (carrier_id, user_id)
);