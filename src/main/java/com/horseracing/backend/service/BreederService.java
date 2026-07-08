package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;

public interface BreederService {

    BreederResponseDto save(BreederSaveRequestDto dto);

    BreederResponseDto findByBreederId(String breederId);
}
