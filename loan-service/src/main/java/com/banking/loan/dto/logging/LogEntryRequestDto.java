package com.banking.loan.dto.logging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEntryRequestDto {
    private String service;
    private String level;
    private String message;
    private String className;
    private String methodName;
}
