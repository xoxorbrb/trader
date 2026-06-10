// src/main/java/com/auto/repository/CandleRepository.java
package com.auto.repository;

import com.auto.entity.Candle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// JpaRepository<엔티티, PK타입> 를 상속받으면
// save, findById, findAll, delete 등 기본 메서드를 자동으로 제공
// 추가로 필요한 쿼리는 메서드 이름으로 자동 생성됨
public interface CandleRepository extends JpaRepository<Candle, Long> {

    // 심볼 + 봉단위 + 시간으로 캔들 1개 조회
    // 중복 저장 방지할 때 사용
    // → SELECT * FROM candle WHERE symbol=? AND interval_type=? AND open_time=?
    Optional<Candle> findBySymbolAndIntervalTypeAndOpenTime(
            String symbol, String intervalType, LocalDateTime openTime
    );

    // 심볼 + 봉단위로 최신순 N개 조회
    // 지표 계산할 때 사용
    // → SELECT * FROM candle WHERE symbol=? AND interval_type=?
    //   ORDER BY open_time DESC LIMIT ?
    List<Candle> findTopBySymbolAndIntervalTypeOrderByOpenTimeDesc(
            String symbol, String intervalType
    );

    // 특정 기간의 캔들 조회 (그래프 데이터 제공용)
    // → SELECT * FROM candle WHERE symbol=? AND interval_type=?
    //   AND open_time BETWEEN ? AND ? ORDER BY open_time ASC
    List<Candle> findBySymbolAndIntervalTypeAndOpenTimeBetweenOrderByOpenTimeAsc(
            String symbol, String intervalType,
            LocalDateTime from, LocalDateTime to
    );
}