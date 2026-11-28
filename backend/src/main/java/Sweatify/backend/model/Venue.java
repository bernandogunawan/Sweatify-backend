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

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "venues")
public class Venue {

    @Id
    private ObjectId id;

    private String name;
    private String address;
    private String city;
    private String description;
    private String contactPhone;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}
