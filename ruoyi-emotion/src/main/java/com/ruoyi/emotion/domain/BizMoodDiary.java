package com.ruoyi.emotion.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 新增日记对象 biz_mood_diary
 * 
 * @author ruoyi
 * @date 2025-11-26
 */
public class BizMoodDiary extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 用户id */
    @Excel(name = "用户id")
    private Long userId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 内容 */
    @Excel(name = "内容")
    private String content;

    /** 表情 */
    @Excel(name = "表情")
    private String emoji;

    /** 草稿 */
    @Excel(name = "草稿")
    private Long isDraft;

    /** 私密 */
    @Excel(name = "私密")
    private Long isPrivate;

    /** 颜色 */
    @Excel(name = "颜色")
    private String moodColor;

    /** 图片 */
    @Excel(name = "图片")
    private String images;

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    /** 情绪 */
    @Excel(name = "情绪")
    private String sentiment;

    /** 得分 */
    @Excel(name = "得分")
    private BigDecimal score;

    /** 关键词 */
    @Excel(name = "关键词")
    private String keywords;

    /** ai回复 */
    @Excel(name = "ai回复")
    private String aiReply;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setEmoji(String emoji) 
    {
        this.emoji = emoji;
    }

    public String getEmoji() 
    {
        return emoji;
    }

    public void setIsDraft(Long isDraft) 
    {
        this.isDraft = isDraft;
    }

    public Long getIsDraft() 
    {
        return isDraft;
    }

    public void setIsPrivate(Long isPrivate) 
    {
        this.isPrivate = isPrivate;
    }

    public Long getIsPrivate() 
    {
        return isPrivate;
    }

    public void setMoodColor(String moodColor) 
    {
        this.moodColor = moodColor;
    }

    public String getMoodColor() 
    {
        return moodColor;
    }

    public void setImages(String images) 
    {
        this.images = images;
    }

    public String getImages() 
    {
        return images;
    }

    public void setTags(String tags) 
    {
        this.tags = tags;
    }

    public String getTags() 
    {
        return tags;
    }

    public void setSentiment(String sentiment) 
    {
        this.sentiment = sentiment;
    }

    public String getSentiment() 
    {
        return sentiment;
    }

    public void setScore(BigDecimal score) 
    {
        this.score = score;
    }

    public BigDecimal getScore()
    {
        return score;
    }

    public void setKeywords(String keywords) 
    {
        this.keywords = keywords;
    }

    public String getKeywords() 
    {
        return keywords;
    }

    public void setAiReply(String aiReply) 
    {
        this.aiReply = aiReply;
    }

    public String getAiReply() 
    {
        return aiReply;
    }
    // 用于标签筛选的查询字段（不入库）
    private Long tagId;

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("title", getTitle())
            .append("content", getContent())
            .append("emoji", getEmoji())
            .append("isDraft", getIsDraft())
            .append("isPrivate", getIsPrivate())
            .append("moodColor", getMoodColor())
            .append("images", getImages())
            .append("tags", getTags())
            .append("sentiment", getSentiment())
            .append("score", getScore())
            .append("keywords", getKeywords())
            .append("aiReply", getAiReply())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
