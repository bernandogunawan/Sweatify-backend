package Sweatify.backend.service;

import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.CommunityEvent;
import Sweatify.backend.model.EventAttendee;
import Sweatify.backend.model.enums.AttendeeStatus;
import Sweatify.backend.model.enums.CommunityEventStatus;
import Sweatify.backend.repository.CommunityEventRepository;
import Sweatify.backend.repository.EventAttendeeRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class EventAttendeeService {

    private final EventAttendeeRepository eventAttendeeRepository;
    private final CommunityEventRepository communityEventRepository;
    private final UserRepository userRepository;

    public EventAttendeeService(EventAttendeeRepository eventAttendeeRepository,
                                CommunityEventRepository communityEventRepository,
                                UserRepository userRepository) {
        this.eventAttendeeRepository = eventAttendeeRepository;
        this.communityEventRepository = communityEventRepository;
        this.userRepository = userRepository;
    }

    /** Attendees of an event, in the order they registered. */
    public List<EventAttendee> findByEventId(ObjectId eventId) {
        findEvent(eventId);
        return eventAttendeeRepository.findByEventIdOrderByRegisteredAtAsc(eventId);
    }

    /** Every event registration of one user. */
    public List<EventAttendee> findByUserId(ObjectId userId) {
        return eventAttendeeRepository.findByUserId(userId);
    }

    /** Registers a user for an event, or re-activates an earlier cancelled registration. */
    public EventAttendee register(ObjectId eventId, ObjectId userId) {
        CommunityEvent event = findEvent(eventId);
        if (event.getStatus() != CommunityEventStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is not open for registration");
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }

        if (eventAttendeeRepository.existsByEventIdAndUserId(eventId, userId)) {
            EventAttendee existing = findRegistration(eventId, userId).orElseThrow();
            if (existing.getStatus() != AttendeeStatus.CANCELLED) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already registered for this event");
            }
            // The unique index (eventId, userId) allows only one record, so reuse the cancelled one.
            checkCapacity(event);
            existing.setStatus(AttendeeStatus.REGISTERED);
            return eventAttendeeRepository.save(existing);
        }

        checkCapacity(event);
        EventAttendee attendee = new EventAttendee();
        attendee.setEventId(eventId);
        attendee.setUserId(userId);
        attendee.setStatus(AttendeeStatus.REGISTERED);
        try {
            return eventAttendeeRepository.save(attendee);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already registered for this event");
        }
    }

    public EventAttendee updateStatus(ObjectId eventId, ObjectId userId, AttendeeStatus newStatus) {
        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required");
        }
        EventAttendee attendee = findRegistration(eventId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User " + userId + " is not registered for event " + eventId));

        if (attendee.getStatus() == AttendeeStatus.CANCELLED && newStatus != AttendeeStatus.CANCELLED) {
            // Coming back from a cancellation takes a spot again, so the same rules as registering apply.
            CommunityEvent event = findEvent(eventId);
            if (event.getStatus() != CommunityEventStatus.OPEN) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is not open for registration");
            }
            checkCapacity(event);
        }
        attendee.setStatus(newStatus);
        return eventAttendeeRepository.save(attendee);
    }

    private CommunityEvent findEvent(ObjectId eventId) {
        return communityEventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + eventId));
    }

    private Optional<EventAttendee> findRegistration(ObjectId eventId, ObjectId userId) {
        return eventAttendeeRepository.findByEventIdOrderByRegisteredAtAsc(eventId).stream()
                .filter(a -> userId.equals(a.getUserId()))
                .findFirst();
    }

    private void checkCapacity(CommunityEvent event) {
        if (event.getCapacity() == null) {
            return; // no limit
        }
        long taken = eventAttendeeRepository.countByEventIdAndStatus(event.getId(), AttendeeStatus.REGISTERED)
                + eventAttendeeRepository.countByEventIdAndStatus(event.getId(), AttendeeStatus.ATTENDED);
        if (taken >= event.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is full");
        }
    }
}
