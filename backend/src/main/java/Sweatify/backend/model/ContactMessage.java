package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "contactMessages")
public class ContactMessage {

    @Id
    private ObjectId id;

    private ObjectId userId;
    private String fullName;
    private String email;
    private String subject;
    private String message;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

}

