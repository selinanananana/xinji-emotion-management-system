package com.ruoyi.emotion.mapper;

import java.util.List;
import com.ruoyi.emotion.domain.ChatMemory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 私人陪伴师Mapper接口
 * 
 * @author xintian
 * @date 2025-12-14
 */
@Mapper
public interface ChatMemoryMapper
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
     * 删除私人陪伴师
     * 
     * @param memoryId 私人陪伴师主键
     * @return 结果
     */
    public int deleteChatMemoryByMemoryId(Long memoryId);

    /**
     * 批量删除私人陪伴师
     * 
     * @param memoryIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteChatMemoryByMemoryIds(Long[] memoryIds);
    /**
     * 查询某用户 + 某人格的有效记忆（陪聊用）
     */
    List<ChatMemory> getChatMemory(
            @Param("userId") Long userId,
            @Param("persona") String persona
    );
    /**
     * 查询聊天历史（分页，按时间倒序）
     */
    List<ChatMemory> selectChatHistory(
            @Param("userId") Long userId,
            @Param("persona") String persona
    );

}
