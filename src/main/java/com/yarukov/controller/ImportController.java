package com.yarukov.controller;

import com.yarukov.dto.ImportHistoryDTO;
import com.yarukov.facade.CityImportFacade;
import com.yarukov.model.Role;
import com.yarukov.service.ImportHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/imports")
@RequiredArgsConstructor
public class ImportController {

    private final CityImportFacade cityImportFacade;
    private final ImportHistoryService importHistoryService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportHistoryDTO> importCities(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("username") String username) {
        return ResponseEntity.ok(cityImportFacade.importCities(file, username));
    }

    @GetMapping
    public ResponseEntity<List<ImportHistoryDTO>> getImportHistory(
            @RequestAttribute("username") String username,
            @RequestAttribute("role") String role) {
        return ResponseEntity.ok(importHistoryService.getHistory(username, Role.valueOf(role)));
    }

}
