package com.ruoyi.emotion.service;

import java.util.List;
import com.ruoyi.emotion.domain.EmotionKnowledge;

/**
 * 情绪知识Service接口
 * 
 * @author ruoyi
 * @date 2025-12-14
 */
public interface IEmotionKnowledgeService 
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
     * 批量删除情绪知识
     * 
     * @param ids 需要删除的情绪知识主键集合
     * @return 结果
     */
    public int deleteEmotionKnowledgeByIds(Long[] ids);

    /**
     * 删除情绪知识信息
     * 
     * @param id 情绪知识主键
     * @return 结果
     */
    public int deleteEmotionKnowledgeById(Long id);
}
