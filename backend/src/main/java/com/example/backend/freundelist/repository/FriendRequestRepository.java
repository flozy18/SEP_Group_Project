package com.example.backend.freundelist.repository;

import com.example.backend.freundelist.entities.FriendRequest;
import com.example.backend.freundelist.entities.RequestStatus;
import com.example.backend.user.entities.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional(readOnly = true)
@EnableJpaRepositories
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    List<FriendRequest> findBySenderAndReceiver(UserAccount sender, UserAccount receiver);
    FriendRequest findById(long id);
    List<FriendRequest> findByReceiverIdAndStatus(Long receiverId, RequestStatus status);

    FriendRequest findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    List<FriendRequest> findAllById(Long senderId);

    List<FriendRequest> findByReceiverId(Long receiverId);
    boolean existsBySenderIdAndReceiverIdAndStatus(Long senderId, Long receiverId, RequestStatus status);


}
