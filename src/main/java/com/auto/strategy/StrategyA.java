// src/main/java/com/auto/strategy/StrategyA.java

package com.auto.strategy;

import java.math.BigDecimal;

/**
 * 전략 A: EMA20/60 + RSI 상승 전환
 *
 * 봉: 15분봉
 *
 * 매수 조건 (둘 다 충족해야 BUY):
 *   1. EMA20 > EMA60       → 상승 추세
 *   2. 이전 RSI < 40
 *      AND 현재 RSI >= 40  → 30~40 구간에서 40선 상향 돌파
 *
 * 매도 조건 (하나만 충족해도 SELL):
 *   1. RSI >= 70           → 과매수 구간
 *   2. EMA20 < EMA60       → 하락 추세 전환
 *
 * 손절 -2%, 익절 +4% → 실거래 기능에서 처리 (현재는 신호만 반환)
 */
public class StrategyA {

    public static final String CODE = "A";
    public static final String NAME = "EMA20/60 + RSI 상승 전환";

    // 매도 조건: RSI가 이 값 이상이면 과매수로 판단
    private static final BigDecimal RSI_SELL_THRESHOLD = BigDecimal.valueOf(70);

    // 매수 조건: RSI가 이 값을 아래에서 위로 돌파할 때 상승 전환으로 판단
    private static final BigDecimal RSI_TURN_THRESHOLD = BigDecimal.valueOf(40);

    // 인스턴스 생성 방지 (순수 판단 로직만 있으므로 static 메서드로 사용)
    private StrategyA() {}

    // 신호 종류
    // enum을 쓰면 "BUY" 같은 문자열 오타를 컴파일 시점에 잡을 수 있음
    public enum Signal {
        BUY,   // 매수
        SELL,  // 매도
        HOLD   // 관망
    }

    /**
     * 전략 A 신호 판단
     *
     * @param ema20   EMA20 값
     * @param ema60   EMA60 값
     * @param prevRsi 직전 봉 RSI (40선 아래에 있었는지 확인용)
     * @param currRsi 현재 봉 RSI (40선 위로 올라왔는지 확인용)
     * @return BUY / SELL / HOLD
     */
    public static Signal evaluate(
            BigDecimal ema20,
            BigDecimal ema60,
            BigDecimal prevRsi,
            BigDecimal currRsi
    ) {
        // BigDecimal 비교는 == 가 아닌 compareTo() 사용
        // compareTo() 반환값: 양수(>0) = 왼쪽이 큼, 음수(<0) = 오른쪽이 큼

        // EMA 추세 판단
        boolean emaBullish = ema20.compareTo(ema60) > 0; // EMA20 > EMA60 → 상승 추세
        boolean emaBearish = ema20.compareTo(ema60) < 0; // EMA20 < EMA60 → 하락 추세

        // RSI 상승 전환 판단
        // 이전 봉 RSI < 40 이었다가 현재 봉 RSI >= 40 으로 올라옴 → 40선 상향 돌파
        boolean rsiTurnUp = prevRsi.compareTo(RSI_TURN_THRESHOLD) < 0   // 이전 < 40
                && currRsi.compareTo(RSI_TURN_THRESHOLD) >= 0; // 현재 >= 40

        // RSI 과매수 판단
        boolean rsiOverbought = currRsi.compareTo(RSI_SELL_THRESHOLD) >= 0; // RSI >= 70

        // 매수: 상승 추세 + RSI 40선 상향 돌파 (두 조건 모두 충족)
        if (emaBullish && rsiTurnUp) return Signal.BUY;

        // 매도: 과매수 OR 하락 추세 (하나만 충족해도 매도)
        if (rsiOverbought || emaBearish) return Signal.SELL;

        return Signal.HOLD;
    }
}