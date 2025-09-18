package cn.cdlg.ai.store;

import cn.cdlg.ai.bean.ChatMessages;
import cn.cdlg.ai.repository.ChatMessagesRepository;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Component
public class MongoChatMemoryStore implements ChatMemoryStore {

    @Autowired
    private ChatMessagesRepository chatMessagesRepository;

    /**
     * 获取指定 memoryId 的聊天记录
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        return chatMessagesRepository.findById(memoryId.toString())
                .map(chatMessages -> {
                    try {
                        // 用官方工具反序列化（支持 type 字段）
                        return ChatMessageDeserializer.messagesFromJson(chatMessages.getContent());
                    } catch (Exception e) {
                        return new LinkedList<ChatMessage>();
                    }
                })
                .orElse(new LinkedList<>());
    }

    /**
     * 更新或新增指定 memoryId 的聊天记录
     */
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String json = ChatMessageSerializer.messagesToJson(messages);

        ChatMessages chatMessages = new ChatMessages();
        chatMessages.setId(memoryId.toString()); // 使用 _id 对应 memoryId
        chatMessages.setContent(json);

        chatMessagesRepository.save(chatMessages); // save 会自动新增或更新
    }

    /**
     * 删除指定 memoryId 的聊天记录
     */
    @Override
    public void deleteMessages(Object memoryId) {
        chatMessagesRepository.deleteById(memoryId.toString());
    }
}
