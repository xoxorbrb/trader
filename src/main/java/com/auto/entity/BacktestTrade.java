// src/main/java/com/auto/entity/BacktestTrade.java
package com.auto.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 백테스트 거래 기록 테이블
// 과거 데이터로 시뮬레이션한 매수/매도 기록
// 전략 A, B, C 모두 strategy_code 로 구분해서 저장
@Entity
@Table(name = "backtest_trade")
public class BacktestTrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "strategy_code", nullable = false, length = 10)
    private String strategyCode;    // 전략 코드 (A / B / C)

    @Column(nullable = false, length = 20)
    private String symbol;          // 거래쌍 (BTCUSDT)

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;  // 매수 시간

    @Column(name = "entry_price", nullable = false, precision = 20, scale = 2)
    private BigDecimal entryPrice;    // 매수 가격

    // 매도 전이면 null (포지션 보유 중)
    @Column(name = "exit_time")
    private LocalDateTime exitTime;   // 매도 시간

    @Column(name = "exit_price", precision = 20, scale = 2)
    private BigDecimal exitPrice;     // 매도 가격

    // 수익률 = (매도가 - 매수가) / 매수가 × 100
    // 매도 전이면 null
    @Column(name = "profit_rate", precision = 10, scale = 4)
    private BigDecimal profitRate;    // 수익률 (%)

    // WIN: 수익, LOSS: 손실, OPEN: 포지션 보유 중
    @Column(nullable = false, length = 10)
    private String result;            // 거래 결과

    protected BacktestTrade() {}

    // 매수 시점에 생성하는 생성자 (매도 정보는 아직 없음)
    public BacktestTrade(String strategyCode, String symbol,
                         LocalDateTime entryTime, BigDecimal entryPrice) {
        this.strategyCode = strategyCode;
        this.symbol       = symbol;
        this.entryTime    = entryTime;
        this.entryPrice   = entryPrice;
        this.result       = "OPEN"; // 매수 직후는 포지션 보유 중
    }

    // 매도 시점에 호출해서 거래 완료 처리
    public void close(LocalDateTime exitTime, BigDecimal exitPrice, BigDecimal profitRate) {
        this.exitTime   = exitTime;
        this.exitPrice  = exitPrice;
        this.profitRate = profitRate;
        this.result     = profitRate.compareTo(BigDecimal.ZERO) >= 0 ? "WIN" : "LOSS";
    }

    public Long getId()                  { return id; }
    public String getStrategyCode()      { return strategyCode; }
    public String getSymbol()            { return symbol; }
    public LocalDateTime getEntryTime()  { return entryTime; }
    public BigDecimal getEntryPrice()    { return entryPrice; }
    public LocalDateTime getExitTime()   { return exitTime; }
    public BigDecimal getExitPrice()     { return exitPrice; }
    public BigDecimal getProfitRate()    { return profitRate; }
    public String getResult()            { return result; }
}