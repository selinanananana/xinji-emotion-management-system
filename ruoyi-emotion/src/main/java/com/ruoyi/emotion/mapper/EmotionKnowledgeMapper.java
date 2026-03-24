package com.ruoyi.emotion.mapper;

import java.util.List;
import com.ruoyi.emotion.domain.EmotionKnowledge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 情绪知识Mapper接口
 * 
 * @author ruoyi
 * @date 2025-12-14
 */
@Mapper
public interface EmotionKnowledgeMapper
{
    /**
     * 查询情绪知识
     * 
     * @param id 情绪知识主键
     * @return 情绪知识
     */
    public EmotionKnowledge selectEmotionKnowledgeById(Long id);

    /**
     * 查询情绪知识列表
     * 
     * @param emotionKnowledge 情绪知识
     * @return 情绪知识集合
     */
    public List<EmotionKnowledge> selectEmotionKnowledgeList(EmotionKnowledge emotionKnowledge);

    /**
     * 新增情绪知识
     * 
     * @param emotionKnowledge 情绪知识
     * @return 结果
     */
    public int insertEmotionKnowledge(EmotionKnowledge emotionKnowledge);

    /**
     * 修改情绪知识
     * 
     * @param emotionKnowledge 情绪知识
     * @return 结果
     */
    public int updateEmotionKnowledge(EmotionKnowledge emotionKnowledge);

    /**
     * 删除情绪知识
     * 
     * @param id 情绪知识主键
     * @return 结果
     */
    public int deleteEmotionKnowledgeById(Long id);

    /**
     * 批量删除情绪知识
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEmotionKnowledgeByIds(Long[] ids);
}
