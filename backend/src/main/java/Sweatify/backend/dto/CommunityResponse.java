
package Sweatify.backend.dto;

import java.time.Instant;

import org.bson.types.ObjectId;

import Sweatify.backend.model.enums.SkillLevel;
import Sweatify.backend.model.enums.ScheduleTag;

public record CommunityResponse(
        ObjectId id,
        ObjectId sportId,
        ObjectId creatorId,
        String name,
        String city,
        SkillLevel skillLevel,
        ScheduleTag scheduleTag,
        String description,
        String iconUrl,
        long memberCount,
        boolean isMember,
        Instant createdAt,
        Instant updatedAt
) {
}
