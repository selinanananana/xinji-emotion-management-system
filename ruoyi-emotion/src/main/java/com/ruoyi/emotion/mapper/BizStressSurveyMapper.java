package com.ruoyi.emotion.mapper;

import java.util.List;
import com.ruoyi.emotion.domain.BizStressSurvey;
import com.ruoyi.emotion.domain.StressTrend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 压力自测Mapper接口
 * 
 * @author lxt
 * @date 2025-11-26
 */
@Mapper
public interface BizStressSurveyMapper 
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
     * 删除压力自测
     * 
     * @param id 压力自测主键
     * @return 结果
     */
    public int deleteBizStressSurveyById(Long id);

    /**
     * 批量删除压力自测
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBizStressSurveyByIds(Long[] ids);
    List<StressTrend> selectTrendByDay(@Param("userId") Long userId);

    List<StressTrend> selectTrendByWeek(@Param("userId") Long userId);

    List<StressTrend> selectTrendByYear(@Param("userId") Long userId);
}
