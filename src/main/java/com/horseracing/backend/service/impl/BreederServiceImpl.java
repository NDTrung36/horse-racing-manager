package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.entity.Breeder;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.BreederMapper;
import com.horseracing.backend.repository.BreederRepository;
import com.horseracing.backend.service.BreederService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BreederServiceImpl implements BreederService {

    private final BreederRepository breederRepository;
    private final BreederMapper breederMapper;

    /**
     * Upsert: nếu breederId đã tồn tại thì update, nếu chưa thì insert.
     * Breeder.createdAt do DB quản lý (insertable=false, updatable=false) nên Service KHÔNG set.
     */
    @Override
    @Transactional
    public BreederResponseDto save(BreederSaveRequestDto dto) {
        Optional<Breeder> existing = breederRepository.findByBreederId(dto.getBreederId());

        Breeder breeder;
        if (existing.isPresent()) {
            breeder = existing.get();
            breederMapper.updateEntityFromDto(breeder, dto);
        }
        else {
            breeder = breederMapper.toEntity(dto);
            // createdAt do DB tự set qua DEFAULT — không set thủ công
        }

        breeder = breederRepository.save(breeder); // save: nếu id = null -> insert, còn id = 10 -> update
        return breederMapper.toAppResponseDto(breeder);
    }

    @Override
    @Transactional(readOnly = true)
    public BreederResponseDto findByBreederId(String breederId) {
        Breeder breeder = breederRepository.findByBreederId(breederId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Breeder không tồn tại với breederId: " + breederId));
        return breederMapper.toAppResponseDto(breeder);
    }
}
