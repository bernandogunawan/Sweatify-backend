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
import Sweatify.backend.model.enums.BookingStatus;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "ix_booking_court_date_status", def = "{'courtId': 1, 'bookingDate': 1, 'status': 1}")
@Document(collection = "bookings")
public class Booking {

    @Id
    private ObjectId id;

    private ObjectId userId;
    private ObjectId courtId;

    // ISO date string: yyyy-MM-dd. Example: 2026-12-05.
    private String bookingDate;

    // 24-hour local time strings: HH:mm. Example: 09:30.
    private String startTime;
    private String endTime;
    private Integer durationMinutes;

    @org.springframework.data.mongodb.core.mapping.Field(targetType = org.springframework.data.mongodb.core.mapping.FieldType.DECIMAL128)
    private java.math.BigDecimal totalPrice;

    private Sweatify.backend.model.enums.BookingStatus status;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}

