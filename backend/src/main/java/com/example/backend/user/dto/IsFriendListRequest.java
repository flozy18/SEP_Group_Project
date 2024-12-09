package com.example.backend.user.dto;

import lombok.Data;

@Data
public class IsFriendListRequest {
    private Long userId;
    private boolean friendList;
}
