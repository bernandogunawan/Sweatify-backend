package Sweatify.backend.service;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.ContactMessage;
import Sweatify.backend.repository.ContactMessageRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class ContactMessageService {

    private final ContactMessageRepository contactMessageRepository;
    private final UserRepository userRepository;

    public ContactMessageService(ContactMessageRepository contactMessageRepository, UserRepository userRepository) {
        this.contactMessageRepository = contactMessageRepository;
        this.userRepository = userRepository;
    }

    /** All messages, newest first. */
    public List<ContactMessage> findAll() {
        return contactMessageRepository.findAllByOrderByCreatedAtDesc();
    }

    /** Messages sent from one email address, newest first. */
    public List<ContactMessage> findByEmail(String email) {
        return contactMessageRepository.findByEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    public ContactMessage findById(ObjectId id) {
        return contactMessageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact message not found: " + id));
    }

    public ContactMessage create(ContactMessage message) {
        if (isBlank(message.getFullName()) || isBlank(message.getEmail()) || isBlank(message.getMessage())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName, email and message are required");
        }
        // userId is optional (a visitor without an account can also send a message).
        if (message.getUserId() != null && !userRepository.existsById(message.getUserId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + message.getUserId());
        }
        message.setId(null);
        message.setCreatedAt(null);
        return contactMessageRepository.save(message);
    }

    public void delete(ObjectId id) {
        ContactMessage existing = findById(id);
        contactMessageRepository.delete(existing);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
