package com.akash.rideshare.service;

import com.akash.rideshare.dto.response.ChatMessageResponse;

import java.util.List;

public interface ChatService {
    ChatMessageResponse sendMessage(Long rideId,String content,String senderEmail);

    List<ChatMessageResponse> getChatHistory(Long rideId);
}
