package com.yarukov.service;

import com.yarukov.aop.NotifyClients;
import com.yarukov.dao.CityDAO;
import com.yarukov.dto.CityDTO;
import com.yarukov.mapper.CityMapper;
import com.yarukov.model.City;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class CityService {

    private final CityDAO cityDAO;
    private final CityMapper cityMapper;
    private final CityCreationProcessor cityCreationProcessor;

    public List<CityDTO> findAll() {
        return cityDAO.findAll().stream()
                .map(cityMapper::toDTO)
                .collect(Collectors.toList());
    }

    public CityDTO findById(Long id) {
        City city = cityDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Город с ID " + id + " не найден"));
        return cityMapper.toDTO(city);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW,isolation = Isolation.SERIALIZABLE)
    @NotifyClients
    public CityDTO create(CityDTO dto) {
        return cityCreationProcessor.createCity(dto);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @NotifyClients
    public CityDTO update(Long id, CityDTO dto) {
        cityCreationProcessor.validateCityDto(dto);

        City existing = cityDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Город с ID " + id + " не найден"));

        if (cityDAO.existsByNameAndIdNot(dto.getName(), id)) {
            throw new IllegalStateException("Город с названием '" + dto.getName() + "' уже существует!");
        }
        String warning = cityCreationProcessor.checkAndResetCapitalIfExists(dto, id);

        cityCreationProcessor.fillCityFields(existing, dto);
        CityDTO result = cityMapper.toDTO(cityDAO.update(existing));
        result.setWarningMessage(warning);
        return result;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @NotifyClients
    public void delete(Long id) {
        City existing = cityDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Город с ID " + id + " не найден"));
        cityDAO.delete(existing);
    }
}