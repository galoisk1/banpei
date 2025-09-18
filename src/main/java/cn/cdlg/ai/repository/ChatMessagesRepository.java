package cn.cdlg.ai.repository;

import cn.cdlg.ai.bean.ChatMessages;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessagesRepository extends MongoRepository<ChatMessages, String> {
    // 由于 MongoRepository 已经提供 findById, findAll, save, deleteById 等方法，
    // 我们不需要额外写 findAllByOrderByMessageIdDesc
}
