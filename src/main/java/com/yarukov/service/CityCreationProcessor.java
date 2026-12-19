package com.yarukov.service;

import com.yarukov.dao.CarCodeDAO;
import com.yarukov.dao.CityDAO;
import com.yarukov.dao.CoordinatesDAO;
import com.yarukov.dao.HumanDAO;
import com.yarukov.dto.CityDTO;
import com.yarukov.mapper.CityMapper;
import com.yarukov.model.CarCode;
import com.yarukov.model.City;
import com.yarukov.model.Coordinates;
import com.yarukov.model.Human;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CityCreationProcessor {

    private final CityDAO cityDAO;
    private final CoordinatesDAO coordinatesDAO;
    private final HumanDAO humanDAO;
    private final CarCodeDAO carCodeDAO;
    private final CoordinatesService coordinatesService;
    private final HumanService humanService;
    private final CityMapper cityMapper;
    private final Validator validator;

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE)
    public CityDTO createCity(CityDTO dto) {
        validateCityDto(dto);
        if (cityDAO.existsByName(dto.getName())) {
            throw new IllegalStateException("Город с названием '" + dto.getName() + "' уже существует!");
        }
        String warning = checkAndResetCapitalIfExists(dto, null);

        City city = new City();
        fillCityFields(city, dto);
        CityDTO result = cityMapper.toDTO(cityDAO.save(city));
        result.setWarningMessage(warning);
        return result;
    }

     void validateCityDto(CityDTO dto) {
        Set<ConstraintViolation<CityDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException("Ошибка валидации (" + errors + ")");
        }
    }

     String checkAndResetCapitalIfExists(CityDTO dto, Long currentCityId) {
        if (Boolean.TRUE.equals(dto.getCapital())) {
            Optional<City> existingCapital = cityDAO.findCapital();
            if (existingCapital.isPresent() && !existingCapital.get().getId().equals(currentCityId)) {
                City cap = existingCapital.get();
                dto.setCapital(false);
                return "Сохранено без статуса столицы. В системе уже есть столица: "
                        + cap.getName() + " (ID: " + cap.getId()
                        + "). Сначала снимите флаг столицы у этого города.";
            }
        }
        return null;
    }

     void fillCityFields(City city, CityDTO dto) {
        cityMapper.updateFieldsFromDTO(dto, city);
        city.setCoordinates(resolveCoordinates(city, dto));
        city.setGovernor(resolveGovernor(dto));
        city.setCarCode(resolveCarCodes(dto.getCarCodeIds()));
    }

     Coordinates resolveCoordinates(City city, CityDTO dto) {
        Long coordsId;
        if (dto.getCoordinatesId() != null) {
            coordsId = dto.getCoordinatesId();
        } else if (dto.getCoordinates() != null) {
            coordsId = coordinatesService.create(dto.getCoordinates()).getId();
        } else {
            throw new IllegalArgumentException("Необходимо указать coordinatesId или объект coordinates");
        }

        Coordinates coords = coordinatesDAO.findById(coordsId)
                .orElseThrow(() -> new IllegalArgumentException("Координаты с ID " + coordsId + " не найдены"));

        boolean isSameCoords = city.getCoordinates() != null && city.getCoordinates().getId().equals(coordsId);
        if (!isSameCoords && coordinatesDAO.isLinkedToAnyCity(coordsId)) {
            throw new IllegalStateException("Координаты с ID " + coordsId + " уже заняты другим городом!");
        }
        return coords;
    }

     Human resolveGovernor(CityDTO dto) {
        Long govId;
        if (dto.getGovernorId() != null) {
            govId = dto.getGovernorId();
        } else if (dto.getGovernor() != null) {
            govId = humanService.create(dto.getGovernor()).getId();
        } else {
            throw new IllegalArgumentException("Необходимо указать governorId или объект governor");
        }

        return humanDAO.findById(govId)
                .orElseThrow(() -> new IllegalArgumentException("Губернатор с ID " + govId + " не найден"));
    }

     List<CarCode> resolveCarCodes(List<Long> codeIds) {
        if (codeIds == null) return Collections.emptyList();
        return codeIds.stream()
                .map(id -> {
                    if (id == null || id <= 0 || id > 1000) {
                        throw new IllegalArgumentException("Автомобильный код должен быть от 1 до 1000 (передано: " + id + ")");
                    }
                    return carCodeDAO.findById(id)
                            .orElseGet(() -> carCodeDAO.save(new CarCode(id)));
                })
                .collect(Collectors.toList());
    }
}