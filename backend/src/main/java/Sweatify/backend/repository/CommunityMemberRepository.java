
package Sweatify.backend.repository;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import Sweatify.backend.model.CommunityMember;
import Sweatify.backend.model.enums.MemberRole;

public interface CommunityMemberRepository
        extends MongoRepository<CommunityMember, ObjectId> {

    boolean existsByCommunityIdAndUserId(
            ObjectId communityId,
            ObjectId userId
    );

    List<CommunityMember> findByCommunityIdOrderByJoinedAtAsc(
            ObjectId communityId
    );

    List<CommunityMember> findByUserId(ObjectId userId);

    List<CommunityMember> findByRole(MemberRole role);

    long countByRole(MemberRole role);

    // Count all members belonging to a particular community.
    long countByCommunityId(ObjectId communityId);
}
