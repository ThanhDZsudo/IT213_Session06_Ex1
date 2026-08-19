package com.btvn.ex1.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import com.btvn.ex1.dto.TransferRequest;
import com.btvn.ex1.dto.TransferResponse;

import java.util.Set;
import java.util.UUID;

@Service
public class BankingService {

    private final Validator validator;

    public BankingService(Validator validator) {
        this.validator = validator;
    }

    @Tool(description = "Thực hiện giao dịch chuyển khoản ngân hàng RikkeiPay khi đã có đầy đủ thông tin hợp lệ")
    public TransferResponse executeTransfer(TransferRequest request) {
        if (request == null) {
            return new TransferResponse(null, TransferResponse.TransactionStatus.FAILED, "Yêu cầu chuyển khoản không hợp lệ.");
        }

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder("Giao dịch bị từ chối do dữ liệu không hợp lệ: ");
            for (ConstraintViolation<TransferRequest> violation : violations) {
                sb.append("[").append(violation.getMessage()).append("] ");
            }
            return new TransferResponse(null, TransferResponse.TransactionStatus.FAILED, sb.toString().trim());
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String message = String.format("Chuyển thành công số tiền %s VNĐ đến tài khoản %s (%s). Nội dung: %s",
                request.amount(), request.receiverAccountNumber(), request.bankCode(),
                request.description() != null ? request.description() : "Chuyển tiền");

        return new TransferResponse(transactionId, TransferResponse.TransactionStatus.SUCCESS, message);
    }
}