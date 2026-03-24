package com.ruoyi.emotion.service.impl;

import com.ruoyi.emotion.domain.ChatMemory;
import com.ruoyi.emotion.service.IAiChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements IAiChatService {

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.api.key}")
    private String apiKey;

    @Override
    public String talk(String persona, String message, List<ChatMemory> memories) {
        // 1️⃣ 构建 Prompt
        String prompt = buildPrompt(persona, message, memories);

        // 2️⃣ 设置 RestTemplate 并加上超时
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);  // 连接超时 5 秒
        factory.setReadTimeout(30000);    // 读取超时 30 秒
        RestTemplate restTemplate = new RestTemplate(factory);

        // 3️⃣ 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 4️⃣ 构建消息内容
        Map<String, Object> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", "你是一名温柔的情绪陪伴师");

        Map<String, Object> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(systemMsg);
        messages.add(userMsg);

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", "THUDM/GLM-4-9B-0414");
        payload.put("temperature", 0.7);
        payload.put("max_tokens", 512);
        payload.put("messages", messages);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        // 5️⃣ 调用 AI 接口
        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(apiUrl, request, Map.class);

            Map body = response.getBody();
            if (body != null && body.get("choices") instanceof List) {
                List choices = (List) body.get("choices");
                if (!choices.isEmpty()) {
                    Map choice = (Map) choices.get(0);
                    Map msg = (Map) choice.get("message");
                    if (msg != null && msg.get("content") != null) {
                        return msg.get("content").toString();
                    }
                }
            }

            // ⚠️ AI 返回异常结构 → 兜底
            return fallbackReply(persona, message);

        } catch (Exception e) {
            e.printStackTrace();
            // ⚠️ 超时 / 限流 / 网络问题 → 兜底
            return fallbackReply(persona, message);
        }

    }

    // Java 8 兼容的 Prompt 构建
    private String buildPrompt(String persona, String message, List<ChatMemory> memories) {
        String personaDesc;
        switch (persona) {
            case "gentle": personaDesc = "温柔、共情、安抚型"; break;
            case "rational": personaDesc = "理性、冷静、分析型"; break;
            case "friend": personaDesc = "像朋友一样轻松真诚"; break;
            default: personaDesc = "温和陪伴型";
        }

        String memoryText = memories.stream()
                .limit(3)
                .map(m -> "- " + m.getContent())
                .collect(Collectors.joining("\n"));

        return "你是一名情绪陪伴型聊天对象，性格是：" + personaDesc + "。\n\n"
                + "你长期陪伴同一位用户，并且记得他们之前的重要事情。\n\n"
                + "【你记住的关于TA的事】\n" + memoryText + "\n\n"
                + "【当前TA对你说的话】\n" + message + "\n\n"
                + "请你像真实的朋友一样回应，语气自然、有共情。";
    }
    private String detectMood(String text) {
        if (text.contains("难过") || text.contains("不开心") || text.contains("伤心")) {
            return "sad";
        }
        if (text.contains("累") || text.contains("好烦") || text.contains("压力")) {
            return "tired";
        }
        if (text.contains("开心") || text.contains("高兴")) {
            return "happy";
        }
        return "neutral";
    }
    private String fallbackReply(String persona, String message) {

        String mood = detectMood(message);

        if ("gentle".equals(persona)) {
            switch (mood) {
                case "sad":
                    return "听到你这么说，我能感觉到你真的不太好受。没关系的，你不用一个人扛着。🌱";
                case "tired":
                    return "你已经很努力了，累是很正常的。要不要先慢下来一点？";
                case "happy":
                    return "能感受到你现在的轻松，这样的时刻真的很珍贵呢 😊";
                default:
                    return "我在呢，你可以慢慢说，不着急。";
            }
        }

        if ("rational".equals(persona)) {
            switch (mood) {
                case "sad":
                    return "情绪低落通常是压力或期待落差造成的，我们可以一起理一理原因。";
                case "tired":
                    return "长期疲惫往往说明节奏需要调整，先确认你最近的负担来源。";
                default:
                    return "你可以把事情拆开说，我们一步一步来分析。";
            }
        }

        // friend / 默认
        switch (mood) {
            case "sad":
                return "唉，听着就很难受了。我陪你，慢慢说吧。";
            case "tired":
                return "这状态我懂，真的很累的时候连说话都费劲。";
            default:
                return "我在，想聊啥都行。";
        }
    }

}
