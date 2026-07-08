package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListResponseDto;

public interface RaceDetailService {

    RaceDetailResponseDto save(RaceDetailSaveRequestDto dto);

    RaceDetailListResponseDto listRaceDetails(RaceDetailListRequestDto request);
}
