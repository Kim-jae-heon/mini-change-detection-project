CREATE TABLE tb_cdi_pipeline_status (
    chn_dtct_id     VARCHAR(40) PRIMARY KEY,
    ready_status    VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (ready_status    IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    load_status     VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (load_status     IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    mpng_status     VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (mpng_status     IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    nat_prop_status VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (nat_prop_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    done_status     VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (done_status     IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    ready_started_at     TIMESTAMP NULL, ready_ended_at     TIMESTAMP NULL,
    load_started_at      TIMESTAMP NULL, load_ended_at      TIMESTAMP NULL,
    mpng_started_at      TIMESTAMP NULL, mpng_ended_at      TIMESTAMP NULL,
    nat_prop_started_at  TIMESTAMP NULL, nat_prop_ended_at  TIMESTAMP NULL,
    done_started_at      TIMESTAMP NULL, done_ended_at      TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);