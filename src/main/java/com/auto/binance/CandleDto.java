package com.auto.binance;

import java.math.BigDecimal;

// record : Java 16+에서 추가된 불변 데이터 클래스
// 생성자, getter, equals, hashCode, toString을 자동으로 만들어줌
// Lombok 없이도 간결하게 DTO를 만들 수 있음
public record CandleDto(
        long openTime,       // 캔들 시작 시간 (Unix timestamp, 밀리초)
        BigDecimal open,     // 시가
        BigDecimal high,     // 고가
        BigDecimal low,      // 저가
        BigDecimal close,    // 종가 (EMA, RSI 계산에 사용)
        BigDecimal volume    // 거래량 (전략 C에서 사용 예정)
) {

    // 팩토리 메서드 : Binance 응답 배열을 CandleDto로 변환
    // Object[] 로 받는 이유 : Binance 응답이 타입이 섞인 배열이기 때문
    public static CandleDto fromRawArray(Object[] raw) {
        return new CandleDto(
                ((Number) raw[0]).longValue(),       // timestamp는 숫자로 변환
                new BigDecimal(raw[1].toString()),   // 나머지는 문자열 → BigDecimal
                new BigDecimal(raw[2].toString()),
                new BigDecimal(raw[3].toString()),
                new BigDecimal(raw[4].toString()),
                new BigDecimal(raw[5].toString())
        );
    }
}