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
import Sweatify.backend.model.enums.SkillLevel;
import Sweatify.backend.model.enums.ScheduleTag;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "ix_community_sport_city", def = "{'sportId': 1, 'city': 1}")
@Document(collection = "communities")
public class Community {

    @Id
    private ObjectId id;

    private ObjectId sportId;
    private ObjectId creatorId;
    private String name;
    private String city;
    private Sweatify.backend.model.enums.SkillLevel skillLevel;
    private Sweatify.backend.model.enums.ScheduleTag scheduleTag;
    private String description;
    private String iconUrl;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}

