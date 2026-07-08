package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryResponseDto;
import com.horseracing.backend.dto.web.TrainerRaceResultRequestDto;
import com.horseracing.backend.dto.web.TrainerRaceResultResponseDto;

public interface TrainerService {

    TrainerResponseDto save(TrainerSaveRequestDto dto);

    com.horseracing.backend.dto.web.TrainerResponseDto findByTrainerId(String trainerId);

    TrainerRaceResultResponseDto getTrainerRaceResult(TrainerRaceResultRequestDto request);

    TrainerHistoryResponseDto getTrainerHistory(TrainerHistoryRequestDto request);
}
