package com.ruoyi.emotion.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.emotion.domain.ChatTalkRequest;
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
import com.ruoyi.emotion.domain.ChatMemory;
import com.ruoyi.emotion.service.IChatMemoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 私人陪伴师Controller
 * 
 * @author xintian
 * @date 2025-12-14
 */
@RestController
@RequestMapping("/chat/chat")
public class ChatMemoryController extends BaseController
{
    @Autowired
    private IChatMemoryService chatMemoryService;

    /**
     * 查询私人陪伴师列表
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:list')")
    @GetMapping("/list")
    public TableDataInfo list(ChatMemory chatMemory)
    {
        startPage();
        List<ChatMemory> list = chatMemoryService.selectChatMemoryList(chatMemory);
        return getDataTable(list);
    }

    /**
     * 导出私人陪伴师列表
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:export')")
    @Log(title = "私人陪伴师", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ChatMemory chatMemory)
    {
        List<ChatMemory> list = chatMemoryService.selectChatMemoryList(chatMemory);
        ExcelUtil<ChatMemory> util = new ExcelUtil<ChatMemory>(ChatMemory.class);
        util.exportExcel(response, list, "私人陪伴师数据");
    }

    /**
     * 获取私人陪伴师详细信息
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:query')")
    @GetMapping(value = "/{memoryId}")
    public AjaxResult getInfo(@PathVariable("memoryId") Long memoryId)
    {
        return success(chatMemoryService.selectChatMemoryByMemoryId(memoryId));
    }

    /**
     * 新增私人陪伴师
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:add')")
    @Log(title = "私人陪伴师", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ChatMemory chatMemory)
    {
        return toAjax(chatMemoryService.insertChatMemory(chatMemory));
    }

    /**
     * 修改私人陪伴师
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:edit')")
    @Log(title = "私人陪伴师", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ChatMemory chatMemory)
    {
        return toAjax(chatMemoryService.updateChatMemory(chatMemory));
    }

    /**
     * 删除私人陪伴师
     */
    @PreAuthorize("@ss.hasPermi('chat:chat:remove')")
    @Log(title = "私人陪伴师", businessType = BusinessType.DELETE)
	@DeleteMapping("/{memoryIds}")
    public AjaxResult remove(@PathVariable Long[] memoryIds)
    {
        return toAjax(chatMemoryService.deleteChatMemoryByMemoryIds(memoryIds));
    }
    @PostMapping("/talk")
    public AjaxResult talk(@RequestBody ChatTalkRequest req) {
        String reply = "我听到了你说的：「" + req.getMessage() + "」";
        return AjaxResult.success(reply);
    }

}
