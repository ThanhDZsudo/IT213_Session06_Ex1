package com.btvn.ex1;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import com.btvn.ex1.dto.TransferRequest;

import java.math.BigDecimal;
import java.util.Set;

public class ValidationTest {

    public static void main(String[] args) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        System.out.println("==========================================================");
        System.out.println(">>> KIỂM THỬ VALIDATION DTO TRANSFER REQUEST (RIKKEIPAY)");
        System.out.println("==========================================================\n");

        // 1. Trường hợp Request KHÔNG HỢP LỆ
        TransferRequest invalidRequest = new TransferRequest(
                "ACC_SENDER_001",
                "",
                "INVALID_BANK",
                new BigDecimal("5000"),
                "Chuyển tiền ăn trưa"
        );

        System.out.println("--- TEST CASE 1: GỬI REQUEST KHÔNG HỢP LỆ ---");
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(invalidRequest);

        if (!violations.isEmpty()) {
            System.out.println("[FAILED] Validation đã chặn đứng request lỗi thành công! Danh sách vi phạm:");
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println("   - Trường [" + violation.getPropertyPath() + "]: " + violation.getMessage());
            }
        }

        System.out.println("\n----------------------------------------------------------\n");

        // 2. Trường hợp Request HỢP LỆ
        TransferRequest validRequest = new TransferRequest(
                "ACC_SENDER_001",
                "0987654321",
                "VCB",
                new BigDecimal("500000.00"),
                "Thanh toán tiền nhà tháng 08"
        );

        System.out.println("--- TEST CASE 2: GỬI REQUEST HỢP LỆ ---");
        Set<ConstraintViolation<TransferRequest>> validViolations = validator.validate(validRequest);

        if (validViolations.isEmpty()) {
            System.out.println("[PASSED] Request hợp lệ 100%! Sẵn sàng chuyển tiếp tới Core Banking.");
            System.out.println("   - Tài khoản nguồn: " + validRequest.senderAccountId());
            System.out.println("   - Người nhận: " + validRequest.receiverAccountNumber() + " (" + validRequest.bankCode() + ")");
            System.out.println("   - Số tiền: " + validRequest.amount() + " VNĐ");
        }

        System.out.println("\n==========================================================");
    }
}