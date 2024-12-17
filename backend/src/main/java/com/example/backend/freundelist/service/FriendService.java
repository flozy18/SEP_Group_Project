package com.example.backend.freundelist.service;

import com.example.backend.freundelist.dto.FriendRequestDto;
import com.example.backend.freundelist.dto.RequestDtoName;
import com.example.backend.freundelist.entities.FriendRequest;
import com.example.backend.freundelist.entities.RequestStatus;
import com.example.backend.freundelist.repository.FriendRequestRepository;
import com.example.backend.user.dto.UserDto;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import com.example.backend.user.services.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FriendService {

    @Autowired
    private FriendRequestRepository friendRequestRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    MailService mailService;
    @Autowired
    private UserProfileRepository userProfileRepository;

    public void sendFriendRequest(FriendRequestDto friendRequestDto) {
        FriendRequest friendRequest = new FriendRequest();
        friendRequest.setStatus(RequestStatus.PENDING);
        UserAccount sender =userAccountRepository.findUserAccountById(friendRequestDto.getSenderId());
        UserAccount receiver =userAccountRepository.findUserAccountById(friendRequestDto.getReceiverId());
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setCreatedDate(LocalDateTime.now());
        friendRequestRepository.save(friendRequest);
        mailService.sendMailtoReceiver(friendRequest);

    }

    @Transactional
    public void addFriend(FriendRequestDto friendRequestDto) {
        // Verwende die neue Methode, um RegularUser zu holen
        UserAccount sender = userAccountRepository.findUserAccountById(friendRequestDto.senderId);
        UserAccount receiver = userAccountRepository.findUserAccountById(friendRequestDto.receiverId);
        FriendRequest friendRequest = friendRequestRepository.findById(friendRequestDto.getId());
        friendRequest.setStatus(RequestStatus.ACCEPTED);
        friendRequestRepository.save(friendRequest);
        sender.getFriends().add(receiver);
        receiver.getFriends().add(sender);
        userAccountRepository.save(sender);
        userAccountRepository.save(receiver);
    }
    public void rejectFriend(FriendRequestDto friendRequestDto) {
        FriendRequest friendRequest = friendRequestRepository.findById(friendRequestDto.getId());
        friendRequest.setStatus(RequestStatus.REJECTED);
        friendRequestRepository.save(friendRequest);
    }
    @Transactional
    public void deleteFriend(FriendRequestDto friendRequestDto) {
        UserAccount sender = userAccountRepository.findUserAccountById(friendRequestDto.senderId);
        UserAccount receiver = userAccountRepository.findUserAccountById(friendRequestDto.receiverId);
        sender.getFriends().remove(receiver);
        receiver.getFriends().remove( sender);
        userAccountRepository.save(sender);
        userAccountRepository.save(receiver);
    }
    public List<RequestDtoName> checkFriendRequest(Long userId) {
        var friendRequests=friendRequestRepository.findByReceiverIdAndStatus(userId,RequestStatus.PENDING) ;
        UserAccount user = userAccountRepository.findUserAccountById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User with ID " + userId + " not found.");
        }
        var receivedRequest= user.getReceivedRequests();
         return friendRequests.stream().map(friendRequest -> {
                    RequestDtoName friendRequestDto = new RequestDtoName();
                    friendRequestDto.setId(friendRequest.getId());
                    friendRequestDto.setSenderId(friendRequest.getSender().getId());
                    friendRequestDto.setSenderName(friendRequest.getSender().getUsername());
                    friendRequestDto.setReceiverId(friendRequest.getReceiver().getId());
                    return friendRequestDto;
                }
            ).collect(Collectors.toList());

    }

    public boolean checkFriendRequest(Long senderId, Long receiverId) {
        return friendRequestRepository.existsBySenderIdAndReceiverIdAndStatus(senderId, receiverId, RequestStatus.PENDING);
    }
    public boolean isFriendOf(Long requesterId, Long targetUserId) {
        UserAccount requester = userAccountRepository.findUserAccountById(requesterId);
        UserAccount targetUser = userAccountRepository.findUserAccountById(targetUserId);

        if (requester == null || targetUser == null) {
            throw new IllegalArgumentException("One of the users does not exist.");
        }
        for (UserAccount friend : targetUser.getFriends()) {
            if (friend.getId().equals(requester.getId())) {
                return true;
            }
        }
        return false;
    }

    public boolean nullChecker(UserAccount sender, UserAccount receiver) {
        return sender == null || receiver == null;
    }

    public List<UserDto> getFriendList(Long requesterId, Long targetUserId) {
        UserAccount targetUser = userAccountRepository.findUserAccountById(targetUserId);
        UserAccount requester = userAccountRepository.findUserAccountById(requesterId);
        boolean isAdmin=requester.getRole().equals(Role.ADMIN);
        if (targetUser == null) {
            throw new IllegalArgumentException("Target user not found with ID: " + targetUserId);
        }

        // Wenn der Benutzer ein Administrator ist, darf er die Liste immer sehen
        if (isAdmin) {
            return targetUser.getFriends()
                    .stream()
                    .map(friend -> new UserDto(friend.getId(), friend.getUsername()))
                    .collect(Collectors.toList());
        }

        // Wenn der Benutzer nicht der Zielbenutzer ist und die Liste privat ist
        if (!targetUser.isFriendListPublic() && !targetUser.getId().equals(requesterId)) {
            throw new IllegalArgumentException("Access denied: The user's friend list is private.");
        }

        // Freundesliste zurückgeben
        return targetUser.getFriends()
                .stream()
                .map(friend -> new UserDto(friend.getId(), friend.getUsername()))
                .collect(Collectors.toList());
    }
    public boolean isFriendListPublic(Long userId) {
        UserAccount user = userAccountRepository.findUserAccountById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        return user.isFriendListPublic();
    }

}
