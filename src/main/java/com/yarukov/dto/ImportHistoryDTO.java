package com.yarukov.dto;

import com.yarukov.model.cityimport.ImportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportHistoryDTO {
    private Long id;
    private ImportStatus status;
    private String username;
    private Integer addedCount;
    private String errorMessage;
    private LocalDateTime createdAt;
}