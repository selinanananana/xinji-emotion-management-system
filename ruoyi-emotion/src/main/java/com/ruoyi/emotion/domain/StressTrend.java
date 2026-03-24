package com.ruoyi.emotion.domain;

public class StressTrend {

    private String time;   // x 轴时间，例如："2025-12-01"、"14:30"、"2025-12"
    private Double score;  // 平均压力分

    public String getTime() {
        return time;
    }
    public void setTime(String time) {
        this.time = time;
    }

    public Double getScore() {
        return score;
    }
    public void setScore(Double score) {
        this.score = score;
    }
}
