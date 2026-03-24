package com.ruoyi.emotion.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.emotion.domain.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ruoyi.emotion.mapper.BizMoodDiaryMapper;
import com.ruoyi.emotion.service.IBizMoodDiaryService;

/**
 * 新增日记Service业务层处理（含 AI 情绪分析）
 *
 */
@Service
public class BizMoodDiaryServiceImpl implements IBizMoodDiaryService
{
    @Autowired
    private BizMoodDiaryMapper bizMoodDiaryMapper;

    private RestTemplate restTemplate = new RestTemplate();

    private final String TEXT_EMOTION_URL = "http://127.0.0.1:5002/emotion/text";
    private final String IMAGE_EMOTION_URL = "http://127.0.0.1:5002/emotion/image";
    @Override
    public List<TagCount> countTags() {
        return bizMoodDiaryMapper.countTags();
    }

    /**
     * 新增新增日记（带 AI 分析）
     */
    @Override
    public int insertBizMoodDiary(BizMoodDiary diary)
    {
        diary.setCreateTime(DateUtils.getNowDate());

        try {
            Map<String, Object> aiResult = analyzeEmotion(diary.getContent(), diary.getImages());

            diary.setSentiment((String) aiResult.get("textLabel"));
            diary.setScore(BigDecimal.valueOf(((Double) aiResult.get("textScore")).floatValue()));
            diary.setAiReply((String) aiResult.get("aiReply"));

            // 如果有图片结果
            if (aiResult.containsKey("imageLabel")) {
                diary.setSentiment((String) aiResult.get("imageLabel")); // 可以覆盖或自定义融合
                diary.setScore(BigDecimal.valueOf(((Double) aiResult.get("imageScore")).floatValue()));
            }
        } catch (Exception e) {
            e.printStackTrace();
            // AI 分析异常不影响新增，可以记录日志
        }

        return bizMoodDiaryMapper.insertBizMoodDiary(diary);
    }

    /**
     * 调用 Python Flask 服务进行情绪分析
     */
    private Map<String, Object> analyzeEmotion(String content, String imageUrl) {
        Map<String, Object> result = new HashMap<>();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 文本分析
        Map<String, String> textBody = new HashMap<>();
        textBody.put("content", content);
        HttpEntity<Map<String, String>> textRequest = new HttpEntity<>(textBody, headers);
        Map<String, Object> textResp = restTemplate.postForObject(TEXT_EMOTION_URL, textRequest, Map.class);
        result.put("textLabel", textResp.get("label"));
        result.put("textScore", textResp.get("score"));

        // 图片分析
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Map<String, String> imgBody = new HashMap<>();
            imgBody.put("imageUrl", imageUrl);
            HttpEntity<Map<String, String>> imgRequest = new HttpEntity<>(imgBody, headers);
            Map<String, Object> imgResp = restTemplate.postForObject(IMAGE_EMOTION_URL, imgRequest, Map.class);
            result.put("imageLabel", imgResp.get("label"));
            result.put("imageScore", imgResp.get("score"));
        }

        // 生成 AI 鼓励语
        double score = ((Double) result.getOrDefault("textScore", 0.0));
        if (result.containsKey("imageScore")) {
            score = (score + ((Double) result.get("imageScore"))) / 2;
        }

        if (score > 0.7) {
            result.put("aiReply", "今天你的心情不错，加油保持！");
        } else if (score > 0.4) {
            result.put("aiReply", "心情一般，适当休息一下吧~");
        } else {
            result.put("aiReply", "情绪有些低落，深呼吸一下，一切都会好起来！");
        }

        return result;
    }

    /* ================== 以下为原有方法 ================== */

    @Override
    public BizMoodDiary selectBizMoodDiaryById(Long id)
    {
        return bizMoodDiaryMapper.selectBizMoodDiaryById(id);
    }

    @Override
    public List<BizMoodDiary> selectBizMoodDiaryList(BizMoodDiary bizMoodDiary)
    {
        return bizMoodDiaryMapper.selectBizMoodDiaryList(bizMoodDiary);
    }

    @Override
    public int updateBizMoodDiary(BizMoodDiary bizMoodDiary)
    {
        bizMoodDiary.setUpdateTime(DateUtils.getNowDate());
        return bizMoodDiaryMapper.updateBizMoodDiary(bizMoodDiary);
    }

    @Override
    public int deleteBizMoodDiaryByIds(Long[] ids)
    {
        return bizMoodDiaryMapper.deleteBizMoodDiaryByIds(ids);
    }

    @Override
    public int deleteBizMoodDiaryById(Long id)
    {
        return bizMoodDiaryMapper.deleteBizMoodDiaryById(id);
    }

    @Override
    public List<MoodTrend> getMoodTrend(Long userId, String type) {

        switch (type) {
            case "day":
                return bizMoodDiaryMapper.selectTrendByDay(userId);
            case "week":
                return bizMoodDiaryMapper.selectTrendByWeek(userId);
            case "year":
                return bizMoodDiaryMapper.selectTrendByYear(userId);
            default:
                return bizMoodDiaryMapper.selectTrendByDay(userId);
        }
    }



    @Override
    public List<MoodDistribution> getMoodDistribution(Long userId) {
        return bizMoodDiaryMapper.selectMoodDistribution(userId);
    }


    @Autowired
    private BizMoodDiaryMapper diaryMapper;

    @Autowired
    private BizMoodDiaryMapper tagMapper; // 用于统计标签数量

    @Override
    public Map<String, Object> getDashboardData(Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("todayCount", diaryMapper.countToday(userId));
        result.put("totalCount", diaryMapper.countTotal(userId));
        result.put("topSentiment", diaryMapper.findLatestSentiment(userId));
        return result;
    }
    @Override
    public List<MoodCalendarVO> getMoodCalendar(Long userId, int year, int month) {
        return bizMoodDiaryMapper.selectMoodCalendarByMonth(userId, year, month);
    }


}
