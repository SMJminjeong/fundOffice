-- ============================================================================
-- V2__seed_common.sql — 공통코드 22그룹 · 운영자 3명 · 영업일 캘린더(2026)
-- 기준: 설계 리뷰 v0.7 초안. [제안] 표기 그룹은 표준 관행 기반 — 원본 대조 필요
-- ============================================================================

-- ── 코드 그룹 (22) ──────────────────────────
INSERT INTO code_group (group_id, group_name, description) VALUES
 ('INVEST_PROFILE','투자성향','customer — 적합성 검증 시 RISK_GRADE와 대조 [확정]'),
 ('FUND_TYPE','펀드 유형','fund [확정]'),
 ('RISK_GRADE','위험등급','fund — 1등급이 가장 높은 위험 [확정]'),
 ('ORDER_STATUS','주문 상태','fund_order [확정]'),
 ('TRX_TYPE','거래 유형','fund_transaction [확정, v0.7 CANCEL 추가]'),
 ('ORDER_TYPE','주문 유형','fund_order [제안]'),
 ('CHANNEL','유입 채널','fund_order.channel_code [제안]'),
 ('CUSTOMER_STATUS','고객 상태','customer [제안]'),
 ('CONTRACT_STATUS','계약 상태','fund_contract [제안]'),
 ('STRUCTURE_TYPE','구조 유형','fund [제안 ⚠ 원본 대조 필요]'),
 ('QUALIFICATION','가입 자격','fund_sale_rule [제안 ⚠ 원본 대조 필요]'),
 ('OPERATOR_ROLE','운영자 권한','operator [제안]'),
 ('NAV_SOURCE','기준가 출처','fund_nav — NavProvider 어댑터 대응 [제안]'),
 ('JOB_TYPE','배치 작업','batch_job_run [제안]'),
 ('JOB_STATUS','배치 상태','batch_job_run [제안, v0.7 SKIPPED 추가]'),
 ('FEE_TYPE','수수료 유형','fund_fee [제안]'),
 ('FEE_BASE','수수료 계산기준','fund_fee.fee_base_code [v0.6]'),
 ('TERMS_TYPE','약관 유형','fund_terms [제안]'),
 ('CANCEL_REASON','취소·거절 사유','fund_order [제안]'),
 ('AUDIT_ACTION','감사 행위','audit_log [v0.7 신규]'),
 ('APPROVAL_TYPE','승인 요청 유형','approval_request [v0.7 신규 — 적용 범위 미확정]'),
 ('APPROVAL_STATUS','승인 상태','approval_request [v0.7 신규]');

-- ── 코드 값 ─────────────────────────────────
INSERT INTO common_code (group_id, code, code_name, sort_order) VALUES
 ('INVEST_PROFILE','STABLE','안정형',1),('INVEST_PROFILE','STABLE_PLUS','안정추구형',2),
 ('INVEST_PROFILE','NEUTRAL','위험중립형',3),('INVEST_PROFILE','GROWTH','적극투자형',4),
 ('INVEST_PROFILE','AGGRESSIVE','공격투자형',5),

 ('FUND_TYPE','EQUITY','주식형',1),('FUND_TYPE','BOND','채권형',2),
 ('FUND_TYPE','MIXED','혼합형',3),('FUND_TYPE','MMF','단기금융',4),('FUND_TYPE','FOF','재간접형',5),

 ('RISK_GRADE','G1','매우 높은 위험',1),('RISK_GRADE','G2','높은 위험',2),
 ('RISK_GRADE','G3','다소 높은 위험',3),('RISK_GRADE','G4','보통 위험',4),
 ('RISK_GRADE','G5','낮은 위험',5),('RISK_GRADE','G6','매우 낮은 위험',6),

 ('ORDER_STATUS','RECEIVED','접수',1),('ORDER_STATUS','EXECUTED','체결',2),
 ('ORDER_STATUS','SETTLED','정산완료',3),('ORDER_STATUS','FAILED','처리실패',4),
 ('ORDER_STATUS','CANCELLED','취소',5),('ORDER_STATUS','REJECTED','접수거절',6),

 ('TRX_TYPE','PAYMENT','납입 입금',1),('TRX_TYPE','BUY_SETTLE','매수 정산',2),
 ('TRX_TYPE','REDEEM_SETTLE','환매 정산',3),('TRX_TYPE','PAYOUT','환매대금 출금',4),
 ('TRX_TYPE','FEE','수수료 징수',5),('TRX_TYPE','CANCEL','취소 분개',6),

 ('ORDER_TYPE','BUY_NEW','신규 가입',1),('ORDER_TYPE','BUY_ADD','추가 납입',2),
 ('ORDER_TYPE','REDEEM_PART','일부 환매',3),('ORDER_TYPE','REDEEM_ALL','전부 환매',4),

 ('CHANNEL','MTS','모바일',1),('CHANNEL','WEB','웹',2),
 ('CHANNEL','BRANCH','지점 대리입력',3),('CHANNEL','OPENAPI','제휴 API',4),

 ('CUSTOMER_STATUS','ACTIVE','정상',1),('CUSTOMER_STATUS','DORMANT','휴면',2),
 ('CUSTOMER_STATUS','CLOSED','해지',3),

 ('CONTRACT_STATUS','ACTIVE','정상',1),('CONTRACT_STATUS','MATURED','만기',2),
 ('CONTRACT_STATUS','TERMINATED','해지',3),('CONTRACT_STATUS','SUSPENDED','거래정지',4),

 ('STRUCTURE_TYPE','OPEN_END','추가형(개방형)',1),('STRUCTURE_TYPE','CLOSED_END','폐쇄형',2),
 ('STRUCTURE_TYPE','UNIT','단위형',3),

 ('QUALIFICATION','NONE','제한 없음',1),('QUALIFICATION','PRO','전문투자자 한정',2),
 ('QUALIFICATION','EMPLOYEE','임직원 한정',3),

 ('OPERATOR_ROLE','ADMIN','시스템 관리자',1),('OPERATOR_ROLE','OPERATOR','운영자(Maker)',2),
 ('OPERATOR_ROLE','SUPERVISOR','책임자(Checker)',3),

 ('NAV_SOURCE','MOCK','목 데이터',1),('NAV_SOURCE','PUBLIC_API','공공데이터',2),
 ('NAV_SOURCE','MANUAL','수기 등록',3),

 ('JOB_TYPE','NAV_LOAD','기준가 수집',1),('JOB_TYPE','NAV_FIX','기준가 확정',2),
 ('JOB_TYPE','EXECUTE','주문 체결',3),('JOB_TYPE','SETTLE','정산',4),
 ('JOB_TYPE','MATURITY','만기 검토',5),

 ('JOB_STATUS','RUNNING','실행중',1),('JOB_STATUS','SUCCESS','성공',2),
 ('JOB_STATUS','FAILED','실패',3),('JOB_STATUS','SKIPPED','휴장 스킵',4),

 ('FEE_TYPE','FRONT','선취 판매수수료',1),('FEE_TYPE','BACK','후취 판매수수료',2),
 ('FEE_TYPE','REDEMPTION','환매수수료',3),('FEE_TYPE','EARLY_REDEMPTION','중도해지수수료',4),
 ('FEE_TYPE','MGMT','운용보수',5),

 ('FEE_BASE','AMOUNT','거래금액 기준',1),('FEE_BASE','PROFIT','이익금 기준',2),

 ('TERMS_TYPE','TERMS','약관',1),('TERMS_TYPE','PROSPECTUS','투자설명서',2),
 ('TERMS_TYPE','SIMPLE','간이투자설명서',3),

 ('CANCEL_REASON','CUSTOMER','고객 요청',1),('CANCEL_REASON','RULE_VIOLATION','판매조건 위반',2),
 ('CANCEL_REASON','SYSTEM','시스템 오류',3),('CANCEL_REASON','OPERATOR','운영자 취소',4),

 ('AUDIT_ACTION','CREATE','생성',1),('AUDIT_ACTION','UPDATE','수정',2),
 ('AUDIT_ACTION','CANCEL','취소',3),('AUDIT_ACTION','REPROCESS','재처리',4),
 ('AUDIT_ACTION','APPROVE','승인',5),('AUDIT_ACTION','REJECT','반려',6),

 ('APPROVAL_TYPE','TRX_CANCEL','거래 취소·정정',1),('APPROVAL_TYPE','ORDER_CORRECTION','주문 정정',2),
 ('APPROVAL_TYPE','NAV_CORRECTION','기준가 정정',3),('APPROVAL_TYPE','MASTER_CHANGE','마스터 변경',4),

 ('APPROVAL_STATUS','REQUESTED','요청',1),('APPROVAL_STATUS','APPROVED','승인',2),
 ('APPROVAL_STATUS','REJECTED','반려',3),('APPROVAL_STATUS','WITHDRAWN','철회',4);

-- ── 운영자 (비밀번호는 login_id + '1234!' 예: admin/admin1234!) ──
INSERT INTO operator (login_id, password_hash, operator_name, role_code) VALUES
 ('admin','$2b$10$ZLNsYCpWwvGrayuXNAGZx.zsvZ0tlN7nDm3XrYzuE433opwlpWnDe','시스템관리자','ADMIN'),
 ('oper', '$2b$10$pK5WwuIPjyDClBk0tJ8dn.7Z3tK65.CohL61EF7qYfZ5AMjma5JuK','김운영','OPERATOR'),
 ('super','$2b$10$I04HTb5pB6Z2fXbOamuqCO9O2I5Wj/DJIF1JqK8qP12z5cnDnJ4gC','박책임','SUPERVISOR');

-- ── 영업일 캘린더 2026 (v0.7) ────────────────
-- 주말 자동 계산 + 공휴일 수기 반영.
-- ⚠ 아래 공휴일·대체공휴일은 근사치 시드 — 실제 KRX 휴장일 캘린더로 대조·교체 필요
INSERT INTO business_day (cal_date, is_business_day, description)
SELECT d::date,
       EXTRACT(ISODOW FROM d) < 6,
       CASE WHEN EXTRACT(ISODOW FROM d) >= 6 THEN '주말' END
FROM generate_series('2026-01-01'::date, '2026-12-31'::date, interval '1 day') d;

UPDATE business_day SET is_business_day = FALSE, description = v.descr
FROM (VALUES
 ('2026-01-01'::date,'신정'),
 ('2026-02-16'::date,'설날 연휴'),('2026-02-17'::date,'설날'),('2026-02-18'::date,'설날 연휴'),
 ('2026-03-02'::date,'삼일절 대체공휴일'),
 ('2026-05-05'::date,'어린이날'),
 ('2026-05-25'::date,'부처님오신날 대체공휴일'),
 ('2026-06-03'::date,'전국동시지방선거'),
 ('2026-08-17'::date,'광복절 대체공휴일'),
 ('2026-09-24'::date,'추석 연휴'),('2026-09-25'::date,'추석'),
 ('2026-10-05'::date,'개천절 대체공휴일'),
 ('2026-10-09'::date,'한글날'),
 ('2026-12-25'::date,'성탄절'),
 ('2026-12-31'::date,'증시 폐장일')
) AS v(dt, descr)
WHERE business_day.cal_date = v.dt;
