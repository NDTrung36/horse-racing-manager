package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.dto.web.RaceListRequestDto;
import com.horseracing.backend.dto.web.RaceListResponseDto;

public interface RaceService {

    RaceResponseDto save(RaceSaveRequestDto dto);

    RaceListResponseDto listRaces(RaceListRequestDto request);
}
