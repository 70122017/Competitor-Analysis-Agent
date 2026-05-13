CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE analysis_task (
    task_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    title varchar(200) NOT NULL,
    target_company varchar(200) NOT NULL,
    competitors jsonb NOT NULL,
    industry varchar(120),
    region varchar(20),
    language varchar(20) NOT NULL,
    objective text NOT NULL,
    status varchar(30) NOT NULL,
    latest_run_id uuid,
    options jsonb NOT NULL,
    created_by varchar(100),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE task_run (
    run_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    status varchar(30) NOT NULL,
    trigger_type varchar(30) NOT NULL,
    mock_mode boolean NOT NULL DEFAULT false,
    llm_provider varchar(30) NOT NULL,
    fallback_llm_provider varchar(30),
    current_node varchar(80),
    failed_node varchar(80),
    error_code varchar(80),
    error_message text,
    started_at timestamptz,
    ended_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE analysis_task
    ADD CONSTRAINT fk_analysis_task_latest_run
    FOREIGN KEY (latest_run_id) REFERENCES task_run(run_id);

CREATE TABLE agent_step_log (
    step_log_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    run_id uuid NOT NULL REFERENCES task_run(run_id),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    node_name varchar(80) NOT NULL,
    trace_id varchar(120),
    attempt_no int NOT NULL DEFAULT 1,
    status varchar(30) NOT NULL,
    message text,
    input_ref varchar(200),
    output_ref varchar(200),
    token_usage jsonb,
    prompt_tokens int,
    completion_tokens int,
    total_tokens int,
    prompt_version varchar(40),
    model_name varchar(120),
    validation_errors jsonb,
    estimated_cost_usd numeric(12,6),
    error_code varchar(80),
    error_message text,
    started_at timestamptz NOT NULL,
    ended_at timestamptz
);

CREATE TABLE source_document (
    source_document_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    run_id uuid REFERENCES task_run(run_id),
    title varchar(500),
    url text,
    domain varchar(255),
    source_type varchar(30) NOT NULL,
    crawl_status varchar(50) NOT NULL,
    fetch_status varchar(50) NOT NULL,
    content_hash varchar(100),
    canonical_url text,
    reliability_score numeric(4,3),
    clean_quality_score numeric(4,3),
    content_summary text,
    published_at timestamptz,
    fetched_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE source_chunk (
    source_chunk_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    source_document_id uuid NOT NULL REFERENCES source_document(source_document_id),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    source_url text,
    source_title varchar(500),
    source_type varchar(30) NOT NULL,
    reliability_score numeric(4,3),
    chunk_index int NOT NULL,
    text text NOT NULL,
    token_count int,
    embedding_ref varchar(200),
    metadata jsonb,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE extracted_fact (
    extracted_fact_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    run_id uuid NOT NULL REFERENCES task_run(run_id),
    source_document_id uuid NOT NULL REFERENCES source_document(source_document_id),
    source_chunk_id uuid NOT NULL REFERENCES source_chunk(source_chunk_id),
    fact_type varchar(30) NOT NULL,
    claim text NOT NULL,
    metric_name varchar(120),
    metric_value numeric(18,6),
    metric_unit varchar(50),
    confidence numeric(4,3) NOT NULL,
    extraction_prompt_version varchar(40) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE report (
    report_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    run_id uuid NOT NULL REFERENCES task_run(run_id),
    version int NOT NULL,
    is_active boolean NOT NULL DEFAULT true,
    report_type varchar(50) NOT NULL,
    status varchar(30) NOT NULL,
    format varchar(30) NOT NULL,
    title varchar(300) NOT NULL,
    summary text,
    content text NOT NULL,
    review_score numeric(4,3),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_report_task_version UNIQUE (task_id, version)
);

CREATE TABLE report_citation (
    citation_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id uuid NOT NULL REFERENCES report(report_id),
    report_version int NOT NULL,
    source_document_id uuid NOT NULL REFERENCES source_document(source_document_id),
    source_chunk_id uuid NOT NULL REFERENCES source_chunk(source_chunk_id),
    extracted_fact_id uuid REFERENCES extracted_fact(extracted_fact_id),
    section_key varchar(100) NOT NULL,
    quote text,
    url text,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE agent_state_snapshot (
    snapshot_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id uuid NOT NULL REFERENCES analysis_task(task_id),
    run_id uuid NOT NULL REFERENCES task_run(run_id),
    node_name varchar(80) NOT NULL,
    state_version varchar(40) NOT NULL,
    state_json jsonb NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE idempotency_record (
    idempotency_key varchar(120) PRIMARY KEY,
    request_id varchar(120) NOT NULL,
    request_hash varchar(100) NOT NULL,
    resource_type varchar(50) NOT NULL,
    resource_id uuid,
    response_json jsonb,
    created_at timestamptz NOT NULL DEFAULT now(),
    expires_at timestamptz NOT NULL
);

CREATE INDEX idx_task_run_task_id ON task_run(task_id);
CREATE INDEX idx_agent_step_log_run_id ON agent_step_log(run_id);
CREATE INDEX idx_agent_step_log_task_node ON agent_step_log(task_id, node_name);
CREATE INDEX idx_source_document_task_id ON source_document(task_id);
CREATE INDEX idx_source_document_hash ON source_document(content_hash);
CREATE INDEX idx_source_chunk_document_id ON source_chunk(source_document_id);
CREATE INDEX idx_extracted_fact_task_id ON extracted_fact(task_id);
CREATE INDEX idx_report_task_active ON report(task_id, is_active);
CREATE INDEX idx_report_citation_report_id ON report_citation(report_id);
CREATE INDEX idx_agent_state_snapshot_run_id ON agent_state_snapshot(run_id);
CREATE INDEX idx_idempotency_record_request_id ON idempotency_record(request_id);
