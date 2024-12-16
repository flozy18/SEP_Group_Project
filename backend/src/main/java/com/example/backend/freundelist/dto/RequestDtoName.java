package com.example.backend.freundelist.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
public class RequestDtoName {
    public long id;
    public long senderId;
    public long receiverId;
    public String senderName;

    public RequestDtoName() {

    }

}
