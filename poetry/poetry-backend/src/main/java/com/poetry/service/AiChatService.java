package com.poetry.service;

import reactor.core.publisher.Flux;

public interface AiChatService {
    
    /**
     * 流式对话
     * @param message 用户消息
     * @return 流式响应
     */
    Flux<String> chatStream(String message);
}
