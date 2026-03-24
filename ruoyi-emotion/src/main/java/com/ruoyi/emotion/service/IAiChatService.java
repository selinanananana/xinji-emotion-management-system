package com.ruoyi.emotion.service;

import com.ruoyi.emotion.domain.ChatMemory;

import java.util.List;

public interface IAiChatService {

    /**
     * 根据 persona、用户输入和历史记忆生成 AI 回复
     */
    String talk(String persona, String message, List<ChatMemory> memories);
}
