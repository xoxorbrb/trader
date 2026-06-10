// src/main/java/com/auto/repository/SignalRepository.java
package com.auto.repository;

import com.auto.entity.Signal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SignalRepository extends JpaRepository<Signal, Long> {

    // 특정 전략의 신호 기록 전체 조회 (최신순)
    // → SELECT * FROM signal WHERE strategy_code=?
    //   ORDER BY signal_time DESC
    List<Signal> findByStrategyCodeOrderBySignalTimeDesc(String strategyCode);

    // 특정 전략의 특정 기간 신호 조회 (그래프 데이터 제공용)
    // → SELECT * FROM signal WHERE strategy_code=? AND symbol=?
    //   AND signal_time BETWEEN ? AND ? ORDER BY signal_time ASC
    List<Signal> findByStrategyCodeAndSymbolAndSignalTimeBetweenOrderBySignalTimeAsc(
            String strategyCode, String symbol,
            LocalDateTime from, LocalDateTime to
    );
}