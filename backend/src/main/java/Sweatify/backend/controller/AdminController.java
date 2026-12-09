package Sweatify.backend.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.repository.BookingRepository;
import Sweatify.backend.repository.CommunityEventRepository;
import Sweatify.backend.repository.CommunityRepository;
import Sweatify.backend.repository.ContactMessageRepository;
import Sweatify.backend.repository.CourtRepository;
import Sweatify.backend.repository.UserRepository;
import Sweatify.backend.repository.VenueRepository;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final VenueRepository venueRepository;
    private final CommunityEventRepository communityEventRepository;
    private final ContactMessageRepository contactMessageRepository;

    public AdminController(UserRepository userRepository,
                           CommunityRepository communityRepository,
                           BookingRepository bookingRepository,
                           CourtRepository courtRepository,
                           VenueRepository venueRepository,
                           CommunityEventRepository communityEventRepository,
                           ContactMessageRepository contactMessageRepository) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
        this.venueRepository = venueRepository;
        this.communityEventRepository = communityEventRepository;
        this.contactMessageRepository = contactMessageRepository;
    }

    @GetMapping("/overview")
    public Map<String, Long> overview() {
        Map<String, Long> overview = new LinkedHashMap<>();
        overview.put("totalUsers", userRepository.count());
        overview.put("totalCommunities", communityRepository.count());
        overview.put("totalBookings", bookingRepository.count());
        overview.put("totalCourts", courtRepository.count());
        overview.put("totalVenues", venueRepository.count());
        overview.put("totalEvents", communityEventRepository.count());
        overview.put("totalContactMessages", contactMessageRepository.count());
        return overview;
    }
}
