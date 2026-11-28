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

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "uq_user_favorite_sport", def = "{'userId': 1, 'sportId': 1}", unique = true)
@Document(collection = "userFavoriteSports")
public class UserFavoriteSport {

    @Id
    private ObjectId id;

    private ObjectId userId;
    private ObjectId sportId;

    @org.springframework.data.annotation.CreatedDate
    private Instant addedAt;

}
