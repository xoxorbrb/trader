// src/main/java/com/auto/strategy/StrategyC.java

package com.auto.strategy;

import java.math.BigDecimal;

/**
 * 전략 C: EMA20/60 + 거래량 필터 + 고점 돌파
 *
 * 봉: 1시간봉
 *
 * 매수 조건 (셋 다 충족해야 BUY):
 *   1. EMA20 > EMA60                       → 상승 추세
 *   2. 현재 거래량 > 최근 20봉 평균 거래량 → 거래량 급증 (시장 관심 증가)
 *   3. 현재 고가 > 직전 5봉 고점           → 저항선 돌파
 *
 * 매도 조건:
 *   1. EMA20 < EMA60                       → 하락 추세 전환
 *
 * 손절 -2%, 익절 +4% → 실거래 기능에서 처리 (현재는 신호만 반환)
 */
public class StrategyC {

    public static final String CODE = "C";
    public static final String NAME = "EMA20/60 + 거래량 + 고점 돌파";

    // 인스턴스 생성 방지
    private StrategyC() {}

    public enum Signal {
        BUY,   // 매수
        SELL,  // 매도
        HOLD   // 관망
    }

    /**
     * 전략 C 신호 판단
     *
     * @param ema20         EMA20 값
     * @param ema60         EMA60 값
     * @param currentVolume 현재 봉 거래량
     * @param avgVolume20   최근 20봉 평균 거래량 (비교 기준)
     * @param currentHigh   현재 봉 고가
     * @param highest5      직전 5봉 고점 (현재 봉 제외)
     * @return BUY / SELL / HOLD
     */
    public static Signal evaluate(
            BigDecimal ema20,
            BigDecimal ema60,
            BigDecimal currentVolume,
            BigDecimal avgVolume20,
            BigDecimal currentHigh,
            BigDecimal highest5
    ) {
        // EMA 추세 판단
        boolean emaBullish = ema20.compareTo(ema60) > 0; // EMA20 > EMA60 → 상승 추세
        boolean emaBearish = ema20.compareTo(ema60) < 0; // EMA20 < EMA60 → 하락 추세

        // 거래량 급증 판단
        // 현재 거래량이 최근 20봉 평균보다 크면 시장 관심 급증으로 판단
        boolean volumeSurge = currentVolume.compareTo(avgVolume20) > 0;

        // 고점 돌파 판단
        // 현재 고가가 직전 5봉의 최고점을 넘으면 저항선 돌파로 판단
        boolean breakout = currentHigh.compareTo(highest5) > 0;

        // 매수: 상승 추세 + 거래량 급증 + 고점 돌파 (3가지 모두 충족)
        if (emaBullish && volumeSurge && breakout) return Signal.BUY;

        // 매도: 하락 추세
        if (emaBearish) return Signal.SELL;

        return Signal.HOLD;
    }
}