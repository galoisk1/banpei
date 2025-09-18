package cn.cdlg.ai.bean;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "chat_messages")
public class ChatMessages {

    @Id
    private String id;          // String 类型 ID，对应 memoryId
    private String content;     // JSON 字符串，存储历史消息列表

    public ChatMessages() {}

    public ChatMessages(String id, String content) {
        this.id = id;
        this.content = content;
    }

    // --- getter & setter ---
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
