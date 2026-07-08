package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.entity.Trainer;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.TrainerMapper;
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
@DisplayName("TrainerServiceImpl Unit Tests")
class TrainerServiceImplTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainerMapper trainerMapper;

    @Mock
    private com.horseracing.backend.repository.RaceDetailRepository raceDetailRepository;

    @Mock
    private com.horseracing.backend.repository.RaceRepository raceRepository;

    @Mock
    private com.horseracing.backend.repository.HorseRepository horseRepository;

    @Mock
    private com.horseracing.backend.repository.JockeyRepository jockeyRepository;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    private TrainerSaveRequestDto saveRequestDto;
    private Trainer mappedEntity;
    private TrainerResponseDto responseDto;

    @BeforeEach
    void setUp() {
        saveRequestDto = TrainerSaveRequestDto.builder()
                .trainerId("trainer-001")
                .name("Nguyen Van A")
                .build();

        mappedEntity = Trainer.builder()
                .trainerId("trainer-001")
                .name("Nguyen Van A")
                .build();

        responseDto = TrainerResponseDto.builder()
                .trainerId("trainer-001")
                .name("Nguyen Van A")
                .build();
    }

    @Test
    @DisplayName("save() — insert mới khi trainerId chưa tồn tại")
    void save_shouldInsertNew_whenTrainerIdNotExist() {
        // Given
        given(trainerRepository.findByTrainerId("trainer-001")).willReturn(Optional.empty());
        given(trainerMapper.toEntity(saveRequestDto)).willReturn(mappedEntity);
        given(trainerRepository.save(any(Trainer.class))).willReturn(mappedEntity);
        given(trainerMapper.toAppResponseDto(mappedEntity)).willReturn(responseDto);

        // When
        TrainerResponseDto result = trainerService.save(saveRequestDto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTrainerId()).isEqualTo("trainer-001");

        // Verify entity được save với createdAt được set
        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerRepository).save(captor.capture());
        assertThat(captor.getValue().getCreatedAt()).isNotNull();

        // Verify mapper.updateEntityFromDto không được gọi (là insert mới)
        verify(trainerMapper, never()).updateEntityFromDto(any(), any());
    }

    @Test
    @DisplayName("save() — update khi trainerId đã tồn tại, id và createdAt giữ nguyên")
    void save_shouldUpdate_whenTrainerIdExists() {
        // Given
        LocalDateTime originalCreatedAt = LocalDateTime.of(2024, 1, 1, 0, 0);
        Trainer existingTrainer = Trainer.builder()
                .id(99L)
                .trainerId("trainer-001")
                .name("Old Name")
                .createdAt(originalCreatedAt)
                .build();

        given(trainerRepository.findByTrainerId("trainer-001")).willReturn(Optional.of(existingTrainer));
        given(trainerRepository.save(existingTrainer)).willReturn(existingTrainer);
        given(trainerMapper.toAppResponseDto(existingTrainer)).willReturn(responseDto);

        // When
        trainerService.save(saveRequestDto);

        // Then — updateEntityFromDto được gọi, toEntity KHÔNG được gọi
        verify(trainerMapper).updateEntityFromDto(existingTrainer, saveRequestDto);
        verify(trainerMapper, never()).toEntity(any());

        // Verify save được gọi với entity có id và createdAt giữ nguyên
        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(trainerRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(99L);
        assertThat(captor.getValue().getCreatedAt()).isEqualTo(originalCreatedAt);
    }

    @Test
    @DisplayName("findByTrainerId() — throw ResourceNotFoundException khi không tìm thấy")
    void findByTrainerId_shouldThrow_whenNotFound() {
        // Given
        given(trainerRepository.findByTrainerId("non-existent")).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> trainerService.findByTrainerId("non-existent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("non-existent");
    }
}
