-- ============================================================================
-- V3__seed_mock.sql — 시연용 Mock 데이터
-- 시나리오: 정상 체결 3건 · 환매 진행(hold) 1건 · FAILED 재처리 대상 1건 ·
--           판매조건 위반 거절 1건 · 승인 대기 1건 (v0.7 통제 레이어 시연)
-- 좌수 계산: 금액 / 기준가 x 1,000  (기준가는 1,000좌당 가격)
-- ============================================================================

-- ── 운용사 ──────────────────────────────────
INSERT INTO fund_company (company_name) VALUES ('한빛자산운용'), ('미르자산운용');

-- ── 상품 3종 (유형·구조·수수료 체계가 서로 다르게) ──
INSERT INTO fund (company_id, fund_code, fund_name, fund_type_code, structure_type_code,
                  risk_grade_code, maturity_date, buy_settle_days, redeem_settle_days) VALUES
 ((SELECT company_id FROM fund_company WHERE company_name='한빛자산운용'),
  'KR5101234567','한빛 코리아 성장 주식형','EQUITY','OPEN_END','G2',NULL,2,4),
 ((SELECT company_id FROM fund_company WHERE company_name='미르자산운용'),
  'KR5109876543','미르 단기 채권형','BOND','OPEN_END','G5',NULL,2,3),
 ((SELECT company_id FROM fund_company WHERE company_name='한빛자산운용'),
  'KR5105555555','한빛 목표전환 폐쇄형 1호','MIXED','CLOSED_END','G3','2027-06-30',2,4);

-- ── 수수료 (v0.6 FEE_BASE·min_holding_days 시연 포함) ──
INSERT INTO fund_fee (fund_id, fee_type_code, fee_rate, fee_base_code, min_holding_days, apply_condition, effective_date) VALUES
 -- 주식형: 90일 미만 환매 시 이익금의 70% (v0.6 대표 케이스)
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),
  'REDEMPTION',0.7000,'PROFIT',90,'환매수수료 — 90일 미만 환매 시 이익금의 70%','2026-01-02'),
 -- 채권형: 30일 미만 환매 시 거래금액의 0.15%
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),
  'REDEMPTION',0.0015,'AMOUNT',30,'환매수수료 — 30일 미만 환매 시 환매금액의 0.15%','2026-01-02'),
 -- 폐쇄형: 선취 1% + 중도해지수수료(이익금의 30%)
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),
  'FRONT',0.0100,'AMOUNT',NULL,'선취 판매수수료 1%','2026-01-02'),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),
  'EARLY_REDEMPTION',0.3000,'PROFIT',NULL,'만기 전 중도해지 시 이익금의 30% (v0.4)','2026-01-02');

-- ── 약관 ────────────────────────────────────
INSERT INTO fund_terms (fund_id, terms_type_code, version, effective_date, file_path)
SELECT fund_id, t.type, '1.0', '2026-01-02', '/terms/'||fund_code||'_'||t.type||'_v1.pdf'
FROM fund, (VALUES ('TERMS'),('SIMPLE')) AS t(type);

-- ── 판매조건 (거절 시나리오의 근거) ──────────
INSERT INTO fund_sale_rule (fund_id, qualification_code, min_first_amount, min_add_amount,
                            max_amount_per_person, max_customer_cnt, allow_add_buy, allow_partial_redeem, effective_date) VALUES
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),
  'NONE', 1000000, 100000, 100000000, NULL, TRUE, TRUE, '2026-01-02'),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),
  'NONE', 500000, 100000, NULL, NULL, TRUE, TRUE, '2026-01-02'),
 -- 폐쇄형: 모집 후 추가매수 불가·일부환매 불가·가입자 수 제한
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),
  'NONE', 5000000, NULL, 50000000, 100, FALSE, FALSE, '2026-01-02');

-- ── 기준가 (체결일 + 최근 영업일 5일) ────────
INSERT INTO fund_nav (fund_id, base_date, nav_price, source_code, fixed_yn) VALUES
 -- 한빛 주식형
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-06-15',1200.0000,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-07-22',1238.1100,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-07-23',1242.5500,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-07-24',1251.0200,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-07-27',1247.8900,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-07-28',1253.4000,'MOCK',FALSE),
 -- 미르 채권형
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),'2026-06-22',1025.0000,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),'2026-07-24',1027.4100,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),'2026-07-27',1027.5300,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),'2026-07-28',1027.6600,'MOCK',FALSE),
 -- 한빛 폐쇄형
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),'2026-07-01',1000.0000,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),'2026-07-27',1011.2000,'MOCK',TRUE),
 ((SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),'2026-07-28',1012.7500,'MOCK',FALSE);

-- ── 고객 ────────────────────────────────────
INSERT INTO customer (customer_name, birth_date, invest_profile_code, phone) VALUES
 ('이몽룡','1992-04-01','GROWTH','010-1111-2222'),
 ('성춘향','1994-05-05','NEUTRAL','010-3333-4444'),
 ('홍길동','1988-11-11','AGGRESSIVE','010-5555-6666');

-- ── 계약 (가입 1건 = 계약 1건 = 계좌, v0.4) ──
INSERT INTO fund_contract (contract_no, customer_id, fund_id, contract_date, maturity_date, linked_account) VALUES
 ('C2026-0001',(SELECT customer_id FROM customer WHERE customer_name='이몽룡'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),'2026-06-15',NULL,'110-234-567890'),
 ('C2026-0002',(SELECT customer_id FROM customer WHERE customer_name='성춘향'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),'2026-06-22',NULL,'220-345-678901'),
 ('C2026-0003',(SELECT customer_id FROM customer WHERE customer_name='홍길동'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),'2026-07-01','2027-06-30','330-456-789012');

-- ── 잔고 (계약과 분리, hold_units = 환매 진행분) ──
INSERT INTO fund_balance (contract_id, total_units, hold_units) VALUES
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0001'), 2500000, 0),
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0002'), 2000000, 500000), -- O-0004 환매 진행중
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003'), 5000000, 0);

-- ── 주문 (상태별 시연 시나리오) ──────────────
INSERT INTO fund_order (order_no, customer_id, fund_id, contract_id, order_type_code, channel_code,
                        order_amount, order_units, base_date, status_code, cancel_reason_code, received_at) VALUES
 -- 정상 체결 완료 3건
 ('O20260615-0001',(SELECT customer_id FROM customer WHERE customer_name='이몽룡'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),
  (SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0001'),
  'BUY_NEW','MTS',3000000,NULL,'2026-06-15','SETTLED',NULL,'2026-06-15 09:12:00'),
 ('O20260622-0001',(SELECT customer_id FROM customer WHERE customer_name='성춘향'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),
  (SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0002'),
  'BUY_NEW','WEB',2050000,NULL,'2026-06-22','SETTLED',NULL,'2026-06-22 10:30:00'),
 ('O20260701-0001',(SELECT customer_id FROM customer WHERE customer_name='홍길동'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),
  (SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003'),
  'BUY_NEW','BRANCH',5000000,NULL,'2026-07-01','SETTLED',NULL,'2026-07-01 11:05:00'),
 -- 환매 접수 (좌수 기준 · 잔고 hold와 매칭)
 ('O20260728-0001',(SELECT customer_id FROM customer WHERE customer_name='성춘향'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5109876543'),
  (SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0002'),
  'REDEEM_PART','MTS',NULL,500000,NULL,'RECEIVED',NULL,'2026-07-28 14:20:00'),
 -- FAILED — 운영자 재처리 시연 대상 (MVP 핵심 시나리오)
 ('O20260727-0001',(SELECT customer_id FROM customer WHERE customer_name='이몽룡'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5101234567'),
  (SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0001'),
  'BUY_ADD','MTS',1000000,NULL,'2026-07-27','FAILED',NULL,'2026-07-27 13:45:00'),
 -- 판매조건 위반 거절 — 최소 가입금액(500만) 미달
 ('O20260728-0002',(SELECT customer_id FROM customer WHERE customer_name='홍길동'),
  (SELECT fund_id FROM fund WHERE fund_code='KR5105555555'),NULL,
  'BUY_NEW','WEB',500000,NULL,NULL,'REJECTED','RULE_VIOLATION','2026-07-28 15:02:00');

-- ── 거래 내역 (append-only · 좌수 스냅샷) ────
-- batch_run_id는 배치 구현 후 실제 run이 채운다 — 시드에서는 NULL
INSERT INTO fund_transaction (contract_id, order_id, trx_type_code, trx_date, amount, units, units_after, nav_price) VALUES
 -- C2026-0001: 300만 매수 @1,200.00 → 2,500,000좌
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0001'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260615-0001'),
  'PAYMENT','2026-06-15',3000000,0,0,NULL),
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0001'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260615-0001'),
  'BUY_SETTLE','2026-06-17',0,2500000,2500000,1200.0000),
 -- C2026-0002: 205만 매수 @1,025.00 → 2,000,000좌
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0002'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260622-0001'),
  'PAYMENT','2026-06-22',2050000,0,0,NULL),
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0002'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260622-0001'),
  'BUY_SETTLE','2026-06-24',0,2000000,2000000,1025.0000),
 -- C2026-0003: 500만 매수 @1,000.00 → 5,000,000좌 + 선취수수료 1% 별도 징수
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260701-0001'),
  'PAYMENT','2026-07-01',5000000,0,0,NULL),
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260701-0001'),
  'FEE','2026-07-01',-50000,0,0,NULL),
 ((SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003'),
  (SELECT order_id FROM fund_order WHERE order_no='O20260701-0001'),
  'BUY_SETTLE','2026-07-03',0,5000000,5000000,1000.0000);

-- ── 배치 실행 이력 (SKIPPED 포함, v0.7) ──────
INSERT INTO batch_job_run (job_type_code, business_date, status_code, started_at, ended_at, total_cnt, fail_cnt, message) VALUES
 ('NAV_LOAD','2026-07-26','SKIPPED','2026-07-26 06:00:00','2026-07-26 06:00:01',0,0,'휴장일(주말) — business_day 게이트'),
 ('NAV_LOAD','2026-07-28','SUCCESS','2026-07-28 06:00:00','2026-07-28 06:00:04',3,0,NULL),
 ('NAV_FIX', '2026-07-28','SUCCESS','2026-07-28 07:00:00','2026-07-28 07:00:02',3,0,NULL),
 ('EXECUTE', '2026-07-27','FAILED', '2026-07-27 16:00:00','2026-07-27 16:00:05',1,1,'O20260727-0001 체결 실패 — 재처리 필요'),
 ('SETTLE',  '2026-07-28','SUCCESS','2026-07-28 17:00:00','2026-07-28 17:00:03',0,0,NULL);

-- ── v0.7 통제 레이어 시연 ────────────────────
-- 승인 대기: 운영자(oper)가 C2026-0003 수수료 거래 취소 요청 → 책임자(super) 승인 대기
INSERT INTO approval_request (approval_type_code, target_table, target_pk, payload, reason, status_code, requested_by, requested_at) VALUES
 ('TRX_CANCEL','fund_transaction',
  (SELECT trx_id::text FROM fund_transaction
    WHERE trx_type_code='FEE'
      AND contract_id=(SELECT contract_id FROM fund_contract WHERE contract_no='C2026-0003')),
  jsonb_build_object('cancel_type','FULL','expected_trx_type','CANCEL','note','선취수수료 이중 징수 의심'),
  '선취수수료 이중 징수 확인 — 취소 분개 요청',
  'REQUESTED',
  (SELECT operator_id FROM operator WHERE login_id='oper'),
  '2026-07-28 16:40:00');

-- 감사 이력: 승인 요청 생성 행위 기록
INSERT INTO audit_log (operator_id, action_code, target_table, target_pk, before_value, after_value, reason, created_at) VALUES
 ((SELECT operator_id FROM operator WHERE login_id='oper'),
  'CREATE','approval_request',
  (SELECT approval_id::text FROM approval_request ORDER BY approval_id DESC LIMIT 1),
  NULL,
  jsonb_build_object('approval_type','TRX_CANCEL','status','REQUESTED'),
  '선취수수료 이중 징수 확인에 따른 취소 승인 요청','2026-07-28 16:40:00');
