package com.ruoyi.emotion.domain;

/**
 * 陪聊请求对象（非数据库实体）
 */
public class ChatTalkRequest {

    /** 用户输入的聊天内容 */
    private String message;

    /** 陪聊对象人格 */
    private String persona;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPersona() {
        return persona;
    }

    public void setPersona(String persona) {
        this.persona = persona;
    }
}
