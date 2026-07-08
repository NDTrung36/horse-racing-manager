package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryResponseDto;

public interface HorseService {

    HorseResponseDto save(HorseSaveRequestDto dto);

    com.horseracing.backend.dto.web.HorseResponseDto findByHorseId(String horseId);

    HorseHistoryResponseDto getHorseHistory(HorseHistoryRequestDto request);
}
