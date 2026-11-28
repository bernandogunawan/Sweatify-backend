package Sweatify.backend.repository;

import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.User;

public interface UserRepository extends MongoRepository<User, ObjectId> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<User> findByPlayerCode(String playerCode);
}
