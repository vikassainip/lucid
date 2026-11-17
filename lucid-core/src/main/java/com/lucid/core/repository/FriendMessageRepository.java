package com.lucid.core.repository;

import com.lucid.core.entity.FriendMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendMessageRepository extends JpaRepository<FriendMessage, Long> {
}
