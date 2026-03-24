package com.ruoyi.emotion.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 标签统计对象 TagCount
 *
 * @author
 */
public class TagCount extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 标签名称 */
    @Excel(name = "标签名称")
    private String tagName;

    /** 使用数量 */
    @Excel(name = "数量")
    private Integer count;

    public String getTagName()
    {
        return tagName;
    }

    public void setTagName(String tagName)
    {
        this.tagName = tagName;
    }

    public Integer getCount()
    {
        return count;
    }

    public void setCount(Integer count)
    {
        this.count = count;
    }

    @Override
    public String toString()
    {
        return "TagCount{" +
                "tagName='" + tagName + '\'' +
                ", count=" + count +
                '}';
    }
}
