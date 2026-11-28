package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import Sweatify.backend.model.enums.AttendeeStatus;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "uq_event_attendee", def = "{'eventId': 1, 'userId': 1}", unique = true)
@Document(collection = "eventAttendees")
public class EventAttendee {

    @Id
    private ObjectId id;

    private ObjectId eventId;
    private ObjectId userId;
    private Sweatify.backend.model.enums.AttendeeStatus status;

    @org.springframework.data.annotation.CreatedDate
    private Instant registeredAt;

}
