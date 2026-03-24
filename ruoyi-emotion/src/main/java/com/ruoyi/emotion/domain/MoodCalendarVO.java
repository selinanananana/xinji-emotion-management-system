package com.ruoyi.emotion.domain;

/**
 * @Author: xintian
 * @CreateTime: 2025-12-13 22:42
 * @Version: 1.0
 */
public class MoodCalendarVO {
    /** 日期：yyyy-MM-dd */
    private String day;

    /** 当天平均情绪分 */
    private Double score;

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}
