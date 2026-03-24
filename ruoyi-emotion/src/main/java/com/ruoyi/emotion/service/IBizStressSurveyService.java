package com.ruoyi.emotion.service;

import java.util.List;
import com.ruoyi.emotion.domain.BizStressSurvey;
import com.ruoyi.emotion.domain.StressTrend;

/**
 * 压力自测Service接口
 * 
 * @author lxt
 * @date 2025-11-26
 */
public interface IBizStressSurveyService 
{
    /**
     * 查询压力自测
     * 
     * @param id 压力自测主键
     * @return 压力自测
     */
    public BizStressSurvey selectBizStressSurveyById(Long id);

    /**
     * 查询压力自测列表
     * 
     * @param bizStressSurvey 压力自测
     * @return 压力自测集合
     */
    public List<BizStressSurvey> selectBizStressSurveyList(BizStressSurvey bizStressSurvey);

    /**
     * 新增压力自测
     * 
     * @param bizStressSurvey 压力自测
     * @return 结果
     */
    public int insertBizStressSurvey(BizStressSurvey bizStressSurvey);

    /**
     * 修改压力自测
     * 
     * @param bizStressSurvey 压力自测
     * @return 结果
     */
    public int updateBizStressSurvey(BizStressSurvey bizStressSurvey);

    /**
     * 批量删除压力自测
     * 
     * @param ids 需要删除的压力自测主键集合
     * @return 结果
     */
    public int deleteBizStressSurveyByIds(Long[] ids);

    /**
     * 删除压力自测信息
     * 
     * @param id 压力自测主键
     * @return 结果
     */
    public int deleteBizStressSurveyById(Long id);
    List<StressTrend> selectTrendByDay(Long userId);

    List<StressTrend> selectTrendByWeek(Long userId);

    List<StressTrend> selectTrendByYear(Long userId);

}
