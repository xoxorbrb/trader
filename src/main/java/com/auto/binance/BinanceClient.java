package com.auto.binance;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;

// @Component : Spring이 이 클래스를 Bean으로 등록해서 관리
// 다른 클래스에서 @Autowired 또는 생성자 주입으로 사용 가능
@Component
public class BinanceClient {

    private final WebClient webClient;

    // @Value : application.yml 의 값을 주입받음
    // "${binance.base-url}" → "https://api.binance.com"
    public BinanceClient(@Value("${binance.base-url}") String baseUrl) {
        // WebClient 인스턴스 생성. baseUrl을 설정해두면
        // 이후 요청에서 경로만 지정해도 됨
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Binance에서 캔들 데이터를 가져옴
     *
     * 호출되는 실제 URL 예시:
     * https://api.binance.com/api/v3/klines?symbol=BTCUSDT&interval=1h&limit=250
     *
     * @param symbol   거래쌍 (예: "BTCUSDT")
     * @param interval 봉 단위 (예: "1h" = 1시간봉)
     * @param limit    가져올 캔들 개수
     * @return CandleDto 리스트 (오래된 순 → 최신 순)
     */
    public List<CandleDto> fetchCandles(String symbol, String interval, int limit) {

        // WebClient로 GET 요청
        // Object[][] 로 받는 이유 : Binance 응답이 2차원 배열이기 때문
        //   [[캔들1 데이터...], [캔들2 데이터...], ...]
        Object[][] raw = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v3/klines")
                        .queryParam("symbol", symbol)
                        .queryParam("interval", interval)
                        .queryParam("limit", limit)
                        .build())
                .retrieve()          // 응답 받기 시작
                .bodyToMono(Object[][].class)  // 응답 바디를 Object[][] 타입으로 변환
                .block();            // 비동기를 동기처럼 처리 (응답 올 때까지 대기)

        if (raw == null || raw.length == 0) {
            throw new IllegalStateException("Binance API로부터 캔들 데이터를 받지 못했습니다.");
        }

        // 2차원 배열의 각 행(캔들 1개)을 CandleDto로 변환
        return Arrays.stream(raw)
                .map(CandleDto::fromRawArray)
                .toList();
    }
}