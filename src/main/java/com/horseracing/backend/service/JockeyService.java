package com.horseracing.backend.service;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryResponseDto;
import com.horseracing.backend.dto.web.JockeySearchRequestDto;
import com.horseracing.backend.dto.web.JockeySearchResponseDto;

public interface JockeyService {

    JockeyResponseDto save(JockeySaveRequestDto dto);

    com.horseracing.backend.dto.web.JockeyResponseDto findByJockeyId(String jockeyId);

    JockeySearchResponseDto searchJockeys(JockeySearchRequestDto request);

    JockeyHistoryResponseDto getJockeyHistory(JockeyHistoryRequestDto request);
}
