package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import Sweatify.backend.model.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private ObjectId id;

    @Indexed(unique = true, sparse = true, name = "uq_users_player_code")
    private String playerCode;
    private String firstName;
    private String lastName;

    @org.springframework.data.mongodb.core.index.Indexed(unique = true, name = "uq_users_email")
    private String email;

    private String phone;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private String passwordHash;

    private String homeCity;
    private String tagline;
    private String aboutMe;
    private Sweatify.backend.model.enums.UserRole role;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

    @org.springframework.data.annotation.LastModifiedDate
    private Instant updatedAt;

}
