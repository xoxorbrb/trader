// src/main/java/com/auto/entity/Signal.java
package com.auto.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 전략별 신호 기록 테이블
// 전략 A, B, C 모두 이 테이블에 strategy_code 로 구분해서 저장
@Entity
@Table(
        name = "signal",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"strategy_code", "symbol", "signal_time"}
        )
)
public class Signal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "strategy_code", nullable = false, length = 10)
    private String strategyCode;    // 전략 코드 (A / B / C)

    @Column(nullable = false, length = 20)
    private String symbol;          // 거래쌍 (BTCUSDT)

    @Column(name = "signal_time", nullable = false)
    private LocalDateTime signalTime; // 신호 발생 시간

    // BUY / SELL / HOLD
    @Column(nullable = false, length = 10)
    private String signal;          // 신호

    // EMA 값 (전략별로 기간이 달라서 ema1, ema2로 통일)
    // 전략 A,C → ema1=EMA20, ema2=EMA60
    // 전략 B   → ema1=EMA50, ema2=EMA200
    @Column(precision = 20, scale = 2)
    private BigDecimal ema1;

    @Column(precision = 20, scale = 2)
    private BigDecimal ema2;

    // RSI (전략 C는 사용 안 하므로 nullable)
    @Column(precision = 10, scale = 2)
    private BigDecimal rsi;

    protected Signal() {}

    public Signal(String strategyCode, String symbol, LocalDateTime signalTime,
                  String signal, BigDecimal ema1, BigDecimal ema2, BigDecimal rsi) {
        this.strategyCode = strategyCode;
        this.symbol       = symbol;
        this.signalTime   = signalTime;
        this.signal       = signal;
        this.ema1         = ema1;
        this.ema2         = ema2;
        this.rsi          = rsi;
    }

    public Long getId()                  { return id; }
    public String getStrategyCode()      { return strategyCode; }
    public String getSymbol()            { return symbol; }
    public LocalDateTime getSignalTime() { return signalTime; }
    public String getSignal()            { return signal; }
    public BigDecimal getEma1()          { return ema1; }
    public BigDecimal getEma2()          { return ema2; }
    public BigDecimal getRsi()           { return rsi; }
}