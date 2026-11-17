package com.lucid.core.service.friend;

import com.lucid.core.entity.Friendships;
import com.lucid.core.repository.FriendshipsRepository;
import com.lucid.core.entity.UserEntity;
import com.lucid.core.repository.UserRepository;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FriendsService {

    private final Logger logger = LoggerFactory.getLogger(FriendsService.class);

    private final UserRepository userRepository;
    private final FriendshipsRepository friendshipsRepository;

    public FriendsService(UserRepository userRepository, FriendshipsRepository friendshipsRepository) {
        this.userRepository = userRepository;
        this.friendshipsRepository = friendshipsRepository;
    }

    @Transactional
    public void addFriend(String currentUserId, String friendUsername) {
        validateUsername(currentUserId, "Current user");
        validateUsername(friendUsername, "Friend username");

        if (currentUserId.equals(friendUsername)) {
            throw new IllegalArgumentException("You cannot add yourself as a friend.");
        }

        UserEntity friend = userRepository.findByUserId(friendUsername)
                .orElseThrow(() -> new IllegalArgumentException("Friend not found: " + friendUsername));

        String friendId = friend.getUserId();

        if (friendshipsRepository.areFriends(currentUserId, friendId)) {
            logger.info("Users {} and {} are already friends.", currentUserId, friendId);
            throw new IllegalArgumentException("You are already friends with " + friendUsername);
        }

        boolean pendingRequestExists = friendshipsRepository.existsByUserIdAndFriendIdAndFriendshipStatus(
                currentUserId,
                friendId,
                Friendships.FriendshipStatus.PENDING
        ) || friendshipsRepository.existsByUserIdAndFriendIdAndFriendshipStatus(
                friendId,
                currentUserId,
                Friendships.FriendshipStatus.PENDING
        );

        if (pendingRequestExists) {
            logger.info("A pending friend request already exists for user {} with friend {}.", currentUserId, friendId);
            throw new IllegalArgumentException("Friend request already exists for " + friendUsername);
        }

        friendshipsRepository.save(new Friendships(currentUserId, friendId, Friendships.FriendshipStatus.PENDING));
        logger.info("User {} sent a friend request to {}.", currentUserId, friendId);
    }

    @Transactional
    public void acceptFriendRequest(String currentUserId, String friendUsername) {
        validateUsername(currentUserId, "Current user");
        validateUsername(friendUsername, "Friend username");

        if (currentUserId.equals(friendUsername)) {
            throw new IllegalArgumentException("You cannot accept a friend request from yourself.");
        }

        UserEntity friend = userRepository.findByUserId(friendUsername)
                .orElseThrow(() -> new IllegalArgumentException("Friend not found: " + friendUsername));

        Friendships pendingRequest = friendshipsRepository
                .findByUserIdAndFriendIdAndFriendshipStatus(friend.getUserId(), currentUserId,
                        Friendships.FriendshipStatus.PENDING)
                .orElseThrow(() -> new IllegalArgumentException("No pending friend request from " + friendUsername + "."));

        pendingRequest.setFriendshipStatus(Friendships.FriendshipStatus.ACCEPTED);
        friendshipsRepository.save(pendingRequest);
        logger.info("User {} accepted the friend request from {}.", currentUserId, friend.getUserId());
    }

    @Transactional
    public void removeFriend(String currentUserId, String friendUsername) {
        validateUsername(currentUserId, "Current user");
        validateUsername(friendUsername, "Friend username");

        UserEntity friend = userRepository.findByUserId(friendUsername)
                .orElseThrow(() -> new IllegalArgumentException("Friend not found: " + friendUsername));

        friendshipsRepository.deleteByUserIdAndFriendId(currentUserId, friend.getUserId());
        friendshipsRepository.deleteByUserIdAndFriendId(friend.getUserId(), currentUserId);
    }

    public List<String> listFriends(String currentUserId) {
        validateUsername(currentUserId, "Current user");
        return friendshipsRepository.findFriendIdsForUser(currentUserId, Friendships.FriendshipStatus.ACCEPTED);
    }

    public List<String> listFriendsPending(String currentUserId) {
        validateUsername(currentUserId, "Current user");
        return friendshipsRepository.findByFriendIdAndFriendshipStatus(
                        currentUserId,
                        Friendships.FriendshipStatus.PENDING
                ).stream()
                .map(Friendships::getUserId)
                .toList();
    }

    private void validateUsername(String username, String label) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }
}
