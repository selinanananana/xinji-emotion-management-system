package com.ruoyi.emotion.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.emotion.mapper.ChatMemoryMapper;
import com.ruoyi.emotion.domain.ChatMemory;
import com.ruoyi.emotion.service.IChatMemoryService;

/**
 * 私人陪伴师Service业务层处理
 * 
 * @author xintian
 * @date 2025-12-14
 */
@Service
public class ChatMemoryServiceImpl implements IChatMemoryService 
{
    @Autowired
    private ChatMemoryMapper chatMemoryMapper;

    /**
     * 查询私人陪伴师
     * 
     * @param memoryId 私人陪伴师主键
     * @return 私人陪伴师
     */
    @Override
    public ChatMemory selectChatMemoryByMemoryId(Long memoryId)
    {
        return chatMemoryMapper.selectChatMemoryByMemoryId(memoryId);
    }

    /**
     * 查询私人陪伴师列表
     * 
     * @param chatMemory 私人陪伴师
     * @return 私人陪伴师
     */
    @Override
    public List<ChatMemory> selectChatMemoryList(ChatMemory chatMemory)
    {
        return chatMemoryMapper.selectChatMemoryList(chatMemory);
    }

    /**
     * 新增私人陪伴师
     * 
     * @param chatMemory 私人陪伴师
     * @return 结果
     */
    @Override
    public int insertChatMemory(ChatMemory chatMemory)
    {
        chatMemory.setCreateTime(DateUtils.getNowDate());
        return chatMemoryMapper.insertChatMemory(chatMemory);
    }

    /**
     * 修改私人陪伴师
     * 
     * @param chatMemory 私人陪伴师
     * @return 结果
     */
    @Override
    public int updateChatMemory(ChatMemory chatMemory)
    {
        return chatMemoryMapper.updateChatMemory(chatMemory);
    }

    /**
     * 批量删除私人陪伴师
     * 
     * @param memoryIds 需要删除的私人陪伴师主键
     * @return 结果
     */
    @Override
    public int deleteChatMemoryByMemoryIds(Long[] memoryIds)
    {
        return chatMemoryMapper.deleteChatMemoryByMemoryIds(memoryIds);
    }

    /**
     * 删除私人陪伴师信息
     * 
     * @param memoryId 私人陪伴师主键
     * @return 结果
     */
    @Override
    public int deleteChatMemoryByMemoryId(Long memoryId)
    {
        return chatMemoryMapper.deleteChatMemoryByMemoryId(memoryId);
    }
    @Override
    public void saveChatMemory(ChatMemory memory)
    {
        // 🌱 基础过滤：太短的不记
        if (memory.getContent() == null || memory.getContent().length() < 6)
        {
            return;
        }

        // 默认状态
        memory.setStatus("0");
        memory.setCreateTime(DateUtils.getNowDate());

        chatMemoryMapper.insertChatMemory(memory);
    }

    @Override
    public List<ChatMemory> getChatMemory(Long userId, String persona) {
        return chatMemoryMapper.getChatMemory(userId, persona);
    }
    @Override
    public List<ChatMemory> selectChatHistory(Long userId, String persona) {
        return chatMemoryMapper.selectChatHistory(userId, persona);
    }


}
