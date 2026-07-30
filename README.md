# 펀드 매매 관리 시스템 — 백오피스 (v0.7)

취업 포트폴리오용 펀드 매매 관리 **백오피스** 시스템.
주문은 외부 채널 API로 유입되고, 배치가 자동 처리하며, 운영자는 모니터링·재처리·정정(승인)을 담당한다.

## 스택
- Spring Boot 4.1.0 · Java 21 · Gradle
- PostgreSQL 18 (Neon) · Flyway · Spring Data JPA
- Spring Security + JWT (운영자 인증)
- Spring Scheduler (일 배치: NAV_LOAD → NAV_FIX → EXECUTE → SETTLE)

## 실행
```bash
# 환경변수 (IntelliJ Run Configuration에도 동일하게)
export DB_URL='jdbc:postgresql://<neon-host>/neondb?sslmode=require'
export DB_USERNAME='neondb_owner'
export DB_PASSWORD='<비밀번호>'
export JWT_SECRET='<32바이트 이상 임의 문자열>'

./gradlew bootRun
```
기동 시 Flyway가 `db/migration`의 V1(스키마)·V2(공통코드·운영자·영업일)·V3(목데이터)를 자동 적용한다.
> DBeaver로 이미 V1~V3를 수동 적용했다면, 최초 1회 `DROP SCHEMA public CASCADE; CREATE SCHEMA public;` 후 기동해 Flyway 이력으로 재적용할 것.

## 시드 계정
| ID | PW | 권한 |
|---|---|---|
| admin | admin1234! | ADMIN |
| oper  | oper1234!  | OPERATOR (Maker) |
| super | super1234! | SUPERVISOR (Checker — 승인 권한) |

## API (MVP)
```
POST /api/auth/login                  로그인 → JWT
GET  /api/orders?status=FAILED       주문 모니터링 (상태별)
POST /api/orders/{id}/reprocess      FAILED 재처리 — 사유 필수, audit_log 기록
POST /api/navs/load?baseDate=...     기준가 수집 (NavProvider)
POST /api/navs/fix?baseDate=...      기준가 확정
```

## 설계 포인트 (면접 어필)
- **마스터/신청/내역 구조** — 원장 시스템의 전형. 거래내역은 append-only, 파생값 미저장
- **전략 패턴 3종** — `strategy/` 참조
  - `FeeCalculator`: FEE_BASE(거래금액/이익금)별 분기 — "90일 미만 환매 시 이익금의 70%" 같은 규칙을 코드가 계산 (v0.6)
  - `MaturityPolicy`: STRUCTURE_TYPE별 계약 만기 산출 (v0.4)
  - `NavProvider`: Mock ↔ 공공데이터포털 어댑터 교체 (`nav.provider` 프로퍼티)
- **백오피스 통제 레이어 (v0.7)**
  - `audit_log`: 모든 운영자 개입에 전/후 값·사유 기록
  - 정정 = 취소 분개(`FundTransaction.createCancelEntry`) — 원본 불변
  - Maker-Checker: `ApprovalRequest.approve()`가 자기승인·권한을 도메인에서 강제
  - `business_day` 게이트: 휴장일 배치 SKIPPED
- **Flyway 버전 관리** — 스키마 변경 이력이 V1, V2, ... 로 남는다

## 다음 단계
- EXECUTE/SETTLE 배치 구현 (좌수 환산 · FeeCalculator 적용 · 잔고 반영)
- 승인 처리 API + 승인 시 취소 분개 실행
- React(Vite) 운영자 화면: 주문 모니터링 → 배치 이력 → 승인함
- PublicApiNavProvider 구현 (공공데이터포털 활용신청 승인 후)
