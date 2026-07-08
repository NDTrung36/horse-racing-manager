package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.entity.Trainer;
import com.horseracing.backend.exception.DependencyNotFoundException;
import com.horseracing.backend.mapper.RaceDetailMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.repository.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RaceDetailServiceImpl Unit Tests")
class RaceDetailServiceImplTest {

    @Mock
    private RaceDetailRepository raceDetailRepository;

    @Mock
    private RaceDetailMapper raceDetailMapper;

    @Mock
    private HorseRepository horseRepository;

    @Mock
    private RaceRepository raceRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private JockeyRepository jockeyRepository;

    @InjectMocks
    private RaceDetailServiceImpl raceDetailService;

    private RaceDetailSaveRequestDto dto;
    private Horse existingHorse;
    private Race existingRace;
    private RaceDetail mappedEntity;
    private RaceDetailResponseDto responseDto;

    @BeforeEach
    void setUp() {
        dto = RaceDetailSaveRequestDto.builder()
                .raceId("race-001")
                .horseId("horse-001")
                .trainerId("trainer-001")
                .jockeyId("jockey-001")
                .resultNumber(1)
                .build();

        existingHorse = Horse.builder().horseId("horse-001").name("Thunder").build();
        existingRace = Race.builder().raceId("race-001").name("Grand Prix").build();

        mappedEntity = RaceDetail.builder()
                .raceId("race-001")
                .horseId("horse-001")
                .build();

        responseDto = RaceDetailResponseDto.builder()
                .raceId("race-001")
                .horseId("horse-001")
                .build();
    }

    @Test
    @DisplayName("save() — throw DependencyNotFoundException khi Horse không tồn tại")
    void save_shouldThrow_whenHorseNotFound() {
        // Given
        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> raceDetailService.save(dto))
                .isInstanceOf(DependencyNotFoundException.class)
                .hasMessageContaining("horse-001");

        // QUAN TRỌNG: raceDetailRepository.save() KHÔNG được gọi
        verify(raceDetailRepository, never()).save(any());
    }

    @Test
    @DisplayName("save() — throw DependencyNotFoundException khi Race không tồn tại")
    void save_shouldThrow_whenRaceNotFound() {
        // Given
        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.of(existingHorse));
        given(raceRepository.findByRaceId("race-001")).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> raceDetailService.save(dto))
                .isInstanceOf(DependencyNotFoundException.class)
                .hasMessageContaining("race-001");

        verify(raceDetailRepository, never()).save(any());
    }

    @Test
    @DisplayName("save() — throw DependencyNotFoundException khi Trainer được cung cấp nhưng không tồn tại")
    void save_shouldThrow_whenTrainerIdProvidedButNotFound() {
        // Given
        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.of(existingHorse));
        given(raceRepository.findByRaceId("race-001")).willReturn(Optional.of(existingRace));
        given(trainerRepository.findByTrainerId("trainer-001")).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> raceDetailService.save(dto))
                .isInstanceOf(DependencyNotFoundException.class)
                .hasMessageContaining("trainer-001");

        verify(raceDetailRepository, never()).save(any());
    }

    @Test
    @DisplayName("save() — throw DependencyNotFoundException khi Jockey được cung cấp nhưng không tồn tại")
    void save_shouldThrow_whenJockeyIdProvidedButNotFound() {
        // Given
        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.of(existingHorse));
        given(raceRepository.findByRaceId("race-001")).willReturn(Optional.of(existingRace));
        given(trainerRepository.findByTrainerId("trainer-001"))
                .willReturn(Optional.of(Trainer.builder().trainerId("trainer-001").build()));
        given(jockeyRepository.findByJockeyId("jockey-001")).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> raceDetailService.save(dto))
                .isInstanceOf(DependencyNotFoundException.class)
                .hasMessageContaining("jockey-001");

        verify(raceDetailRepository, never()).save(any());
    }

    @Test
    @DisplayName("save() — insert mới khi đủ dependency, set createdAt")
    void save_shouldInsertNew_whenAllDependenciesExist() {
        // Given
        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.of(existingHorse));
        given(raceRepository.findByRaceId("race-001")).willReturn(Optional.of(existingRace));
        given(trainerRepository.findByTrainerId("trainer-001"))
                .willReturn(Optional.of(Trainer.builder().trainerId("trainer-001").build()));
        given(jockeyRepository.findByJockeyId("jockey-001"))
                .willReturn(Optional.of(Jockey.builder().jockeyId("jockey-001").build()));
        given(raceDetailRepository.findByRaceIdAndHorseId("race-001", "horse-001"))
                .willReturn(Optional.empty());
        given(raceDetailMapper.toEntity(dto)).willReturn(mappedEntity);
        given(raceDetailRepository.save(any(RaceDetail.class))).willReturn(mappedEntity);
        given(raceDetailMapper.toAppResponseDto(mappedEntity)).willReturn(responseDto);

        // When
        RaceDetailResponseDto result = raceDetailService.save(dto);

        // Then
        assertThat(result).isNotNull();

        // Verify createdAt được set khi insert mới
        ArgumentCaptor<RaceDetail> captor = ArgumentCaptor.forClass(RaceDetail.class);
        verify(raceDetailRepository).save(captor.capture());
        assertThat(captor.getValue().getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("save() — update khi (raceId, horseId) đã tồn tại, createdAt giữ nguyên")
    void save_shouldUpdate_whenRaceDetailAlreadyExists() {
        // Given
        LocalDateTime originalCreatedAt = LocalDateTime.of(2024, 6, 1, 10, 0);
        RaceDetail existingDetail = RaceDetail.builder()
                .id(50L)
                .raceId("race-001")
                .horseId("horse-001")
                .createdAt(originalCreatedAt)
                .build();

        given(horseRepository.findByHorseId("horse-001")).willReturn(Optional.of(existingHorse));
        given(raceRepository.findByRaceId("race-001")).willReturn(Optional.of(existingRace));
        given(trainerRepository.findByTrainerId("trainer-001"))
                .willReturn(Optional.of(Trainer.builder().trainerId("trainer-001").build()));
        given(jockeyRepository.findByJockeyId("jockey-001"))
                .willReturn(Optional.of(Jockey.builder().jockeyId("jockey-001").build()));
        given(raceDetailRepository.findByRaceIdAndHorseId("race-001", "horse-001"))
                .willReturn(Optional.of(existingDetail));
        given(raceDetailRepository.save(existingDetail)).willReturn(existingDetail);
        given(raceDetailMapper.toAppResponseDto(existingDetail)).willReturn(responseDto);

        // When
        raceDetailService.save(dto);

        // Then — updateEntityFromDto được gọi, toEntity KHÔNG được gọi
        verify(raceDetailMapper).updateEntityFromDto(existingDetail, dto);
        verify(raceDetailMapper, never()).toEntity(any());

        // createdAt giữ nguyên
        ArgumentCaptor<RaceDetail> captor = ArgumentCaptor.forClass(RaceDetail.class);
        verify(raceDetailRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(50L);
        assertThat(captor.getValue().getCreatedAt()).isEqualTo(originalCreatedAt);
    }
}
