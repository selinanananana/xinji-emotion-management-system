package com.ruoyi.emotion.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.emotion.mapper.EmotionKnowledgeMapper;
import com.ruoyi.emotion.domain.EmotionKnowledge;
import com.ruoyi.emotion.service.IEmotionKnowledgeService;

/**
 * 情绪知识Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-12-14
 */
@Service
public class EmotionKnowledgeServiceImpl implements IEmotionKnowledgeService 
{
    @Autowired
    private EmotionKnowledgeMapper emotionKnowledgeMapper;

    /**
     * 查询情绪知识
     * 
     * @param id 情绪知识主键
     * @return 情绪知识
     */
    @Override
    public EmotionKnowledge selectEmotionKnowledgeById(Long id)
    {
        return emotionKnowledgeMapper.selectEmotionKnowledgeById(id);
    }

    /**
     * 查询情绪知识列表
     * 
     * @param emotionKnowledge 情绪知识
     * @return 情绪知识
     */
    @Override
    public List<EmotionKnowledge> selectEmotionKnowledgeList(EmotionKnowledge emotionKnowledge)
    {
        return emotionKnowledgeMapper.selectEmotionKnowledgeList(emotionKnowledge);
    }

    /**
     * 新增情绪知识
     * 
     * @param emotionKnowledge 情绪知识
     * @return 结果
     */
    @Override
    public int insertEmotionKnowledge(EmotionKnowledge emotionKnowledge)
    {
        emotionKnowledge.setCreateTime(DateUtils.getNowDate());
        return emotionKnowledgeMapper.insertEmotionKnowledge(emotionKnowledge);
    }

    /**
     * 修改情绪知识
     * 
     * @param emotionKnowledge 情绪知识
     * @return 结果
     */
    @Override
    public int updateEmotionKnowledge(EmotionKnowledge emotionKnowledge)
    {
        return emotionKnowledgeMapper.updateEmotionKnowledge(emotionKnowledge);
    }

    /**
     * 批量删除情绪知识
     * 
     * @param ids 需要删除的情绪知识主键
     * @return 结果
     */
    @Override
    public int deleteEmotionKnowledgeByIds(Long[] ids)
    {
        return emotionKnowledgeMapper.deleteEmotionKnowledgeByIds(ids);
    }

    /**
     * 删除情绪知识信息
     * 
     * @param id 情绪知识主键
     * @return 结果
     */
    @Override
    public int deleteEmotionKnowledgeById(Long id)
    {
        return emotionKnowledgeMapper.deleteEmotionKnowledgeById(id);
    }
}
