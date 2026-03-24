package com.ruoyi.emotion.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.emotion.domain.ChatMemory;
import com.ruoyi.emotion.domain.ChatTalkRequest;
import com.ruoyi.emotion.service.IAiChatService;
import com.ruoyi.emotion.service.IChatMemoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/emotion/chat")
public class ChatController extends BaseController {

    @Resource
    private IChatMemoryService chatMemoryService;
    @Resource
    private IAiChatService aiChatService;

    /**
     * 陪聊接口
     */
    @PostMapping("/talk")
    public AjaxResult talk(@RequestBody ChatTalkRequest req) {

        Long userId = SecurityUtils.getUserId();
        String persona = req.getPersona();
        String message = req.getMessage();

        // 1️⃣ 读取历史聊天（给 AI 用）
        // 这里先不区分 emotion / user / assistant，毕业设计阶段允许
        List<ChatMemory> memories =
                chatMemoryService.getChatMemory(userId, persona);

        // 2️⃣ 调用 AI 服务生成回复
        String reply = aiChatService.talk(persona, message, memories);

        // 3️⃣ 存用户消息（关键修改点）
        ChatMemory userMsg = new ChatMemory();
        userMsg.setUserId(userId);
        userMsg.setPersona(persona);
        userMsg.setMemoryType("user");   // ⭐ 不再是 emotion
        userMsg.setContent(message);
        userMsg.setImportance(3L);
        chatMemoryService.saveChatMemory(userMsg);

        // 4️⃣ 存 AI 回复（新增的关键一步）
        ChatMemory aiMsg = new ChatMemory();
        aiMsg.setUserId(userId);
        aiMsg.setPersona(persona);
        aiMsg.setMemoryType("assistant"); // ⭐ 新增
        aiMsg.setContent(reply);
        aiMsg.setImportance(3L);
        chatMemoryService.saveChatMemory(aiMsg);

        // 5️⃣ 返回给前端
        return AjaxResult.success("msg", reply);
    }
    /**
     * 聊天历史分页查询
     */
    @GetMapping("/history")
    public TableDataInfo history(String persona) {

        Long userId = SecurityUtils.getUserId();

        // ⚠️ 关键：开启分页（RuoYi 标准）
        startPage();

        List<ChatMemory> list =
                chatMemoryService.selectChatHistory(userId, persona);

        return getDataTable(list);
    }



    /**
     * 简单回复生成（后面可替换为 AI）
     */
    private String buildReply(String message, String persona, List<ChatMemory> memories) {

        switch (persona) {
            case "gentle":
                return "我听到你说「" + message + "」，你已经很努力了，我在你身边 🌱";

            case "rational":
                return "我们一起理一理刚才你说的事情：「" + message + "」，你想解决的是哪一部分？";

            case "friend":
                return "我懂你！「" + message + "」这种情况真的很让人难受，来，慢慢说。";

            default:
                return "我在听，你可以继续说。";
        }
    }
}
