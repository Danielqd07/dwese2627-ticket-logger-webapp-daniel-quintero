package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.RegionRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RegionCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RegionDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RegionDetailDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RegionUpdateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Region;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.mappers.RegionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de servicio de Region.
 * Usa el repositorio de Spring Data JPA para el acceso a datos y
 * devuelve DTOs al controlador.
 */
@Service
@Transactional
public class RegionServiceImpl implements RegionService {

    @Autowired
    private RegionRepository regionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<RegionDTO> list(Pageable pageable) {
        return regionRepository.findAll(pageable).map(RegionMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegionDTO> listAll() {
        return RegionMapper.toDTOList(regionRepository.findAll(Sort.by("name")));
    }

    @Override
    @Transactional(readOnly = true)
    public RegionUpdateDTO getForEdit(Long id) {
        Region region = regionRepository.findById(id).orElse(null);
        if (region == null) {
            throw new ResourceNotFoundException("region", "id", id);
        }
        return RegionMapper.toUpdateDTO(region);
    }

    @Override
    public void create(RegionCreateDTO dto) {
        if (regionRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }
        Region region = RegionMapper.toEntity(dto);
        regionRepository.save(region);
    }

    @Override
    public void update(RegionUpdateDTO dto) {
        if (regionRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = regionRepository.findById(dto.getId()).orElse(null);
        if (region == null) {
            throw new ResourceNotFoundException("region", "id", dto.getId());
        }

        RegionMapper.copyToExistingEntity(dto, region);
        regionRepository.save(region);
    }

    @Override
    public void delete(Long id) {
        if (regionRepository.findById(id).orElse(null) == null) {
            throw new ResourceNotFoundException("region", "id", id);
        }
        regionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RegionDetailDTO getDetail(Long id) {
        // Trae la región con sus provincias cargadas (JOIN FETCH)
        Region region = regionRepository.findByIdWithProvinces(id).orElse(null);
        if (region == null) {
            throw new ResourceNotFoundException("region", "id", id);
        }
        return RegionMapper.toDetailDTO(region);
    }
}
