package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import Sweatify.backend.model.enums.CourtAvailability;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "uq_court_venue_name", def = "{'venueId': 1, 'name': 1}", unique = true)
@Document(collection = "courts")
public class Court {

    @Id
    private ObjectId id;

    private ObjectId venueId;
    private ObjectId sportId;
    private String name;
    private String description;
    private String imageUrl;

    @org.springframework.data.mongodb.core.mapping.Field(targetType = org.springframework.data.mongodb.core.mapping.FieldType.DECIMAL128)
    private java.math.BigDecimal hourlyRate;

    private Sweatify.backend.model.enums.CourtAvailability availability;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}