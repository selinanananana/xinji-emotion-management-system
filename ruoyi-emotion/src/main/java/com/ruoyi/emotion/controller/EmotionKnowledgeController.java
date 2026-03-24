package com.ruoyi.emotion.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.ruoyi.emotion.domain.EmotionKnowledge;
import com.ruoyi.emotion.service.IEmotionKnowledgeService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 情绪知识Controller
 * 
 * @author ruoyi
 * @date 2025-12-14
 */
@RestController
@RequestMapping("/knowledge/knowledge")
public class EmotionKnowledgeController extends BaseController
{
    @Autowired
    private IEmotionKnowledgeService emotionKnowledgeService;

    /**
     * 查询情绪知识列表
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmotionKnowledge emotionKnowledge)
    {
        startPage();
        List<EmotionKnowledge> list = emotionKnowledgeService.selectEmotionKnowledgeList(emotionKnowledge);
        return getDataTable(list);
    }

    /**
     * 导出情绪知识列表
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:export')")
    @Log(title = "情绪知识", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmotionKnowledge emotionKnowledge)
    {
        List<EmotionKnowledge> list = emotionKnowledgeService.selectEmotionKnowledgeList(emotionKnowledge);
        ExcelUtil<EmotionKnowledge> util = new ExcelUtil<EmotionKnowledge>(EmotionKnowledge.class);
        util.exportExcel(response, list, "情绪知识数据");
    }

    /**
     * 获取情绪知识详细信息
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(emotionKnowledgeService.selectEmotionKnowledgeById(id));
    }

    /**
     * 新增情绪知识
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:add')")
    @Log(title = "情绪知识", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmotionKnowledge emotionKnowledge)
    {
        return toAjax(emotionKnowledgeService.insertEmotionKnowledge(emotionKnowledge));
    }

    /**
     * 修改情绪知识
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:edit')")
    @Log(title = "情绪知识", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmotionKnowledge emotionKnowledge)
    {
        return toAjax(emotionKnowledgeService.updateEmotionKnowledge(emotionKnowledge));
    }

    /**
     * 删除情绪知识
     */
    @PreAuthorize("@ss.hasPermi('knowledge:knowledge:remove')")
    @Log(title = "情绪知识", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(emotionKnowledgeService.deleteEmotionKnowledgeByIds(ids));
    }
}
