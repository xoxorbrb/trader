// src/main/java/com/auto/api/SnapshotController.java

package com.auto.api;

import com.auto.binance.BinanceClient;
import com.auto.binance.CandleDto;
import com.auto.indicator.IndicatorCalculator;
import com.auto.strategy.StrategyA;
import com.auto.strategy.StrategyB;
import com.auto.strategy.StrategyC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

// @RestController : @Controller + @ResponseBody 합친 것
//   → 메서드 반환값을 JSON으로 자동 변환해서 응답
// @RequestMapping : 이 컨트롤러의 기본 경로 설정
@RestController
@RequestMapping("/api/backtest")
public class SnapshotController {

    private static final String SYMBOL = "BTCUSDT"; // 조회할 거래쌍
    private static final int    LIMIT  = 250;        // EMA200 기준 최대값 + 버퍼 (200개 + 50개)

    // BinanceClient를 생성자 주입으로 받음
    // 생성자가 하나면 @Autowired 없이도 Spring이 자동으로 주입해줌
    private final BinanceClient binanceClient;

    public SnapshotController(BinanceClient binanceClient) {
        this.binanceClient = binanceClient;
    }

    /**
     * 전략 A 스냅샷
     * GET /api/backtest/snapshot/a
     *
     * 15분봉, EMA20/60 + RSI 상승 전환
     * RSI 상승 전환 판단을 위해 직전 RSI, 현재 RSI 둘 다 필요
     * → rsiWithPrevious() 사용
     */
    @GetMapping("/snapshot/a")
    public SnapshotResponse snapshotA() {

        // 1. 15분봉 캔들 250개 조회
        List<CandleDto> candles = binanceClient.fetchCandles(SYMBOL, "15m", LIMIT);

        // 2. 종가 리스트 추출 (EMA, RSI 계산에 종가만 필요)
        List<BigDecimal> closes = candles.stream()
                .map(CandleDto::close)
                .toList();

        // 3. 지표 계산
        BigDecimal ema20 = IndicatorCalculator.ema(closes, 20);
        BigDecimal ema60 = IndicatorCalculator.ema(closes, 60);

        // rsiWithPrevious → [0]=직전RSI, [1]=현재RSI
        // 40선 상향 돌파 여부를 판단하려면 직전, 현재 둘 다 필요
        BigDecimal[] rsiValues = IndicatorCalculator.rsiWithPrevious(closes, 14);
        BigDecimal prevRsi = rsiValues[0]; // 직전 봉 RSI
        BigDecimal currRsi = rsiValues[1]; // 현재 봉 RSI

        // 4. 전략 A 신호 판단
        StrategyA.Signal signal = StrategyA.evaluate(ema20, ema60, prevRsi, currRsi);

        // 5. 응답 반환
        // signal.name() → enum을 "BUY"/"SELL"/"HOLD" 문자열로 변환
        return new SnapshotResponse(
                StrategyA.CODE,
                StrategyA.NAME,
                SYMBOL,
                signal.name(),
                ema20.setScale(2, RoundingMode.HALF_UP),  // 소수점 2자리로 정리
                ema60.setScale(2, RoundingMode.HALF_UP),
                currRsi,          // 현재 RSI만 응답에 포함 (직전 RSI는 내부 판단용)
                LocalDateTime.now()
        );
    }

    /**
     * 전략 B 스냅샷
     * GET /api/backtest/snapshot/b
     *
     * 1시간봉, EMA50/200 + RSI14
     * 종가만 필요 (거래량, 고가 불필요)
     */
    @GetMapping("/snapshot/b")
    public SnapshotResponse snapshotB() {

        // 1. 1시간봉 캔들 250개 조회
        List<CandleDto> candles = binanceClient.fetchCandles(SYMBOL, "1h", LIMIT);

        // 2. 종가 리스트 추출
        List<BigDecimal> closes = candles.stream()
                .map(CandleDto::close)
                .toList();

        // 3. 지표 계산
        BigDecimal ema50  = IndicatorCalculator.ema(closes, 50);
        BigDecimal ema200 = IndicatorCalculator.ema(closes, 200);
        BigDecimal rsi14  = IndicatorCalculator.rsi(closes, 14);

        // 4. 전략 B 신호 판단
        StrategyB.Signal signal = StrategyB.evaluate(ema50, ema200, rsi14);

        // 5. 응답 반환
        return new SnapshotResponse(
                StrategyB.CODE,
                StrategyB.NAME,
                SYMBOL,
                signal.name(),
                ema50.setScale(2, RoundingMode.HALF_UP),
                ema200.setScale(2, RoundingMode.HALF_UP),
                rsi14,
                LocalDateTime.now()
        );
    }

    /**
     * 전략 C 스냅샷
     * GET /api/backtest/snapshot/c
     *
     * 1시간봉, EMA20/60 + 거래량 + 고점 돌파
     * 전략 A, B와 달리 고가(high), 거래량(volume)도 필요
     */
    @GetMapping("/snapshot/c")
    public SnapshotResponse snapshotC() {

        // 1. 1시간봉 캔들 250개 조회
        List<CandleDto> candles = binanceClient.fetchCandles(SYMBOL, "1h", LIMIT);

        // 2. 종가, 고가, 거래량 리스트 각각 추출
        //    전략 C는 거래량 급증, 고점 돌파 조건이 있어서 3개 모두 필요
        List<BigDecimal> closes  = candles.stream().map(CandleDto::close).toList();
        List<BigDecimal> highs   = candles.stream().map(CandleDto::high).toList();
        List<BigDecimal> volumes = candles.stream().map(CandleDto::volume).toList();

        // 3. 지표 계산
        BigDecimal ema20    = IndicatorCalculator.ema(closes, 20);
        BigDecimal ema60    = IndicatorCalculator.ema(closes, 60);
        BigDecimal avgVol20 = IndicatorCalculator.avgVolume(volumes, 20); // 최근 20봉 평균 거래량
        BigDecimal highest5 = IndicatorCalculator.highestHigh(highs, 5);  // 직전 5봉 고점

        // 현재 봉 = 리스트의 마지막 요소
        BigDecimal currentVolume = volumes.get(volumes.size() - 1);
        BigDecimal currentHigh   = highs.get(highs.size() - 1);

        // 4. 전략 C 신호 판단
        StrategyC.Signal signal = StrategyC.evaluate(
                ema20, ema60,
                currentVolume, avgVol20,
                currentHigh, highest5
        );

        // 5. 응답 반환
        //    전략 C는 RSI를 사용하지 않으므로 null 반환
        return new SnapshotResponse(
                StrategyC.CODE,
                StrategyC.NAME,
                SYMBOL,
                signal.name(),
                ema20.setScale(2, RoundingMode.HALF_UP),
                ema60.setScale(2, RoundingMode.HALF_UP),
                null,           // 전략 C → RSI 미사용
                LocalDateTime.now()
        );
    }
}