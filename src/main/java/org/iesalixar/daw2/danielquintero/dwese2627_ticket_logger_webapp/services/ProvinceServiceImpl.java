package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.ProvinceRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.RegionRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.ProvinceDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.ProvinceDetailDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.ProvinceUpdateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Province;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Region;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.mappers.ProvinceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de servicio de Province.
 * Usa los repositorios de Spring Data JPA para el acceso a datos y
 * devuelve DTOs al controlador.
 */
@Service
@Transactional
public class ProvinceServiceImpl implements ProvinceService {

    @Autowired
    private ProvinceRepository provinceRepository;

    // Necesario para cargar la región real al crear/editar una provincia
    @Autowired
    private RegionRepository regionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ProvinceDTO> list(Pageable pageable) {
        return provinceRepository.findAll(pageable).map(ProvinceMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceUpdateDTO getForEdit(Long id) {
        Province province = provinceRepository.findById(id).orElse(null);
        if (province == null) {
            throw new ResourceNotFoundException("province", "id", id);
        }
        return ProvinceMapper.toUpdateDTO(province);
    }

    @Override
    public void create(ProvinceCreateDTO dto) {
        if (provinceRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = ProvinceMapper.toEntity(dto);
        province.setRegion(findRegion(dto.getRegionId()));
        provinceRepository.save(province);
    }

    @Override
    public void update(ProvinceUpdateDTO dto) {
        if (provinceRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }

        Province province = provinceRepository.findById(dto.getId()).orElse(null);
        if (province == null) {
            throw new ResourceNotFoundException("province", "id", dto.getId());
        }

        ProvinceMapper.copyToExistingEntity(dto, province);
        // Sustituimos la región "vacía" del mapper por la región real de BD
        province.setRegion(findRegion(dto.getRegionId()));
        provinceRepository.save(province);
    }

    @Override
    public void delete(Long id) {
        if (provinceRepository.findById(id).orElse(null) == null) {
            throw new ResourceNotFoundException("province", "id", id);
        }
        provinceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceDetailDTO getDetail(Long id) {
        Province province = provinceRepository.findById(id).orElse(null);
        if (province == null) {
            throw new ResourceNotFoundException("province", "id", id);
        }
        // Dentro de la transacción, así la región (LAZY) se puede cargar
        return ProvinceMapper.toDetailDTO(province);
    }

    /**
     * Busca la región por id y lanza excepción si no existe.
     */
    private Region findRegion(Long regionId) {
        Region region = (regionId != null) ? regionRepository.findById(regionId).orElse(null) : null;
        if (region == null) {
            throw new ResourceNotFoundException("region", "id", regionId);
        }
        return region;
    }
}
