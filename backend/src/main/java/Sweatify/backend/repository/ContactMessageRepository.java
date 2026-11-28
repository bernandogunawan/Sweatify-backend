package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.ContactMessage;

public interface ContactMessageRepository extends MongoRepository<ContactMessage, ObjectId> {
    List<ContactMessage> findAllByOrderByCreatedAtDesc();
    List<ContactMessage> findByEmailIgnoreCaseOrderByCreatedAtDesc(String email);
}
