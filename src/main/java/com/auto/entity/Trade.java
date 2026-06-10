// src/main/java/com/auto/entity/Trade.java
package com.auto.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 실거래 기록 테이블
// 백테스트와 분리된 실제 거래 기록
// 나중에 실거래 기능 구현 시 사용
@Entity
@Table(name = "trade")
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "strategy_code", nullable = false, length = 10)
    private String strategyCode;    // 어떤 전략으로 거래했는지 (A / B / C)

    @Column(nullable = false, length = 20)
    private String symbol;          // 거래쌍 (BTCUSDT)

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;  // 매수 시간

    @Column(name = "entry_price", nullable = false, precision = 20, scale = 2)
    private BigDecimal entryPrice;    // 매수 가격

    // 매도 전이면 null
    @Column(name = "exit_time")
    private LocalDateTime exitTime;   // 매도 시간

    @Column(name = "exit_price", precision = 20, scale = 2)
    private BigDecimal exitPrice;     // 매도 가격

    @Column(name = "profit_rate", precision = 10, scale = 4)
    private BigDecimal profitRate;    // 실제 수익률 (수수료 반영)

    // 바이낸스에서 발급하는 주문 ID
    // 실거래에서만 존재하는 필드 (백테스트와 분리한 핵심 이유)
    @Column(name = "order_id", length = 50)
    private String orderId;

    // 수수료 (실제 차감된 금액)
    @Column(precision = 20, scale = 8)
    private BigDecimal fee;

    // OPEN: 포지션 보유 중, CLOSED: 거래 완료, CANCELLED: 취소됨
    @Column(nullable = false, length = 20)
    private String status;

    protected Trade() {}

    // 매수 시점에 생성하는 생성자
    public Trade(String strategyCode, String symbol,
                 LocalDateTime entryTime, BigDecimal entryPrice,
                 String orderId, BigDecimal fee) {
        this.strategyCode = strategyCode;
        this.symbol       = symbol;
        this.entryTime    = entryTime;
        this.entryPrice   = entryPrice;
        this.orderId      = orderId;
        this.fee          = fee;
        this.status       = "OPEN";
    }

    // 매도 시점에 호출해서 거래 완료 처리
    public void close(LocalDateTime exitTime, BigDecimal exitPrice,
                      BigDecimal profitRate, BigDecimal fee) {
        this.exitTime   = exitTime;
        this.exitPrice  = exitPrice;
        this.profitRate = profitRate;
        this.fee        = this.fee.add(fee); // 매수 수수료 + 매도 수수료 합산
        this.status     = "CLOSED";
    }

    public Long getId()                  { return id; }
    public String getStrategyCode()      { return strategyCode; }
    public String getSymbol()            { return symbol; }
    public LocalDateTime getEntryTime()  { return entryTime; }
    public BigDecimal getEntryPrice()    { return entryPrice; }
    public LocalDateTime getExitTime()   { return exitTime; }
    public BigDecimal getExitPrice()     { return exitPrice; }
    public BigDecimal getProfitRate()    { return profitRate; }
    public String getOrderId()           { return orderId; }
    public BigDecimal getFee()           { return fee; }
    public String getStatus()            { return status; }
}