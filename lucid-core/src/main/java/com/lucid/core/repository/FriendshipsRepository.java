package com.lucid.core.repository;

import java.util.List;
import java.util.Optional;

import com.lucid.core.entity.Friendships;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendshipsRepository extends JpaRepository<Friendships, Long> {

    List<Friendships> findByUserIdAndFriendshipStatus(String userId, Friendships.FriendshipStatus friendshipStatus);

    List<Friendships> findByFriendIdAndFriendshipStatus(String friendId, Friendships.FriendshipStatus friendshipStatus);

    boolean existsByUserIdAndFriendIdAndFriendshipStatus(String userId, String friendId,
            Friendships.FriendshipStatus friendshipStatus);

    Optional<Friendships> findByUserIdAndFriendIdAndFriendshipStatus(String userId, String friendId,
            Friendships.FriendshipStatus friendshipStatus);

    void deleteByUserIdAndFriendId(String userId, String friendId);

    @Query("""
            select case
                when f.userId = :userId then f.friendId
                else f.userId
            end
            from Friendships f
            where (f.userId = :userId or f.friendId = :userId)
              and f.friendshipStatus = :status
            """)
    List<String> findFriendIdsForUser(@Param("userId") String userId,
            @Param("status") Friendships.FriendshipStatus status);

    default boolean areFriends(String userId, String otherUserId) {
        return existsByUserIdAndFriendIdAndFriendshipStatus(userId, otherUserId,
                        Friendships.FriendshipStatus.ACCEPTED)
                || existsByUserIdAndFriendIdAndFriendshipStatus(otherUserId, userId,
                        Friendships.FriendshipStatus.ACCEPTED);
    }
}
