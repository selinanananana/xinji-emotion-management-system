package com.ruoyi.emotion.mapper;

import java.util.List;

import com.ruoyi.emotion.domain.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 新增日记Mapper接口
 * 
 * @author ruoyi
 * @date 2025-11-26
 */

@Mapper
public interface BizMoodDiaryMapper 
{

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
     * 删除新增日记
     * 
     * @param id 新增日记主键
     * @return 结果
     */
    public int deleteBizMoodDiaryById(Long id);

    /**
     * 批量删除新增日记
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBizMoodDiaryByIds(Long[] ids);


    List<TagCount> countTags();




    List<MoodTrend> selectTrendByDay(@Param("userId") Long userId);
    List<MoodTrend> selectTrendByWeek(@Param("userId") Long userId);
    List<MoodTrend> selectTrendByYear(@Param("userId") Long userId);
    List<MoodDistribution> selectMoodDistribution(Long userId);
    int countToday(Long userId);

    int countTotal(Long userId);

    String findLatestSentiment(Long userId);
    List<MoodCalendarVO> selectMoodCalendarByMonth(
            @Param("userId") Long userId,
            @Param("year") int year,
            @Param("month") int month
    );

}
