package com.ruoyi.emotion.controller;

import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.emotion.Ai.TestSentiment;
import com.ruoyi.emotion.domain.MoodDistribution;
import com.ruoyi.emotion.domain.MoodTrend;
import com.sun.javafx.collections.MappingChange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.emotion.domain.BizMoodDiary;
import com.ruoyi.emotion.service.IBizMoodDiaryService;

/**
 * 新增日记Controller（含AI情绪分析，使用RestTemplate）
 *
 * @author ruoyi
 * @date 2025-11-27
 */
@RestController
@RequestMapping("/mood_diary/diary")
public class BizMoodDiaryController extends BaseController {

    @Autowired
    private IBizMoodDiaryService bizMoodDiaryService;

    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        restTemplate = new RestTemplate();
    }

    /** 查询新增日记列表 */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizMoodDiary bizMoodDiary) {
        startPage();
        List<BizMoodDiary> list = bizMoodDiaryService.selectBizMoodDiaryList(bizMoodDiary);
        return getDataTable(list);
    }

    /** 导出新增日记列表 */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:export')")
    @Log(title = "新增日记", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizMoodDiary bizMoodDiary) {
        List<BizMoodDiary> list = bizMoodDiaryService.selectBizMoodDiaryList(bizMoodDiary);
        ExcelUtil<BizMoodDiary> util = new ExcelUtil<>(BizMoodDiary.class);
        util.exportExcel(response, list, "新增日记数据");
    }

    /** 获取新增日记详细信息 */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(bizMoodDiaryService.selectBizMoodDiaryById(id));
    }

    /** 新增新增日记（异步AI情绪分析） */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:add')")
    @Log(title = "新增日记", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizMoodDiary bizMoodDiary) {
        // 自动写入当前用户ID
        bizMoodDiary.setUserId(SecurityUtils.getUserId());

        // 先写入数据库
        int rows = bizMoodDiaryService.insertBizMoodDiary(bizMoodDiary);

        // 异步 AI 处理 + DB 更新
        TestSentiment.testSentimentAsync(bizMoodDiary)
                .thenAccept(updatedDiary -> {
                    System.out.println("AI分析完成，准备更新数据库：" + updatedDiary.getAiReply());
                    bizMoodDiaryService.updateBizMoodDiary(updatedDiary);
                });

        // 不等待 AI，直接返回结果
        return toAjax(rows);
    }


    @GetMapping("/countTags")
    public AjaxResult countTags() {
        return success(bizMoodDiaryService.countTags());
    }

    /** 修改新增日记 */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:edit')")
    @Log(title = "新增日记", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizMoodDiary bizMoodDiary) {
        return toAjax(bizMoodDiaryService.updateBizMoodDiary(bizMoodDiary));
    }

    /** 删除新增日记 */
    @PreAuthorize("@ss.hasPermi('mood_diary:diary:remove')")
    @Log(title = "新增日记", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(bizMoodDiaryService.deleteBizMoodDiaryByIds(ids));
    }

    /** 使用RestTemplate发送POST请求 */
    private Map<String, Object> postJson(String url, Map<String, String> param) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(param, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        return response.getBody();
    }
    /** 获取情绪趋势统计 */
    @GetMapping("/trend")
    public AjaxResult moodTrend(@RequestParam(value = "userId", required = false) Long userId,
                                @RequestParam(value = "type", defaultValue = "day") String type) {
        // userId 可选，如果不传则统计所有用户
        List<MoodTrend> trendData = bizMoodDiaryService.getMoodTrend(userId, type);
        return AjaxResult.success(trendData);
    }

    /** 获取情绪占比统计 */
    @GetMapping("/distribution")
    public AjaxResult moodDistribution(@RequestParam(value = "userId", required = false) Long userId) {
        List<MoodDistribution> distribution = bizMoodDiaryService.getMoodDistribution(userId);
        return AjaxResult.success(distribution);
    }
    @GetMapping("/dashboard")
    public AjaxResult getDashboard(@RequestParam Long userId) {
        return AjaxResult.success(bizMoodDiaryService.getDashboardData(userId));
    }
    @GetMapping("/calendar")
    public AjaxResult getMoodCalendar(
            @RequestParam Long userId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return AjaxResult.success(
                bizMoodDiaryService.getMoodCalendar(userId, year, month)
        );
    }

}
