package com.ex4.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionRequest {

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    private String code;

    @NotNull(message = "Phần trăm giảm giá không được để trống")
    @Min(value = 1, message = "Phần trăm giảm giá phải từ 1 đến 100%")
    @Max(value = 100, message = "Phần trăm giảm giá phải từ 1 đến 100%")
    private Integer discountPercent;

    @NotNull(message = "Trạng thái hoạt động không được để trống")
    private Boolean isActive;
}
