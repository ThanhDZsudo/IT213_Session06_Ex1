package com.btvn.ex1.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;

    @GetMapping
    public String chatGet(
            @RequestParam(required = false) String userMessage,
            @RequestParam(required = false) String message,
            @RequestParam(required = false, defaultValue = "default-session") String conversationId) {
        String text = userMessage != null ? userMessage : (message != null ? message : "");
        return processChat(text, conversationId);
    }

    @PostMapping
    public String chatPost(
            @RequestParam(required = false) String userMessage,
            @RequestParam(required = false) String message,
            @RequestParam(required = false, defaultValue = "default-session") String conversationId,
            @RequestBody(required = false) String body) {
        String text = userMessage != null ? userMessage : (message != null ? message : (body != null ? body : ""));
        return processChat(text, conversationId);
    }

    private String processChat(String userMessage, String conversationId) {
        if (userMessage == null || userMessage.isBlank()) {
            return "Vui lòng nhập tin nhắn (userMessage).";
        }
        return chatClient.prompt()
                .system("""
                        Bạn là trợ lý ảo ngân hàng thông minh RikkeiPay Assistant.
                        Tài khoản nguồn mặc định của người dùng đang đăng nhập là 'ACC_CURRENT_USER'.
                        
                        Khi người dùng muốn chuyển khoản, hãy thu thập đủ các thông tin:
                        - receiverAccountNumber (Số tài khoản nhận)
                        - bankCode (Mã ngân hàng: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB, STB, HDB)
                        - amount (Số tiền chuyển, phải lớn hơn 10.000 VNĐ)
                        - description (Nội dung chuyển khoản)
                        
                        Khi đã có đủ thông tin, hãy gọi tool `executeTransfer` để thực hiện giao dịch và trả lời kết quả rõ ràng cho người dùng.
                        """)
                .user(userMessage)
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id", conversationId))
                .call()
                .content();
    }
}