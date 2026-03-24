package com.ruoyi.emotion.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 情绪占比实体
 */
public class MoodDistribution extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 情绪类型 */
    private String sentiment;

    /** 数量 */
    private Integer count;

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "MoodDistribution{" +
                "sentiment='" + sentiment + '\'' +
                ", count=" + count +
                '}';
    }
}
