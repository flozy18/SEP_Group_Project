package com.example.backend.freundelist.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class FriendRequestDto {
    public long id;
    public long senderId;
    public long receiverId;

    public FriendRequestDto() {

    }
}

