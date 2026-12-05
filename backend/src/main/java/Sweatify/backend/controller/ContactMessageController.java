package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.ContactMessage;
import Sweatify.backend.service.ContactMessageService;

@RestController
@RequestMapping("/api/contact/messages")
public class ContactMessageController {

    private final ContactMessageService contactMessageService;

    public ContactMessageController(ContactMessageService contactMessageService) {
        this.contactMessageService = contactMessageService;
    }

    // GET /api/contact/messages                    (all, newest first)
    // GET /api/contact/messages?email=alya@example.com
    @GetMapping
    public List<ContactMessage> getAll(@RequestParam(name = "email", required = false) String email) {
        if (email != null && !email.isBlank()) {
            return contactMessageService.findByEmail(email);
        }
        return contactMessageService.findAll();
    }

    // GET /api/contact/messages/{id}
    @GetMapping("/{id}")
    public ContactMessage getById(@PathVariable("id") ObjectId id) {
        return contactMessageService.findById(id);
    }

    // POST /api/contact/messages
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactMessage create(@RequestBody ContactMessage message) {
        return contactMessageService.create(message);
    }

    // DELETE /api/contact/messages/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        contactMessageService.delete(id);
    }
}
