package com.ruoyi.emotion.service;

import java.util.List;
import com.ruoyi.emotion.domain.ChatMemory;

/**
 * 私人陪伴师Service接口
 * 
 * @author xintian
 * @date 2025-12-14
 */
public interface IChatMemoryService 
{
    /**
     * 查询私人陪伴师
     * 
     * @param memoryId 私人陪伴师主键
     * @return 私人陪伴师
     */
    public ChatMemory selectChatMemoryByMemoryId(Long memoryId);

    /**
     * 查询私人陪伴师列表
     * 
     * @param chatMemory 私人陪伴师
     * @return 私人陪伴师集合
     */
    public List<ChatMemory> selectChatMemoryList(ChatMemory chatMemory);

    /**
     * 新增私人陪伴师
     * 
     * @param chatMemory 私人陪伴师
     * @return 结果
     */
    public int insertChatMemory(ChatMemory chatMemory);

    /**
     * 修改私人陪伴师
     * 
     * @param chatMemory 私人陪伴师
     * @return 结果
     */
    public int updateChatMemory(ChatMemory chatMemory);

    /**
     * 批量删除私人陪伴师
     * 
     * @param memoryIds 需要删除的私人陪伴师主键集合
     * @return 结果
     */
    public int deleteChatMemoryByMemoryIds(Long[] memoryIds);

    /**
     * 删除私人陪伴师信息
     * 
     * @param memoryId 私人陪伴师主键
     * @return 结果
     */
    public int deleteChatMemoryByMemoryId(Long memoryId);
    /**
     * 陪聊：保存一条记忆
     */
    void saveChatMemory(ChatMemory memory);

    /**
     * 陪聊：获取用户记忆
     */
    List<ChatMemory> getChatMemory(Long userId, String persona);
    List<ChatMemory> selectChatHistory(Long userId, String persona);

}
