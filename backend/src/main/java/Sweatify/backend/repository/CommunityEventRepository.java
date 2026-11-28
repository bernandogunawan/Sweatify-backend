package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.CommunityEvent;
import Sweatify.backend.model.enums.CommunityEventStatus;

public interface CommunityEventRepository extends MongoRepository<CommunityEvent, ObjectId> {
    List<CommunityEvent> findByCommunityIdOrderByStartAtAsc(ObjectId communityId);
    List<CommunityEvent> findByCommunityIdAndStatusOrderByStartAtAsc(ObjectId communityId,
                                                                    CommunityEventStatus status);
}
