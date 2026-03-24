package com.ruoyi.emotion.domain;

import com.ruoyi.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * 情绪趋势实体：用于折线图 time vs score
 */
public class MoodTrend extends BaseEntity{


    private String time;
    private BigDecimal score; // 改为 BigDecimal

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }


    @Override
    public String toString() {
        return "MoodTrend{" +
                "time='" + time + '\'' +
                ", score=" + score +
                '}';
    }
}
