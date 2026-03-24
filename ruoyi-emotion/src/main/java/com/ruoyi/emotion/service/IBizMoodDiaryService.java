package com.ruoyi.emotion.service;

import java.util.List;
import java.util.Map;

import com.ruoyi.emotion.domain.*;

/**
 * 新增日记Service接口
 * 
 * @author ruoyi
 * @date 2025-11-26
 */
public interface IBizMoodDiaryService 
{
    public List<TagCount> countTags();

    /**
     * 查询新增日记
     * 
     * @param id 新增日记主键
     * @return 新增日记
     */
    public BizMoodDiary selectBizMoodDiaryById(Long id);

    /**
     * 查询新增日记列表
     * 
     * @param bizMoodDiary 新增日记
     * @return 新增日记集合
     */
    public List<BizMoodDiary> selectBizMoodDiaryList(BizMoodDiary bizMoodDiary);

    /**
     * 新增新增日记
     * 
     * @param bizMoodDiary 新增日记
     * @return 结果
     */
    public int insertBizMoodDiary(BizMoodDiary bizMoodDiary);

    /**
     * 修改新增日记
     * 
     * @param bizMoodDiary 新增日记
     * @return 结果
     */
    public int updateBizMoodDiary(BizMoodDiary bizMoodDiary);

    /**
     * 批量删除新增日记
     * 
     * @param ids 需要删除的新增日记主键集合
     * @return 结果
     */
    public int deleteBizMoodDiaryByIds(Long[] ids);

    /**
     * 删除新增日记信息
     * 
     * @param id 新增日记主键
     * @return 结果
     */
    public int deleteBizMoodDiaryById(Long id);


    List<MoodTrend> getMoodTrend(Long userId, String type);

    List<MoodDistribution> getMoodDistribution(Long userId);


    Map<String, Object> getDashboardData(Long userId);

    List<MoodCalendarVO> getMoodCalendar(Long userId, int year, int month);


}
