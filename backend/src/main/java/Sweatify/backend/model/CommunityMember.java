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
import Sweatify.backend.model.enums.MemberRole;

@Getter
@Setter
@NoArgsConstructor
@CompoundIndex(name = "uq_community_member", def = "{'communityId': 1, 'userId': 1}", unique = true)
@Document(collection = "communityMembers")
public class CommunityMember {

    @Id
    private ObjectId id;

    private ObjectId communityId;
    private ObjectId userId;
    private Sweatify.backend.model.enums.MemberRole role;
    private Instant agreementAt;

    @org.springframework.data.annotation.CreatedDate
    private Instant joinedAt;

}

