package com.ruoyi.emotion.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.emotion.domain.StressTrend;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.emotion.mapper.BizStressSurveyMapper;
import com.ruoyi.emotion.domain.BizStressSurvey;
import com.ruoyi.emotion.service.IBizStressSurveyService;

/**
 * 压力自测Service业务层处理
 * 
 * @author lxt
 * @date 2025-11-26
 */
@Service
public class BizStressSurveyServiceImpl implements IBizStressSurveyService 
{
    @Autowired
    private BizStressSurveyMapper bizStressSurveyMapper;

    /**
     * 查询压力自测
     * 
     * @param id 压力自测主键
     * @return 压力自测
     */
    @Override
    public BizStressSurvey selectBizStressSurveyById(Long id)
    {
        return bizStressSurveyMapper.selectBizStressSurveyById(id);
    }

    /**
     * 查询压力自测列表
     * 
     * @param bizStressSurvey 压力自测
     * @return 压力自测
     */
    @Override
    public List<BizStressSurvey> selectBizStressSurveyList(BizStressSurvey bizStressSurvey)
    {
        return bizStressSurveyMapper.selectBizStressSurveyList(bizStressSurvey);
    }

    /**
     * 新增压力自测
     * 
     * @param bizStressSurvey 压力自测
     * @return 结果
     */
    @Override
    public int insertBizStressSurvey(BizStressSurvey bizStressSurvey)
    {
        bizStressSurvey.setCreateTime(DateUtils.getNowDate());
        return bizStressSurveyMapper.insertBizStressSurvey(bizStressSurvey);
    }

    /**
     * 修改压力自测
     * 
     * @param bizStressSurvey 压力自测
     * @return 结果
     */
    @Override
    public int updateBizStressSurvey(BizStressSurvey bizStressSurvey)
    {
        return bizStressSurveyMapper.updateBizStressSurvey(bizStressSurvey);
    }

    /**
     * 批量删除压力自测
     * 
     * @param ids 需要删除的压力自测主键
     * @return 结果
     */
    @Override
    public int deleteBizStressSurveyByIds(Long[] ids)
    {
        return bizStressSurveyMapper.deleteBizStressSurveyByIds(ids);
    }

    /**
     * 删除压力自测信息
     * 
     * @param id 压力自测主键
     * @return 结果
     */
    @Override
    public int deleteBizStressSurveyById(Long id)
    {
        return bizStressSurveyMapper.deleteBizStressSurveyById(id);
    }
    /**
     * 今日趋势（按小时）
     */
    @Override
    public List<StressTrend> selectTrendByDay(Long userId) {
        return bizStressSurveyMapper.selectTrendByDay(userId);
    }

    /**
     * 近 7 天趋势（按天）
     */
    @Override
    public List<StressTrend> selectTrendByWeek(Long userId) {
        return bizStressSurveyMapper.selectTrendByWeek(userId);
    }

    /**
     * 近 12 个月趋势（按月）
     */
    @Override
    public List<StressTrend> selectTrendByYear(Long userId) {
        return bizStressSurveyMapper.selectTrendByYear(userId);
    }
}
