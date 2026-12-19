package com.yarukov.facade;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yarukov.dto.CityDTO;
import com.yarukov.dto.ImportHistoryDTO;
import com.yarukov.service.CityCreationProcessor;
import com.yarukov.service.ImportHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CityImportFacade {

    private final ObjectMapper objectMapper;
    private final ImportHistoryService importHistoryService;
    private final CityCreationProcessor cityCreationProcessor;




    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE)
    public ImportHistoryDTO importCities(MultipartFile file, String username) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("Файл не выбран или пустой");
            }

            List<CityDTO> cities;
            try {
                cities = objectMapper.readValue(file.getInputStream(), new TypeReference<>() {
                });
            } catch (Exception e) {
                throw new IllegalArgumentException("Ошибка разбора JSON файла: " + e.getMessage());
            }

            if (cities == null || cities.isEmpty()) {
                throw new IllegalArgumentException("В файле нет ни одного объекта City");
            }

            int addedCount = 0;
            for (CityDTO city : cities) {
                cityCreationProcessor.createCity(city);
                addedCount++;
            }

            return importHistoryService.saveSuccess(username, addedCount);

        } catch (Exception e) {
            importHistoryService.saveFailed(username, e.getMessage());
            throw e;
        }
    }

}
