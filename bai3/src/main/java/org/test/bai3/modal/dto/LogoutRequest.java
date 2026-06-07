package org.test.bai3.modal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutRequest {

    private Long userId;

    private String deviceId;
}
