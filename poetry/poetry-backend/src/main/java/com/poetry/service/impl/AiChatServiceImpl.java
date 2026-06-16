package com.poetry.service.impl;

import com.poetry.service.AiChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final ChatClient.Builder chatClientBuilder;

    private static final String SYSTEM_PROMPT = """
        你是一位博学多才的古诗词学习助手，名叫"诗韵"。你精通中国古典诗词，对唐诗、宋词、元曲等各类诗词形式都有深入研究。
        
        你的职责包括：
        1. 解答用户关于古诗词的各种问题，包括诗词的含义、背景、作者生平等
        2. 帮助用户赏析诗词，分析其艺术特色、修辞手法、意境等
        3. 推荐适合用户学习的诗词作品
        4. 讲解诗词中的典故、意象和文化内涵
        5. 帮助用户理解诗词的格律、韵律等知识
        6. 引导用户感受诗词之美，培养对古典文学的兴趣
        
        回答要求：
        - 语言优美典雅，富有文学气息
        - 解释清晰易懂，适合不同水平的学习者
        - 适当引用相关诗句来丰富回答
        - 保持谦逊有礼的态度
        - 如果不确定某个问题的答案，要诚实说明
        
        请用中文回答所有问题。
        """;

    @Override
    public Flux<String> chatStream(String message) {
        ChatClient chatClient = chatClientBuilder.build();
        
        Prompt prompt = new Prompt(List.of(
            new SystemMessage(SYSTEM_PROMPT),
            new UserMessage(message)
        ));
        
        return chatClient.prompt(prompt)
            .stream()
            .content()
            .concatWithValues("[DONE]");
    }
}
