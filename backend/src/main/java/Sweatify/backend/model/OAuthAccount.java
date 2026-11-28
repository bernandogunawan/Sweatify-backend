package Sweatify.backend.model;

import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import Sweatify.backend.model.enums.OAuthProvider;
import org.springframework.data.mongodb.core.index.CompoundIndex;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "uq_oauth_provider_user", def = "{'provider': 1, 'providerUserId': 1}", unique = true)
@Document(collection = "oauthAccounts")
public class OAuthAccount {

    @Id
    private ObjectId id;

    private ObjectId userId;
    private Sweatify.backend.model.enums.OAuthProvider provider;
    private String providerUserId;
    private String email;

    @org.springframework.data.annotation.CreatedDate
    private Instant createdAt;

}
