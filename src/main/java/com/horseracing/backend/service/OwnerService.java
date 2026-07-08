package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryResponseDto;
import com.horseracing.backend.dto.web.OwnerRaceResultRequestDto;
import com.horseracing.backend.dto.web.OwnerRaceResultResponseDto;

public interface OwnerService {

    OwnerResponseDto save(OwnerSaveRequestDto dto);

    com.horseracing.backend.dto.web.OwnerResponseDto findByOwnerId(String ownerId);

    OwnerRaceResultResponseDto getOwnerRaceResult(OwnerRaceResultRequestDto request);

    OwnerHistoryResponseDto getOwnerHistory(OwnerHistoryRequestDto request);
}
