package com.ruoyi.emotion.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 私人陪伴师对象 chat_memory
 * 
 * @author xintian
 * @date 2025-12-14
 */
public class ChatMemory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记忆ID */
    private Long memoryId;

    /** 用户ID（sys_user.user_id） */
    @Excel(name = "用户ID", readConverterExp = "s=ys_user.user_id")
    private Long userId;

    /** 陪聊对象人格 */
    @Excel(name = "陪聊对象人格")
    private String persona;

    /** 记忆类型（emotion/event/preference） */
    @Excel(name = "记忆类型", readConverterExp = "e=motion/event/preference")
    private String memoryType;

    /** 记忆内容 */
    @Excel(name = "记忆内容")
    private String content;

    /** 重要程度（1-5） */
    @Excel(name = "重要程度", readConverterExp = "1=-5")
    private Long importance;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public void setMemoryId(Long memoryId) 
    {
        this.memoryId = memoryId;
    }

    public Long getMemoryId() 
    {
        return memoryId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setPersona(String persona) 
    {
        this.persona = persona;
    }

    public String getPersona() 
    {
        return persona;
    }

    public void setMemoryType(String memoryType) 
    {
        this.memoryType = memoryType;
    }

    public String getMemoryType() 
    {
        return memoryType;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setImportance(Long importance) 
    {
        this.importance = importance;
    }

    public Long getImportance() 
    {
        return importance;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("memoryId", getMemoryId())
            .append("userId", getUserId())
            .append("persona", getPersona())
            .append("memoryType", getMemoryType())
            .append("content", getContent())
            .append("importance", getImportance())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("createTime", getCreateTime())
            .toString();
    }
}
