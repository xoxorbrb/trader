// src/main/java/com/auto/indicator/IndicatorCalculator.java

package com.auto.indicator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// 순수 지표 계산 유틸리티 클래스
// Spring Bean이 아니라 static 메서드로만 구성
// 이유: 상태(필드)가 없고 계산 로직만 있어서 굳이 Spring이 관리할 필요 없음
public class IndicatorCalculator {

    private static final int SCALE = 8;                          // 소수점 자릿수 (계산 정밀도)
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP; // 반올림 방식

    // 유틸리티 클래스이므로 외부에서 new로 생성하지 못하게 막음
    private IndicatorCalculator() {}

    /**
     * EMA (지수이동평균) 계산
     *
     * 단순이동평균(SMA)과 달리 최근 데이터에 더 높은 가중치를 줌
     * → 최신 가격 변화에 더 빠르게 반응
     *
     * 계산 방식:
     *   1단계) 첫 period개 종가의 단순 평균(SMA) → 초기 EMA값으로 사용
     *   2단계) 이후 캔들부터 아래 공식 반복
     *          EMA = 현재종가 × k + 이전EMA × (1 - k)
     *          k = 2 / (period + 1)  ← 승수, period가 클수록 반응이 느려짐
     *
     * 사용처:
     *   전략 A → ema(closes, 20), ema(closes, 60)
     *   전략 B → ema(closes, 50), ema(closes, 200)
     *   전략 C → ema(closes, 20), ema(closes, 60)
     *
     * @param closes 종가 리스트 (오래된 순 → 최신 순)
     * @param period 기간 (20이면 EMA20, 200이면 EMA200)
     * @return 최신 EMA 값
     */
    public static BigDecimal ema(List<BigDecimal> closes, int period) {
        if (closes.size() < period) {
            throw new IllegalArgumentException(
                    "EMA 계산에 필요한 데이터가 부족합니다. 필요: %d, 실제: %d".formatted(period, closes.size())
            );
        }

        // 1단계: 첫 period개로 단순 평균(SMA) 계산 → 초기 EMA값
        BigDecimal sma = closes.subList(0, period)
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(period), SCALE, ROUNDING);

        // 승수 k = 2 / (period + 1)
        // period가 클수록 k가 작아져서 최신 데이터 반응이 느려짐
        BigDecimal k = BigDecimal.valueOf(2.0 / (period + 1));
        BigDecimal emaValue = sma;

        // 2단계: period 이후 캔들부터 EMA 갱신
        // EMA = 현재종가 × k + 이전EMA × (1 - k)
        for (int i = period; i < closes.size(); i++) {
            emaValue = closes.get(i)
                    .multiply(k)
                    .add(emaValue.multiply(BigDecimal.ONE.subtract(k)))
                    .setScale(SCALE, ROUNDING);
        }

        return emaValue;
    }

    /**
     * RSI (상대강도지수) 계산 - Wilder's Smoothing 방식
     *
     * 0~100 사이 값으로 현재 가격의 강도를 나타냄
     * 일반적으로 70 이상이면 과매수, 30 이하면 과매도로 해석
     *
     * 계산 방식:
     *   1단계) 첫 period개 구간의 상승폭 평균(avgGain), 하락폭 평균(avgLoss) 계산
     *   2단계) 이후 Wilder's Smoothing으로 avgGain, avgLoss 갱신
     *          avgGain = (이전avgGain × (period-1) + 현재gain) / period
     *   3단계) RS = avgGain / avgLoss
     *          RSI = 100 - (100 / (1 + RS))
     *
     * 사용처:
     *   전략 A → rsiWithPrevious() 내부에서 호출
     *   전략 B → rsi(closes, 14)
     *
     * @param closes 종가 리스트 (오래된 순 → 최신 순)
     * @param period RSI 기간 (보통 14)
     * @return 최신 RSI 값 (0 ~ 100)
     */
    public static BigDecimal rsi(List<BigDecimal> closes, int period) {
        if (closes.size() < period + 1) {
            throw new IllegalArgumentException(
                    "RSI 계산에 필요한 데이터가 부족합니다. 필요: %d, 실제: %d".formatted(period + 1, closes.size())
            );
        }

        BigDecimal avgGain = BigDecimal.ZERO;
        BigDecimal avgLoss = BigDecimal.ZERO;

        // 1단계: 첫 period개 구간의 상승/하락 합산
        for (int i = 1; i <= period; i++) {
            BigDecimal change = closes.get(i).subtract(closes.get(i - 1)); // 현재 - 이전
            if (change.compareTo(BigDecimal.ZERO) > 0) {
                avgGain = avgGain.add(change);       // 상승이면 gain에 누적
            } else {
                avgLoss = avgLoss.add(change.abs()); // 하락이면 loss에 누적 (절댓값)
            }
        }

        // 단순 평균으로 초기값 계산
        avgGain = avgGain.divide(BigDecimal.valueOf(period), SCALE, ROUNDING);
        avgLoss = avgLoss.divide(BigDecimal.valueOf(period), SCALE, ROUNDING);

        // 2단계: Wilder's Smoothing으로 이후 값 갱신
        // 단순 평균보다 이전 값의 영향을 더 오래 유지하는 방식
        for (int i = period + 1; i < closes.size(); i++) {
            BigDecimal change = closes.get(i).subtract(closes.get(i - 1));
            BigDecimal gain = change.compareTo(BigDecimal.ZERO) > 0 ? change : BigDecimal.ZERO;
            BigDecimal loss = change.compareTo(BigDecimal.ZERO) < 0 ? change.abs() : BigDecimal.ZERO;

            avgGain = avgGain.multiply(BigDecimal.valueOf(period - 1))
                    .add(gain)
                    .divide(BigDecimal.valueOf(period), SCALE, ROUNDING);

            avgLoss = avgLoss.multiply(BigDecimal.valueOf(period - 1))
                    .add(loss)
                    .divide(BigDecimal.valueOf(period), SCALE, ROUNDING);
        }

        // avgLoss가 0이면 하락이 전혀 없었다는 뜻 → RSI 최대값 100
        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100);
        }

        // 3단계: RS, RSI 계산
        // RS = 평균상승폭 / 평균하락폭
        // RSI = 100 - (100 / (1 + RS))
        BigDecimal rs = avgGain.divide(avgLoss, SCALE, ROUNDING);
        return BigDecimal.valueOf(100)
                .subtract(
                        BigDecimal.valueOf(100)
                                .divide(BigDecimal.ONE.add(rs), SCALE, ROUNDING)
                )
                .setScale(2, ROUNDING);
    }

    /**
     * 전략 A용 RSI - 현재 RSI와 직전 RSI를 함께 반환
     *
     * 전략 A의 매수 조건:
     *   "이전 RSI < 40 AND 현재 RSI >= 40" → 40선 상향 돌파
     * 두 값을 동시에 비교해야 하므로 별도 메서드로 분리
     *
     * 동작 방식:
     *   직전 RSI → 마지막 캔들을 제외한 리스트로 계산
     *   현재 RSI → 전체 리스트로 계산
     *
     * @param closes 종가 리스트 (오래된 순 → 최신 순)
     * @param period RSI 기간
     * @return BigDecimal[] { [0]=직전RSI, [1]=현재RSI }
     */
    public static BigDecimal[] rsiWithPrevious(List<BigDecimal> closes, int period) {
        if (closes.size() < period + 2) {
            throw new IllegalArgumentException(
                    "RSI 계산에 필요한 데이터가 부족합니다. 필요: %d, 실제: %d".formatted(period + 2, closes.size())
            );
        }

        // 마지막 캔들을 제외하고 계산 → 직전 봉 RSI
        BigDecimal prevRsi = rsi(closes.subList(0, closes.size() - 1), period);

        // 전체 리스트로 계산 → 현재 봉 RSI
        BigDecimal currRsi = rsi(closes, period);

        return new BigDecimal[]{prevRsi, currRsi};
    }

    /**
     * 최근 N봉 평균 거래량 계산 (전략 C용)
     *
     * 현재 거래량이 이 값보다 크면 거래량 급증으로 판단
     * 예) avgVolume(volumes, 20) → 최근 20봉의 평균 거래량
     *
     * 주의: 최신 기준 N개를 잘라서 계산
     *   → subList(size - period, size)
     *
     * @param volumes 거래량 리스트 (오래된 순 → 최신 순)
     * @param period  평균 계산 기간
     * @return 평균 거래량
     */
    public static BigDecimal avgVolume(List<BigDecimal> volumes, int period) {
        if (volumes.size() < period) {
            throw new IllegalArgumentException(
                    "평균 거래량 계산에 필요한 데이터가 부족합니다. 필요: %d, 실제: %d".formatted(period, volumes.size())
            );
        }

        // 리스트 끝(최신) 기준으로 period개만 잘라서 평균 계산
        List<BigDecimal> recent = volumes.subList(volumes.size() - period, volumes.size());

        return recent.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(period), SCALE, ROUNDING);
    }

    /**
     * 직전 N봉 고점 계산 (전략 C용)
     *
     * 현재 봉의 고가가 이 값을 넘으면 저항선 돌파로 판단
     * 현재 봉은 제외하고 직전 N봉 중 가장 높은 고가를 반환
     * 예) highestHigh(highs, 5) → 직전 5봉 중 최고 고가
     *
     * 주의: 현재 봉(마지막) 제외
     *   → subList(size - period - 1, size - 1)
     *
     * @param highs  고가 리스트 (오래된 순 → 최신 순)
     * @param period 고점 계산 기간
     * @return 직전 N봉 고점
     */
    public static BigDecimal highestHigh(List<BigDecimal> highs, int period) {
        if (highs.size() < period + 1) {
            throw new IllegalArgumentException(
                    "고점 계산에 필요한 데이터가 부족합니다. 필요: %d, 실제: %d".formatted(period + 1, highs.size())
            );
        }

        // 현재 봉(마지막) 제외, 직전 period개 중 최대값
        List<BigDecimal> recent = highs.subList(highs.size() - period - 1, highs.size() - 1);

        return recent.stream()
                .max(BigDecimal::compareTo)
                .orElseThrow();
    }
}