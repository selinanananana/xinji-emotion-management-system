package com.ruoyi.emotion.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.emotion.domain.StressTrend;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.emotion.domain.BizStressSurvey;
import com.ruoyi.emotion.service.IBizStressSurveyService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 压力自测Controller
 * 
 * @author lxt
 * @date 2025-11-26
 */
@RestController
@RequestMapping("/stress_survey/survey")
public class BizStressSurveyController extends BaseController
{
    @Autowired
    private IBizStressSurveyService bizStressSurveyService;

    /**
     * 查询压力自测列表
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizStressSurvey bizStressSurvey)
    {
        startPage();
        List<BizStressSurvey> list = bizStressSurveyService.selectBizStressSurveyList(bizStressSurvey);
        return getDataTable(list);
    }

    /**
     * 导出压力自测列表
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:export')")
    @Log(title = "压力自测", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizStressSurvey bizStressSurvey)
    {
        List<BizStressSurvey> list = bizStressSurveyService.selectBizStressSurveyList(bizStressSurvey);
        ExcelUtil<BizStressSurvey> util = new ExcelUtil<BizStressSurvey>(BizStressSurvey.class);
        util.exportExcel(response, list, "压力自测数据");
    }

    /**
     * 获取压力自测详细信息
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(bizStressSurveyService.selectBizStressSurveyById(id));
    }

    /**
     * 新增压力自测
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:add')")
    @Log(title = "压力自测", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizStressSurvey bizStressSurvey)
    {
        return toAjax(bizStressSurveyService.insertBizStressSurvey(bizStressSurvey));
    }

    /**
     * 修改压力自测
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:edit')")
    @Log(title = "压力自测", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizStressSurvey bizStressSurvey)
    {
        return toAjax(bizStressSurveyService.updateBizStressSurvey(bizStressSurvey));
    }

    /**
     * 删除压力自测
     */
    @PreAuthorize("@ss.hasPermi('stress_survey:survey:remove')")
    @Log(title = "压力自测", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(bizStressSurveyService.deleteBizStressSurveyByIds(ids));
    }
    /**
     * 压力趋势（day/week/year）
     */
    @GetMapping("/trend")
    public AjaxResult trend(Long userId, String type) {

        List<StressTrend> list;

        if ("day".equals(type)) {
            list = bizStressSurveyService.selectTrendByDay(userId);

        } else if ("week".equals(type)) {
            list = bizStressSurveyService.selectTrendByWeek(userId);

        } else if ("year".equals(type)) {
            list = bizStressSurveyService.selectTrendByYear(userId);

        } else {
            return AjaxResult.error("type 参数必须为 day/week/year");
        }

        return AjaxResult.success(list);
    }
}
