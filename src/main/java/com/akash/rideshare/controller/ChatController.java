package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.ChatMessageRequest;
import com.akash.rideshare.dto.response.ChatMessageResponse;
import com.akash.rideshare.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/{rideId}")
    public void sendChatMessage(@DestinationVariable Long rideId, @Payload ChatMessageRequest request, Principal principal) {
        ChatMessageResponse response = chatService.sendMessage(rideId,request.getContent(),principal.getName());
        messagingTemplate.convertAndSend("/topic/ride/" + rideId + "/chat", response);
    }

    @GetMapping("api/v1/rides/{rideId}/chat")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getChatHistory(@PathVariable Long rideId) {
        List<ChatMessageResponse> history = chatService.getChatHistory(rideId);

        ApiResponse<List<ChatMessageResponse>> Apiresponse = ApiResponse.<List<ChatMessageResponse>>builder()
                .success(true)
                .message("Chat history fetched successfully.")
                .data(history)
                .build();

        return ResponseEntity.ok(Apiresponse);
    }
}
