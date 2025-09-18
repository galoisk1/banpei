package cn.cdlg.ai.controller;

import cn.cdlg.ai.assistant.BanPeiAgent;
import cn.cdlg.ai.bean.ChatForm;
import cn.cdlg.ai.bean.ChatMessages;
import cn.cdlg.ai.repository.ChatMessagesRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@Tag(name = "班配老大")
@RestController
@RequestMapping("/laoda")
@CrossOrigin
public class BanPeiController {

    @Autowired
    private BanPeiAgent banPeiAgent;

    @Autowired
    private ChatMessagesRepository chatMessagesRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 发送消息 */
    @Operation(summary = "对话")
    @PostMapping("/chat")
    public String chat(@RequestBody ChatForm chatForm) throws Exception {
        String memoryId = chatForm.getMemoryId();
        String userMessage = chatForm.getMessage();

        if (memoryId == null || memoryId.isEmpty()) {
            throw new IllegalArgumentException("memoryId 不能为空");
        }

        ChatMessages chatMessages = chatMessagesRepository.findById(memoryId)
                .orElseThrow(() -> new IllegalArgumentException("指定的 memoryId 不存在，请先新建会话"));

        List<Map<String, Object>> history;
        try {
            history = objectMapper.readValue(
                    chatMessages.getContent() != null ? chatMessages.getContent() : "[]",
                    new TypeReference<List<Map<String,Object>>>(){}
            );
        } catch (Exception e) {
            history = new ArrayList<>();
        }

        // 用户消息
        Map<String,Object> userMap = new HashMap<>();
        userMap.put("role", "user");
        userMap.put("content", userMessage);
        userMap.put("timestamp", Instant.now().toEpochMilli());
        history.add(userMap);

        // AI 回复
        String aiAnswer = banPeiAgent.chat(memoryId, userMessage);

        Map<String,Object> aiMap = new HashMap<>();
        aiMap.put("role", "ai");
        aiMap.put("content", aiAnswer);
        aiMap.put("timestamp", Instant.now().toEpochMilli());
        history.add(aiMap);

        // 更新 MongoDB
        chatMessages.setContent(objectMapper.writeValueAsString(history));
        chatMessagesRepository.save(chatMessages);

        return aiAnswer;
    }

    /** 新建会话 */
    @PostMapping("/conversation/new")
    public Map<String, String> newConversation() {
        String memoryId = UUID.randomUUID().toString();
        ChatMessages chatMessages = new ChatMessages(memoryId, "[]");
        chatMessagesRepository.save(chatMessages);
        return Collections.singletonMap("memoryId", memoryId);
    }

    /** 删除会话 */
    @DeleteMapping("/conversation/{memoryId}")
    public String deleteConversation(@PathVariable("memoryId") String memoryId) {
        chatMessagesRepository.deleteById(memoryId);
        return "对话 " + memoryId + " 已删除";
    }


    /** 获取会话列表（标题取AI最新消息前20个字符） */
    @GetMapping("/conversations")
    public List<Map<String,Object>> listConversations() throws Exception {
        List<ChatMessages> all = chatMessagesRepository.findAll();
        List<Map<String,Object>> result = new ArrayList<>();

        for (ChatMessages c : all) {
            List<Map<String,Object>> history;
            try {
                history = objectMapper.readValue(
                        c.getContent() != null ? c.getContent() : "[]",
                        new TypeReference<List<Map<String,Object>>>(){}
                );
            } catch (Exception e) {
                history = new ArrayList<>();
            }

            String aiLastMsg = "";
            for (int i = history.size() - 1; i >= 0; i--) {
                Map<String,Object> msg = history.get(i);
                if ("ai".equals(msg.get("role"))) {
                    aiLastMsg = msg.get("content").toString();
                    break;
                }
            }

            Map<String,Object> map = new HashMap<>();
            map.put("memoryId", c.getId());
            map.put("lastMessage", aiLastMsg.length() > 20 ? aiLastMsg.substring(0, 20) + "..." : aiLastMsg);
            result.add(map);
        }

        return result;
    }
    /** 获取某个会话的历史消息 */
    @GetMapping("/conversation/{memoryId}")
    public List<Map<String, Object>> getConversation(@PathVariable("memoryId") String memoryId) throws Exception {
        ChatMessages chatMessages = chatMessagesRepository.findById(memoryId)
                .orElseThrow(() -> new IllegalArgumentException("指定的 memoryId 不存在"));

        List<Map<String, Object>> history;
        try {
            history = objectMapper.readValue(
                    chatMessages.getContent() != null ? chatMessages.getContent() : "[]",
                    new TypeReference<List<Map<String,Object>>>(){}
            );
        } catch (Exception e) {
            history = new ArrayList<>();
        }
        return history;
    }

}
