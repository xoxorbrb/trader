// src/main/java/com/auto/repository/TradeRepository.java
package com.auto.repository;

import com.auto.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

// 실거래 기록 Repository
// 나중에 실거래 기능 구현 시 사용
public interface TradeRepository extends JpaRepository<Trade, Long> {

    // 현재 포지션 보유 중인 실거래 조회
    // 매수 주문 후 아직 매도 안 된 상태
    Optional<Trade> findByStrategyCodeAndStatus(String strategyCode, String status);

    // 특정 전략의 실거래 기록 전체 조회 (최신순)
    List<Trade> findByStrategyCodeOrderByEntryTimeDesc(String strategyCode);

    // 전략별 실거래 평균 수익률 (수수료 반영된 실제 수익률)
    @Query("SELECT AVG(t.profitRate) FROM Trade t WHERE t.strategyCode = :strategyCode AND t.status = 'CLOSED'")
    Double findAvgProfitRateByStrategyCode(String strategyCode);

    // 바이낸스 주문 ID로 거래 조회 (실거래 체결 확인용)
    Optional<Trade> findByOrderId(String orderId);
}