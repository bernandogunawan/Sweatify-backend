package Sweatify.backend.repository;

import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.OAuthAccount;
import Sweatify.backend.model.enums.OAuthProvider;

public interface OAuthAccountRepository extends MongoRepository<OAuthAccount, ObjectId> {
    Optional<OAuthAccount> findByProviderAndProviderUserId(OAuthProvider provider, String providerUserId);
    List<OAuthAccount> findByUserId(ObjectId userId);
    boolean existsByProviderAndProviderUserId(OAuthProvider provider, String providerUserId);
}
