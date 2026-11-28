package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.CommunityMember;

public interface CommunityMemberRepository extends MongoRepository<CommunityMember, ObjectId> {
    boolean existsByCommunityIdAndUserId(ObjectId communityId, ObjectId userId);
    List<CommunityMember> findByCommunityIdOrderByJoinedAtAsc(ObjectId communityId);
    List<CommunityMember> findByUserId(ObjectId userId);
}
