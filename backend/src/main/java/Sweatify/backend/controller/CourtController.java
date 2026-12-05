package Sweatify.backend.controller;

import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.Court;
import Sweatify.backend.model.enums.CourtAvailability;
import Sweatify.backend.service.BookingService;
import Sweatify.backend.service.CourtService;

@RestController
@RequestMapping("/api/courts")
public class CourtController {

    private final CourtService courtService;
    private final BookingService bookingService;

    public CourtController(CourtService courtService, BookingService bookingService) {
        this.courtService = courtService;
        this.bookingService = bookingService;
    }

    // GET /api/courts                                  (all)
    // GET /api/courts?sport=Badminton                  (sport name or sport id)
    // GET /api/courts?venueId=...&availability=AVAILABLE
    // Any combination of the three filters works.
    @GetMapping
    public List<Court> search(@RequestParam(name = "venueId", required = false) ObjectId venueId,
                              @RequestParam(name = "sport", required = false) String sport,
                              @RequestParam(name = "availability", required = false) CourtAvailability availability) {
        return courtService.search(venueId, sport, availability);
    }

    // GET /api/courts/search?name=court a
    @GetMapping("/search")
    public List<Court> searchByName(@RequestParam(name = "name", required = false) String name) {
        return courtService.searchByName(name);
    }

    // GET /api/courts/{id}
    @GetMapping("/{id}")
    public Court getById(@PathVariable("id") ObjectId id) {
        return courtService.findById(id);
    }

    // GET /api/courts/{id}/availability?date=2026-12-05   (taken time slots for the time picker)
    @GetMapping("/{id}/availability")
    public Map<String, Object> getAvailability(@PathVariable("id") ObjectId id,
                                               @RequestParam("date") String date) {
        return bookingService.availability(id, date);
    }

    // POST /api/courts
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Court create(@RequestBody Court court) {
        return courtService.create(court);
    }

    // PUT /api/courts/{id}
    @PutMapping("/{id}")
    public Court update(@PathVariable("id") ObjectId id, @RequestBody Court court) {
        return courtService.update(id, court);
    }

    // DELETE /api/courts/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        courtService.delete(id);
    }
}
