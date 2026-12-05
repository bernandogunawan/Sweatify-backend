package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.EventAttendee;
import Sweatify.backend.model.enums.AttendeeStatus;
import Sweatify.backend.service.EventAttendeeService;

@RestController
@RequestMapping("/api")
public class EventAttendeeController {

    private final EventAttendeeService eventAttendeeService;

    public EventAttendeeController(EventAttendeeService eventAttendeeService) {
        this.eventAttendeeService = eventAttendeeService;
    }

    // GET /api/events/{eventId}/attendees
    @GetMapping("/events/{eventId}/attendees")
    public List<EventAttendee> getAttendees(@PathVariable("eventId") ObjectId eventId) {
        return eventAttendeeService.findByEventId(eventId);
    }

    // GET /api/users/{userId}/event-registrations
    @GetMapping("/users/{userId}/event-registrations")
    public List<EventAttendee> getRegistrations(@PathVariable("userId") ObjectId userId) {
        return eventAttendeeService.findByUserId(userId);
    }

    // POST /api/events/{eventId}/attendees?userId=...
    @PostMapping("/events/{eventId}/attendees")
    @ResponseStatus(HttpStatus.CREATED)
    public EventAttendee register(@PathVariable("eventId") ObjectId eventId,
                                  @RequestParam("userId") ObjectId userId) {
        return eventAttendeeService.register(eventId, userId);
    }

    // PATCH /api/events/{eventId}/attendees/{userId}/status?status=CANCELLED
    @PatchMapping("/events/{eventId}/attendees/{userId}/status")
    public EventAttendee updateStatus(@PathVariable("eventId") ObjectId eventId,
                                      @PathVariable("userId") ObjectId userId,
                                      @RequestParam("status") AttendeeStatus status) {
        return eventAttendeeService.updateStatus(eventId, userId, status);
    }
}
