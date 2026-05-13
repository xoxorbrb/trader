# Architecture

## Project Goal

비트코인 자동매매 시스템 개발.

목표:
- Binance 시세 수집
- 전략 기반 매수/매도 판단
- 모바일에서 상태 확인
- 텔레그램 알림 지원
- 초기에는 모의매매만 지원
- 이후 실거래 확장 예정

---

## Tech Stack

### Backend
- Java 21
- Spring Boot 3
- Gradle

### Database
- MariaDB

### Frontend
- Next.js

### Infra
- Oracle Cloud

---

## Backend Package Structure

com.taegyu.trader

- market
- strategy
- trade
- alert
- scheduler
- api
- common

---

## Trading Flow

1. Binance 캔들 조회
2. DB 저장
3. EMA / RSI 계산
4. 전략 조건 확인
5. 매수/매도 신호 생성
6. 텔레그램 알림
7. 모의매매 기록 저장

---

## Important Rules

- 초기에는 실거래 금지
- 모든 주문은 mock trading 기반
- 전략 검증 전 실주문 금지
- 손절 로직 필수