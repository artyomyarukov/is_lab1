package com.yarukov.service;

import com.yarukov.dao.ImportHistoryDAO;
import com.yarukov.dao.UserDAO;
import com.yarukov.dto.ImportHistoryDTO;
import com.yarukov.model.Role;
import com.yarukov.model.User;
import com.yarukov.model.cityimport.ImportHistory;
import com.yarukov.model.cityimport.ImportStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImportHistoryService {

    private final ImportHistoryDAO importHistoryDAO;
    private final UserDAO userDAO;

    @Transactional(propagation = Propagation.REQUIRED)
    public ImportHistoryDTO saveSuccess(String username, int addedCount) {
        User user = userDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + username));

        ImportHistory history = ImportHistory.builder()
                .importStatus(ImportStatus.SUCCESS)
                .addedCount(addedCount)
                .user(user)
                .build();
        ImportHistory saved = importHistoryDAO.save(history);

        return ImportHistoryDTO.builder()
                .id(saved.getId())
                .status(saved.getImportStatus())
                .username(user.getUsername())
                .addedCount(saved.getAddedCount())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailed(String username, String errorMessage) {
        User user = userDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + username));

        String truncatedError = errorMessage != null && errorMessage.length() > 950
                ? errorMessage.substring(0, 950) + "..."
                : errorMessage;

        ImportHistory history = ImportHistory.builder()
                .importStatus(ImportStatus.FAILED)
                .addedCount(0)
                .errorMessage(truncatedError)
                .user(user)
                .build();
        importHistoryDAO.save(history);
    }

    public List<ImportHistoryDTO> getHistory(String username, Role role) {
        List<ImportHistory> list = (role == Role.ADMIN)
                ? importHistoryDAO.findAll()
                : importHistoryDAO.findAllByUsername(username);

        return list.stream()
                .map(h -> ImportHistoryDTO.builder()
                        .id(h.getId())
                        .status(h.getImportStatus())
                        .username(h.getUser().getUsername())
                        .addedCount(h.getAddedCount())
                        .errorMessage(h.getErrorMessage())
                        .createdAt(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}