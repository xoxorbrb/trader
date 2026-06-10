// src/main/java/com/auto/entity/Candle.java
package com.auto.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// @Entity   : 이 클래스가 DB 테이블과 매핑됨을 선언
// @Table    : 매핑할 테이블 이름 지정
//             name을 안 쓰면 클래스명(Candle)이 테이블명이 됨
@Entity
@Table(
        name = "candle",
        // 심볼 + 봉단위 + 시간 조합은 중복이 없어야 함
        // 예) BTCUSDT + 1h + 2026-06-07T09:00 은 딱 하나만 존재
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"symbol", "interval_type", "open_time"}
        )
)
public class Candle {

    // @Id            : 기본키(PK) 컬럼
    // @GeneratedValue: DB가 자동으로 증가시켜주는 값 (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column : 컬럼 상세 설정
    // nullable = false → NOT NULL 제약조건
    @Column(nullable = false, length = 20)
    private String symbol;          // 거래쌍 (예: BTCUSDT)

    // interval은 SQL 예약어라 interval_type으로 컬럼명 지정
    @Column(name = "interval_type", nullable = false, length = 10)
    private String intervalType;    // 봉단위 (예: 15m, 1h)

    @Column(nullable = false)
    private LocalDateTime openTime; // 캔들 시작 시간

    // precision : 전체 자릿수, scale : 소수점 자릿수
    // 비트코인 가격은 소수점 2자리, 거래량은 소수점 8자리
    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal open;        // 시가

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal high;        // 고가

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal low;         // 저가

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal close;       // 종가

    @Column(nullable = false, precision = 30, scale = 8)
    private BigDecimal volume;      // 거래량

    // JPA는 기본 생성자가 반드시 필요
    // protected 로 선언해서 외부에서 직접 생성 못하게 막음
    protected Candle() {}

    // 실제 사용할 생성자
    public Candle(String symbol, String intervalType, LocalDateTime openTime,
                  BigDecimal open, BigDecimal high, BigDecimal low,
                  BigDecimal close, BigDecimal volume) {
        this.symbol       = symbol;
        this.intervalType = intervalType;
        this.openTime     = openTime;
        this.open         = open;
        this.high         = high;
        this.low          = low;
        this.close        = close;
        this.volume       = volume;
    }

    // Getter (JPA, JSON 직렬화에 필요)
    public Long getId()              { return id; }
    public String getSymbol()        { return symbol; }
    public String getIntervalType()  { return intervalType; }
    public LocalDateTime getOpenTime(){ return openTime; }
    public BigDecimal getOpen()      { return open; }
    public BigDecimal getHigh()      { return high; }
    public BigDecimal getLow()       { return low; }
    public BigDecimal getClose()     { return close; }
    public BigDecimal getVolume()    { return volume; }
}