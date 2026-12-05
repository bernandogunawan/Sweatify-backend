package Sweatify.backend.service;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.OAuthAccount;
import Sweatify.backend.model.enums.OAuthProvider;
import Sweatify.backend.repository.OAuthAccountRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class OAuthAccountService {

    private final OAuthAccountRepository oAuthAccountRepository;
    private final UserRepository userRepository;

    public OAuthAccountService(OAuthAccountRepository oAuthAccountRepository, UserRepository userRepository) {
        this.oAuthAccountRepository = oAuthAccountRepository;
        this.userRepository = userRepository;
    }

    public OAuthAccount findById(ObjectId id) {
        return oAuthAccountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "OAuth account not found: " + id));
    }

    public List<OAuthAccount> findByUserId(ObjectId userId) {
        return oAuthAccountRepository.findByUserId(userId);
    }

    public OAuthAccount findByProviderAndProviderUserId(OAuthProvider provider, String providerUserId) {
        return oAuthAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "OAuth account not found for " + provider + " user " + providerUserId));
    }

    public OAuthAccount create(OAuthAccount account) {
        if (account.getUserId() == null || account.getProvider() == null
                || account.getProviderUserId() == null || account.getProviderUserId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "userId, provider and providerUserId are required");
        }
        if (!userRepository.existsById(account.getUserId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + account.getUserId());
        }
        if (oAuthAccountRepository.existsByProviderAndProviderUserId(account.getProvider(),
                account.getProviderUserId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This OAuth account is already linked");
        }
        account.setId(null);
        account.setCreatedAt(null);
        try {
            return oAuthAccountRepository.save(account);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This OAuth account is already linked");
        }
    }

    public void delete(ObjectId id) {
        OAuthAccount existing = findById(id);
        oAuthAccountRepository.delete(existing);
    }
}
