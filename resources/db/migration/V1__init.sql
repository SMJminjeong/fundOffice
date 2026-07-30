-- ============================================================================
-- 펀드 매매 관리 시스템 · V1__init.sql
-- 기준: 설계 리뷰 v0.7 초안 (2026-07-29) — 5개 도메인 · 18개 테이블 · FK 19개
-- 대상: PostgreSQL 18 (Neon) / Flyway
-- 원칙: 기준가 기반 · 상태 흐름 · T+n · 매수 금액/환매 좌수 · 파생값 미저장
--       거래내역 append-only · 정정은 취소 분개(original_trx_id) · 감사 필수
-- 참고: *_code 컬럼은 common_code 값을 담는 VARCHAR (FK 미연결 — 애플리케이션 검증)
-- ============================================================================

-- ─────────────────────────────────────────────
-- 도메인 5 : 공통코드
-- ─────────────────────────────────────────────
CREATE TABLE code_group (
    group_id        VARCHAR(30)  PRIMARY KEY,
    group_name      VARCHAR(50)  NOT NULL,
    description     VARCHAR(200)
);
COMMENT ON TABLE code_group IS '공통코드 그룹 (v0.7 기준 22그룹)';

CREATE TABLE common_code (
    code_id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id        VARCHAR(30)  NOT NULL REFERENCES code_group(group_id),
    code            VARCHAR(30)  NOT NULL,
    code_name       VARCHAR(50)  NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0,
    use_yn          BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_common_code UNIQUE (group_id, code)
);
COMMENT ON TABLE common_code IS '공통코드 값';

-- ─────────────────────────────────────────────
-- 도메인 1 : 펀드 상품
-- ─────────────────────────────────────────────
CREATE TABLE fund_company (
    company_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_name    VARCHAR(100) NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
);
COMMENT ON TABLE fund_company IS '운용사 마스터';

CREATE TABLE fund (
    fund_id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id          BIGINT       NOT NULL REFERENCES fund_company(company_id),
    fund_code           VARCHAR(20)  NOT NULL UNIQUE,        -- 펀드표준코드(협회)
    fund_name           VARCHAR(200) NOT NULL,
    fund_type_code      VARCHAR(30)  NOT NULL,               -- FUND_TYPE
    structure_type_code VARCHAR(30)  NOT NULL,               -- STRUCTURE_TYPE (⚠ 원본 대조 필요)
    risk_grade_code     VARCHAR(30)  NOT NULL,               -- RISK_GRADE
    maturity_date       DATE,                                -- 상품 만기 (개방형은 NULL, v0.4)
    buy_settle_days     INT          NOT NULL DEFAULT 2,     -- 매수 T+n
    redeem_settle_days  INT          NOT NULL DEFAULT 4,     -- 환매 T+n
    status              VARCHAR(20)  NOT NULL DEFAULT 'ON_SALE',
    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);
COMMENT ON TABLE fund IS '상품 마스터';
COMMENT ON COLUMN fund.maturity_date IS '상품 만기 — 구조유형에 따라 계약 만기와 병행(v0.4)';

CREATE TABLE fund_fee (
    fee_id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fund_id          BIGINT        NOT NULL REFERENCES fund(fund_id),
    fee_type_code    VARCHAR(30)   NOT NULL,                 -- FEE_TYPE
    fee_rate         NUMERIC(7,4)  NOT NULL CHECK (fee_rate >= 0),
    fee_base_code    VARCHAR(30)   NOT NULL DEFAULT 'AMOUNT',-- FEE_BASE: AMOUNT/PROFIT (v0.6)
    min_holding_days INT,                                    -- 최소 보유일 조건 (v0.6)
    apply_condition  VARCHAR(300),                           -- 비정형 비고 (v0.6에서 격하)
    effective_date   DATE          NOT NULL
);
COMMENT ON TABLE fund_fee IS '수수료 마스터 — 계산은 FeeCalculator 전략 패턴(v0.6)';
COMMENT ON COLUMN fund_fee.fee_base_code IS '계산기준: 거래금액(AMOUNT)/이익금(PROFIT) — 예: 90일 미만 환매 시 이익금의 70%';

CREATE TABLE fund_terms (
    terms_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fund_id         BIGINT       NOT NULL REFERENCES fund(fund_id),
    terms_type_code VARCHAR(30)  NOT NULL,                   -- TERMS_TYPE
    version         VARCHAR(20)  NOT NULL,                   -- 약관 버전 관리(v0.3)
    effective_date  DATE         NOT NULL,
    file_path       VARCHAR(300),
    CONSTRAINT uq_fund_terms UNIQUE (fund_id, terms_type_code, version)
);
COMMENT ON TABLE fund_terms IS '약관 마스터 (버전 관리, v0.3)';

CREATE TABLE fund_sale_rule (
    rule_id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fund_id               BIGINT        NOT NULL REFERENCES fund(fund_id),
    qualification_code    VARCHAR(30)   NOT NULL DEFAULT 'NONE',  -- QUALIFICATION (⚠)
    min_first_amount      NUMERIC(18,2),                          -- 최초 최소금액
    min_add_amount        NUMERIC(18,2),                          -- 추가 최소금액
    max_amount_per_person NUMERIC(18,2),                          -- 1인당 한도
    max_customer_cnt      INT,                                    -- 가입자 수 제한
    allow_add_buy         BOOLEAN       NOT NULL DEFAULT TRUE,    -- 추가매수 허용
    allow_partial_redeem  BOOLEAN       NOT NULL DEFAULT TRUE,    -- 일부환매 허용
    effective_date        DATE          NOT NULL
);
COMMENT ON TABLE fund_sale_rule IS '판매조건 마스터 — 접수 시 검증, 위반은 RULE_VIOLATION 거절(v0.5)';

CREATE TABLE fund_nav (
    nav_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fund_id     BIGINT        NOT NULL REFERENCES fund(fund_id),
    base_date   DATE          NOT NULL,
    nav_price   NUMERIC(15,4) NOT NULL CHECK (nav_price > 0),   -- 1,000좌당 기준가
    source_code VARCHAR(30)   NOT NULL DEFAULT 'MOCK',          -- NAV_SOURCE (NavProvider)
    fixed_yn    BOOLEAN       NOT NULL DEFAULT FALSE,           -- NAV_FIX 확정 여부
    created_at  TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT uq_fund_nav UNIQUE (fund_id, base_date)
);
COMMENT ON TABLE fund_nav IS '기준가 마스터 — NavProvider(Mock/PublicApi) 적재, NAV_FIX 확정';

-- ─────────────────────────────────────────────
-- 도메인 2 : 고객·계약
-- ─────────────────────────────────────────────
CREATE TABLE customer (
    customer_id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_name       VARCHAR(50)  NOT NULL,
    birth_date          DATE,
    invest_profile_code VARCHAR(30)  NOT NULL,               -- INVEST_PROFILE (적합성 대조)
    status_code         VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE', -- CUSTOMER_STATUS
    phone               VARCHAR(20),
    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);
COMMENT ON TABLE customer IS '고객 마스터';

CREATE TABLE fund_contract (
    contract_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_no    VARCHAR(20)  NOT NULL UNIQUE,
    customer_id    BIGINT       NOT NULL REFERENCES customer(customer_id),
    fund_id        BIGINT       NOT NULL REFERENCES fund(fund_id),
    contract_date  DATE         NOT NULL,
    maturity_date  DATE,                                     -- 계약 만기 (구조유형별, v0.4)
    status_code    VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',   -- CONTRACT_STATUS
    linked_account VARCHAR(50)  NOT NULL                     -- 외부 연결계좌 (예수금 없음, v0.4)
);
COMMENT ON TABLE fund_contract IS '계좌(계약) 마스터 — 펀드 가입 1건 = 계약 1건 = 계좌(v0.4)';

-- ─────────────────────────────────────────────
-- 도메인 4 : 운영·배치 (거래가 참조하므로 먼저 생성)
-- ─────────────────────────────────────────────
CREATE TABLE operator (
    operator_id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    login_id      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,                     -- BCrypt (Spring Security)
    operator_name VARCHAR(50)  NOT NULL,
    role_code     VARCHAR(30)  NOT NULL,                     -- OPERATOR_ROLE (SUPERVISOR=승인 권한)
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);
COMMENT ON TABLE operator IS '운영자 — 백오피스 로그인 주체(v0.2)';

CREATE TABLE business_day (
    cal_date        DATE         PRIMARY KEY,
    is_business_day BOOLEAN      NOT NULL,
    description     VARCHAR(100)                             -- 휴장 사유
);
COMMENT ON TABLE business_day IS '영업일 캘린더 — T+n 산출 단일 근거, 휴장일 배치 SKIP (v0.7)';

CREATE TABLE batch_job_run (
    run_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    job_type_code VARCHAR(30) NOT NULL,                      -- JOB_TYPE
    business_date DATE        NOT NULL,                      -- 대상 영업일
    status_code   VARCHAR(30) NOT NULL DEFAULT 'RUNNING',    -- JOB_STATUS (+SKIPPED, v0.7)
    started_at    TIMESTAMP   NOT NULL DEFAULT now(),
    ended_at      TIMESTAMP,
    total_cnt     INT         NOT NULL DEFAULT 0,
    fail_cnt      INT         NOT NULL DEFAULT 0,
    message       VARCHAR(500)
);
COMMENT ON TABLE batch_job_run IS '배치 실행 이력 — NAV_LOAD→NAV_FIX→EXECUTE→SETTLE(+MATURITY)';

-- ─────────────────────────────────────────────
-- 도메인 3 : 매매·거래
-- ─────────────────────────────────────────────
CREATE TABLE fund_order (
    order_id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_no           VARCHAR(20)   NOT NULL UNIQUE,
    customer_id        BIGINT        NOT NULL REFERENCES customer(customer_id),
    fund_id            BIGINT        NOT NULL REFERENCES fund(fund_id),
    contract_id        BIGINT        REFERENCES fund_contract(contract_id), -- 신규가입은 체결 후 연결
    order_type_code    VARCHAR(30)   NOT NULL,               -- ORDER_TYPE
    channel_code       VARCHAR(30)   NOT NULL,               -- CHANNEL — 외부 채널 유입(v0.2)
    order_amount       NUMERIC(18,2) CHECK (order_amount IS NULL OR order_amount > 0), -- 매수: 금액
    order_units        NUMERIC(20,6) CHECK (order_units  IS NULL OR order_units  > 0), -- 환매: 좌수
    base_date          DATE,                                 -- 적용 기준일 (컷오프 확정 시 배치가 결정 ⚠)
    status_code        VARCHAR(30)   NOT NULL DEFAULT 'RECEIVED', -- ORDER_STATUS
    cancel_reason_code VARCHAR(30),                          -- CANCEL_REASON
    received_at        TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_target CHECK (order_amount IS NOT NULL OR order_units IS NOT NULL)
);
COMMENT ON TABLE fund_order IS '매매 신청 — 접수 시 fund_sale_rule 검증(v0.5), 매수=금액/환매=좌수';

CREATE TABLE fund_balance (
    balance_id  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id BIGINT        NOT NULL UNIQUE REFERENCES fund_contract(contract_id),
    total_units NUMERIC(20,6) NOT NULL DEFAULT 0 CHECK (total_units >= 0),
    hold_units  NUMERIC(20,6) NOT NULL DEFAULT 0 CHECK (hold_units >= 0),
    updated_at  TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT ck_balance_hold CHECK (hold_units <= total_units)
);
COMMENT ON TABLE fund_balance IS '잔고 마스터 — 계약(불변)과 분리(v0.5), hold_units=환매 진행분 홀드';

CREATE TABLE fund_transaction (
    trx_id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id     BIGINT        NOT NULL REFERENCES fund_contract(contract_id),
    order_id        BIGINT        REFERENCES fund_order(order_id),        -- 정산 외 입출금은 NULL
    batch_run_id    BIGINT        REFERENCES batch_job_run(run_id),
    original_trx_id BIGINT        REFERENCES fund_transaction(trx_id),    -- 취소 분개→원거래 (v0.7)
    trx_type_code   VARCHAR(30)   NOT NULL,                  -- TRX_TYPE (+CANCEL, v0.7)
    trx_date        DATE          NOT NULL,
    amount          NUMERIC(18,2) NOT NULL DEFAULT 0,        -- 금액(부호 포함)
    units           NUMERIC(20,6) NOT NULL DEFAULT 0,        -- 좌수(부호 포함)
    units_after     NUMERIC(20,6) NOT NULL,                  -- 좌수 잔고 스냅샷
    nav_price       NUMERIC(15,4),                           -- 적용 기준가
    created_at      TIMESTAMP     NOT NULL DEFAULT now()
);
COMMENT ON TABLE fund_transaction IS '입출금·거래 내역 — append-only(UPDATE 금지), 정정=취소 분개 후 재생성(v0.7)';
COMMENT ON COLUMN fund_transaction.original_trx_id IS '취소 분개가 참조하는 원거래 (v0.7 — 원본을 덮지 않는다)';

-- ─────────────────────────────────────────────
-- 도메인 4 : 운영·배치 — 통제 레이어 (v0.7)
-- ─────────────────────────────────────────────
CREATE TABLE audit_log (
    audit_id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    operator_id  BIGINT       NOT NULL REFERENCES operator(operator_id),
    action_code  VARCHAR(30)  NOT NULL,                      -- AUDIT_ACTION
    target_table VARCHAR(50)  NOT NULL,
    target_pk    VARCHAR(50)  NOT NULL,
    before_value JSONB,
    after_value  JSONB,
    reason       VARCHAR(300) NOT NULL,                      -- 사유 필수
    created_at   TIMESTAMP    NOT NULL DEFAULT now()
);
COMMENT ON TABLE audit_log IS '감사 이력 — 모든 운영자 행위 기록 (v0.7)';

CREATE TABLE approval_request (
    approval_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    approval_type_code VARCHAR(30)  NOT NULL,                -- APPROVAL_TYPE
    target_table       VARCHAR(50)  NOT NULL,
    target_pk          VARCHAR(50)  NOT NULL,
    payload            JSONB        NOT NULL,                -- 요청 내용 — 승인 전 원본 불변
    reason             VARCHAR(300) NOT NULL,
    status_code        VARCHAR(30)  NOT NULL DEFAULT 'REQUESTED', -- APPROVAL_STATUS
    requested_by       BIGINT       NOT NULL REFERENCES operator(operator_id), -- Maker
    requested_at       TIMESTAMP    NOT NULL DEFAULT now(),
    approved_by        BIGINT       REFERENCES operator(operator_id),          -- Checker
    decided_at         TIMESTAMP,
    reject_reason      VARCHAR(300),
    CONSTRAINT ck_approval_self CHECK (approved_by IS NULL OR approved_by <> requested_by) -- 자기승인 금지
);
COMMENT ON TABLE approval_request IS '승인 요청 — Maker-Checker 통제 (v0.7)';

-- ─────────────────────────────────────────────
-- 인덱스 (조회 패턴 기준)
-- ─────────────────────────────────────────────
CREATE INDEX ix_order_status      ON fund_order (status_code, received_at);        -- 주문 모니터링(MVP)
CREATE INDEX ix_order_base_date   ON fund_order (base_date) WHERE base_date IS NOT NULL; -- EXECUTE 배치
CREATE INDEX ix_trx_contract      ON fund_transaction (contract_id, trx_date);     -- 계약별 거래 조회
CREATE INDEX ix_trx_original      ON fund_transaction (original_trx_id) WHERE original_trx_id IS NOT NULL;
CREATE INDEX ix_nav_lookup        ON fund_nav (fund_id, base_date DESC);           -- 최신 기준가
CREATE INDEX ix_audit_target      ON audit_log (target_table, target_pk);
CREATE INDEX ix_audit_operator    ON audit_log (operator_id, created_at);
CREATE INDEX ix_approval_status   ON approval_request (status_code, requested_at); -- 승인함 목록
CREATE INDEX ix_batch_date        ON batch_job_run (business_date, job_type_code);
