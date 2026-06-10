// src/main/java/com/auto/api/SnapshotResponse.java

package com.auto.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 전략 A, B, C 공용 응답 DTO
 *
 * 전략마다 사용하는 EMA 기간이 달라서 필드명을 ema1, ema2로 공용화
 * RSI를 사용하지 않는 전략(C)은 rsi 필드가 null로 반환됨
 *
 * 전략별 필드 매핑:
 *   전략 A → ema1=EMA20,  ema2=EMA60,  rsi=현재RSI14
 *   전략 B → ema1=EMA50,  ema2=EMA200, rsi=RSI14
 *   전략 C → ema1=EMA20,  ema2=EMA60,  rsi=null
 *
 * 응답 예시 (전략 B):
 * {
 *   "strategyCode": "B",
 *   "strategyName": "EMA50/200 + RSI14",
 *   "symbol": "BTCUSDT",
 *   "signal": "BUY",
 *   "ema1": 105000.12,
 *   "ema2": 102000.45,
 *   "rsi": 61.4,
 *   "calculatedAt": "2026-06-07T12:00:00"
 * }
 */
public record SnapshotResponse(
        String strategyCode,        // 전략 코드 (A / B / C)
        String strategyName,        // 전략 이름
        String symbol,              // 거래쌍 (BTCUSDT)
        String signal,              // 신호 (BUY / SELL / HOLD)
        BigDecimal ema1,            // 단기 EMA (전략 A,C = EMA20 / 전략 B = EMA50)
        BigDecimal ema2,            // 장기 EMA (전략 A,C = EMA60 / 전략 B = EMA200)
        BigDecimal rsi,             // RSI 값 (전략 C는 null)
        LocalDateTime calculatedAt  // 계산 시각 (서버 시간 기준)
) {}