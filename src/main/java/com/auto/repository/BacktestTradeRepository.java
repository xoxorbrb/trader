// src/main/java/com/auto/repository/BacktestTradeRepository.java
package com.auto.repository;

import com.auto.entity.BacktestTrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BacktestTradeRepository extends JpaRepository<BacktestTrade, Long> {

    // 특정 전략의 백테스트 거래 기록 전체 조회 (최신순)
    List<BacktestTrade> findByStrategyCodeOrderByEntryTimeDesc(String strategyCode);

    // 현재 포지션 보유 중인 거래 조회
    // 매수는 됐는데 아직 매도 안 된 상태
    // → SELECT * FROM backtest_trade WHERE strategy_code=? AND result='OPEN'
    Optional<BacktestTrade> findByStrategyCodeAndResult(String strategyCode, String result);

    // 전략별 평균 수익률 조회
    // @Query : 메서드 이름으로 표현하기 어려운 쿼리는 직접 작성
    @Query("SELECT AVG(b.profitRate) FROM BacktestTrade b WHERE b.strategyCode = :strategyCode AND b.result != 'OPEN'")
    Double findAvgProfitRateByStrategyCode(String strategyCode);

}