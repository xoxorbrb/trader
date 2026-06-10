// src/main/java/com/auto/strategy/StrategyB.java

package com.auto.strategy;

import java.math.BigDecimal;

// 전략 B의 매매 신호 판단 로직
// 지표값을 받아서 BUY/SELL/HOLD 중 하나를 반환
// 순수 판단 로직만 담당하므로 static 메서드로 구성
public class StrategyB {

    public static final String CODE = "B";
    public static final String NAME = "EMA50/200 + RSI14";

    // RSI 임계값
    private static final BigDecimal RSI_BUY_THRESHOLD  = BigDecimal.valueOf(55); // 이 이상이면 매수 조건 충족
    private static final BigDecimal RSI_SELL_THRESHOLD = BigDecimal.valueOf(45); // 이 이하면 매도 조건 충족

    // 인스턴스 생성 방지
    private StrategyB() {}

    // 신호 종류를 enum으로 정의
    // 문자열 대신 enum을 쓰면 오타로 인한 버그를 컴파일 시점에 잡을 수 있음
    public enum Signal {
        BUY,   // 매수
        SELL,  // 매도
        HOLD   // 관망
    }

    /**
     * 전략 B 신호 판단
     *
     * 매수(BUY)  조건 : EMA50 > EMA200 (상승 추세) AND RSI > 55 (강한 모멘텀)
     * 매도(SELL) 조건 : EMA50 < EMA200 (하락 추세) AND RSI < 45 (약한 모멘텀)
     * 관망(HOLD) 조건 : 위 두 조건 모두 해당 없음
     *
     * @param ema50  EMA 50 값
     * @param ema200 EMA 200 값
     * @param rsi14  RSI 14 값
     * @return BUY / SELL / HOLD
     */
    public static Signal evaluate(BigDecimal ema50, BigDecimal ema200, BigDecimal rsi14) {

        // BigDecimal 비교는 == 가 아닌 compareTo() 를 써야 함
        // compareTo() 반환값: 양수(>0) = 왼쪽이 큼, 음수(<0) = 오른쪽이 큼
        boolean emaBullish = ema50.compareTo(ema200) > 0;              // EMA50 > EMA200 (상승 추세)
        boolean emaBearish = ema50.compareTo(ema200) < 0;              // EMA50 < EMA200 (하락 추세)
        boolean rsiStrong  = rsi14.compareTo(RSI_BUY_THRESHOLD)  > 0;  // RSI > 55 (강한 모멘텀)
        boolean rsiWeak    = rsi14.compareTo(RSI_SELL_THRESHOLD) < 0;  // RSI < 45 (약한 모멘텀)

        if (emaBullish && rsiStrong) return Signal.BUY;
        if (emaBearish && rsiWeak)   return Signal.SELL;
        return Signal.HOLD;
    }
}