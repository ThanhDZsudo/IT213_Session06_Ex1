package com.btvn.ex1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "ID tài khoản nguồn không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản người nhận không được để trống")
        @Size(min = 6, max = 20, message = "Số tài khoản nhận phải từ 6 đến 20 ký tự")
        @Pattern(regexp = "^[0-9]+$", message = "Số tài khoản nhận chỉ được chứa chữ số")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng không được để trống")
        @Pattern(
                regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB|STB|HDB)$",
                message = "Mã ngân hàng không hợp lệ. Danh sách hỗ trợ: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB, STB, HDB"
        )
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản không được để trống")
        @DecimalMin(value = "10000.00", inclusive = false, message = "Số tiền chuyển khoản tối thiểu phải lớn hơn 10.000 VNĐ")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung chuyển khoản tối đa 255 ký tự")
        String description
) {}