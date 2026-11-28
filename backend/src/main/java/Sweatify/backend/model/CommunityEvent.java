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
import Sweatify.backend.model.enums.CommunityEventStatus;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "communityEvents")
public class CommunityEvent {

    @Id
    private ObjectId id;

    private ObjectId communityId;
    private ObjectId creatorId;
    private ObjectId courtId;
    private String locationText;
    private Instant startAt;
    private Instant endAt;
    private Integer capacity;

    @org.springframework.data.mongodb.core.mapping.Field(targetType = org.springframework.data.mongodb.core.mapping.FieldType.DECIMAL128)
    private java.math.BigDecimal fee;

    private Sweatify.backend.model.enums.CommunityEventStatus status;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}

