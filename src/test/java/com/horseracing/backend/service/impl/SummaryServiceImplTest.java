package com.horseracing.backend.service.impl;

import com.horseracing.backend.entity.SummaryRank;
import com.horseracing.backend.entity.SummaryResultYear;
import com.horseracing.backend.mapper.SummaryMapper;
import com.horseracing.backend.repository.SummaryRankRepository;
import com.horseracing.backend.repository.SummaryResultYearRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SummaryServiceImpl Unit Tests")
class SummaryServiceImplTest {

    @Mock
    private SummaryResultYearRepository summaryResultYearRepo;

    @Mock
    private SummaryRankRepository summaryRankRepo;

    @Mock
    private SummaryMapper summaryMapper;

    @InjectMocks
    private SummaryServiceImpl summaryService;

    // =========================================================================
    // Helpers — tạo Object[] giả lập native query result
    // Thứ tự: [defineId, defineType, yearNum, areaType,
    //          result1st, result2nd, result3rd, resultOther, totalTimeRace]
    // =========================================================================
    private Object[] row(String defineId, int defineType, int year, int area,
                         int r1, int r2, int r3, int rOther, int total) {
        return new Object[]{defineId, defineType, year, area, r1, r2, r3, rOther, total};
    }

    private Object[] rankRow(String type, long winCount, long thirdCount) {
        return new Object[]{type, winCount, thirdCount};
    }

    // =========================================================================
    // Test 1: recalculateAll — verify deleteAllRecords và saveAll được gọi đúng
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — gọi deleteAllRecords() trên cả 2 repo, saveAll ≥ 4 lần cho 4 entity types")
    void recalculateAll_shouldCallDeleteAllAndSaveAll_forAllFourEntityTypes() {
        // Given — mỗi aggregate trả 1 row hợp lệ
        // Dùng new ArrayList<> thay vì List.of() vì Java không infer được Object[] trong List.of()
        List<Object[]> horseRows   = new java.util.ArrayList<>();
        horseRows.add(row("H001", 1, 2026, 0, 5, 3, 2, 10, 20));
        List<Object[]> jockeyRows  = new java.util.ArrayList<>();
        jockeyRows.add(row("J001", 2, 2026, 1, 3, 2, 1, 5, 11));
        List<Object[]> trainerRows = new java.util.ArrayList<>();
        trainerRows.add(row("T001", 3, 2026, 0, 2, 4, 3, 7, 16));
        List<Object[]> ownerRows   = new java.util.ArrayList<>();
        ownerRows.add(row("O001", 4, 2026, 1, 6, 2, 1, 3, 12));
        List<Object[]> rankRows    = new java.util.ArrayList<>();
        rankRows.add(rankRow("horse", 5L, 10L));

        given(summaryResultYearRepo.aggregateForHorse()).willReturn(horseRows);
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(jockeyRows);
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(trainerRows);
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(ownerRows);
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(rankRows);
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then — deleteAllRecords trên cả 2 repo phải được gọi đúng 1 lần
        verify(summaryResultYearRepo, times(1)).deleteAllRecords();
        verify(summaryRankRepo, times(1)).deleteAllRecords();

        // saveAll phải được gọi đúng 4 lần (horse/jockey/trainer/owner)
        verify(summaryResultYearRepo, times(4)).saveAll(anyList());

        // summaryRankRepo.saveAll gọi 1 lần cho summary_rank
        verify(summaryRankRepo, times(1)).saveAll(anyList());
    }

    // =========================================================================
    // Test 2: processBatch — bỏ qua row có defineId = null
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — bỏ qua row có defineId null, không save entity đó")
    void processBatch_shouldSkipRowsWithNullDefineId() {
        // Given — row đầu defineId null, row sau hợp lệ
        // Dùng new ArrayList<> thay vì List.of() vì Java không infer được Object[] trong List.of()
        List<Object[]> rows = new java.util.ArrayList<>();
        rows.add(row(null, 1, 2026, 0, 1, 0, 0, 5, 6));   // phải bỏ qua
        rows.add(row("H001", 1, 2026, 0, 3, 1, 1, 2, 7)); // hợp lệ
        given(summaryResultYearRepo.aggregateForHorse()).willReturn(rows);
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then — chỉ 1 entity hợp lệ được save (null row bị loại)
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<SummaryResultYear>> captor =
                ArgumentCaptor.forClass(List.class);

        // lấy lần gọi saveAll đầu tiên (horse batch)
        verify(summaryResultYearRepo, atLeastOnce()).saveAll(captor.capture());
        List<SummaryResultYear> savedList = captor.getAllValues().stream()
                .filter(l -> !l.isEmpty())
                .findFirst()
                .orElse(Collections.emptyList());

        assertThat(savedList).hasSize(1);
        assertThat(savedList.get(0).getDefineId()).isEqualTo("H001");
    }

    // =========================================================================
    // Test 3: updateForEntity — update khi record đã tồn tại
    // =========================================================================

    @Test
    @DisplayName("updateForEntity() — cập nhật record hiện có khi tìm thấy theo unique key")
    void updateForEntity_shouldUpdate_whenRecordExists() {
        // Given
        SummaryResultYear existing = SummaryResultYear.builder()
                .id(10L)
                .defineId("J001")
                .defineType(2)
                .yearNum(2026)
                .areaType(1)
                .result1st(1)
                .result2nd(0)
                .result3rd(0)
                .resultOther(3)
                .totalTimeRace(4)
                .build();

        given(summaryResultYearRepo.findByDefineIdAndDefineTypeAndYearNumAndAreaType(
                "J001", 2, 2026, 1)).willReturn(Optional.of(existing));
        given(summaryResultYearRepo.save(existing)).willReturn(existing);

        // When — giá trị mới
        summaryService.updateForEntity("J001", 2, 2026, 1, 3, 1, 1, 5, 10);

        // Then — save được gọi với giá trị mới
        ArgumentCaptor<SummaryResultYear> captor =
                ArgumentCaptor.forClass(SummaryResultYear.class);
        verify(summaryResultYearRepo).save(captor.capture());

        SummaryResultYear saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(10L);           // id giữ nguyên
        assertThat(saved.getResult1st()).isEqualTo(3);      // cập nhật
        assertThat(saved.getTotalTimeRace()).isEqualTo(10); // cập nhật
    }

    // =========================================================================
    // Test 4: updateForEntity — insert mới khi chưa tồn tại
    // =========================================================================

    @Test
    @DisplayName("updateForEntity() — insert record mới khi không tìm thấy theo unique key")
    void updateForEntity_shouldInsert_whenRecordNotExists() {
        // Given
        given(summaryResultYearRepo.findByDefineIdAndDefineTypeAndYearNumAndAreaType(
                "T001", 3, 2025, 0)).willReturn(Optional.empty());
        given(summaryResultYearRepo.save(any(SummaryResultYear.class)))
                .willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.updateForEntity("T001", 3, 2025, 0, 2, 1, 0, 4, 7);

        // Then — save được gọi với entity mới, createdAt được set
        ArgumentCaptor<SummaryResultYear> captor =
                ArgumentCaptor.forClass(SummaryResultYear.class);
        verify(summaryResultYearRepo).save(captor.capture());

        SummaryResultYear saved = captor.getValue();
        assertThat(saved.getId()).isNull();                   // entity mới, chưa có id
        assertThat(saved.getDefineId()).isEqualTo("T001");
        assertThat(saved.getDefineType()).isEqualTo(3);
        assertThat(saved.getYearNum()).isEqualTo(2025);
        assertThat(saved.getAreaType()).isEqualTo(0);
        assertThat(saved.getResult1st()).isEqualTo(2);
        assertThat(saved.getTotalTimeRace()).isEqualTo(7);
        assertThat(saved.getCreatedAt()).isNotNull();         // createdAt phải được set
    }

    // =========================================================================
    // Test 5: getRank — trả tất cả khi type null
    // =========================================================================

    @Test
    @DisplayName("getRank() — trả tất cả khi type = null")
    void getRank_shouldReturnAll_whenTypeIsNull() {
        // Given
        List<SummaryRank> all = List.of(
                SummaryRank.builder().type("horse").winCount(10L).thirdCount(25L).build(),
                SummaryRank.builder().type("jockey").winCount(8L).thirdCount(20L).build()
        );
        given(summaryRankRepo.findAll()).willReturn(all);
        given(summaryMapper.toDto(any(SummaryRank.class))).willReturn(new com.horseracing.backend.dto.web.SummaryRankDto());

        // When
        var result = summaryService.getRank(null);

        // Then
        verify(summaryRankRepo).findAll();
        verify(summaryRankRepo, never()).findByType(anyString());
        assertThat(result).hasSize(2);
    }

    // =========================================================================
    // Test 6: getRank — tìm theo type khi có type cụ thể
    // =========================================================================

    @Test
    @DisplayName("getRank() — tìm theo type cụ thể khi type != null")
    void getRank_shouldFindByType_whenTypeProvided() {
        // Given
        SummaryRank rank = SummaryRank.builder()
                .type("jockey").winCount(5L).thirdCount(12L).build();
        com.horseracing.backend.dto.web.SummaryRankDto rankDto =
                com.horseracing.backend.dto.web.SummaryRankDto.builder()
                        .type("jockey").winCount(5L).thirdCount(12L).build();

        given(summaryRankRepo.findByType("jockey")).willReturn(Optional.of(rank));
        given(summaryMapper.toDto(rank)).willReturn(rankDto); // mapper phải được stub

        // When
        var result = summaryService.getRank("jockey");

        // Then
        verify(summaryRankRepo).findByType("jockey");
        verify(summaryRankRepo, never()).findAll();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo("jockey");
    }

    // =========================================================================
    // Test 7: recalculateAll — verify cả 2 rank method được gọi
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — gọi calculateRankOfYear và calculateRankSameYear sau processBatch")
    void recalculateAll_shouldCallRankMethods_afterProcessBatch() {
        // Given
        given(summaryResultYearRepo.aggregateForHorse()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(Collections.emptyList());
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then — cả 2 rank method được gọi đúng 1 lần
        verify(summaryResultYearRepo).calculateRankOfYear();
        verify(summaryResultYearRepo).calculateRankSameYear();
    }

    // =========================================================================
    // Test 8: recalculateRankOfYear — cập nhật đúng rank cho từng nhóm
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — gọi updateRankOfYear đúng cho từng nhóm (defineId, defineType, yearNum)")
    void recalculateRankOfYear_shouldUpdateAllRowsFromQuery() {
        // Given — 2 jockey trong năm 2026 với rank khác nhau
        Object[] row1 = {"05534", 2, 2026, 1L}; // rank 1
        Object[] row2 = {"05723", 2, 2026, 2L}; // rank 2
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(List.of(row1, row2));
        given(summaryResultYearRepo.aggregateForHorse()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(Collections.emptyList());
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then — updateRankOfYear được gọi đúng cho từng nhóm
        verify(summaryResultYearRepo).updateRankOfYear("05534", 2, 2026, 1);
        verify(summaryResultYearRepo).updateRankOfYear("05723", 2, 2026, 2);
    }

    // =========================================================================
    // Test 9: recalculateRankSameYear — cập nhật rank cho từng record
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — gọi updateRankSameYear đúng cho từng record")
    void recalculateRankSameYear_shouldUpdateEachRecordWithItsRank() {
        // Given — 2 horse trong năm 2026 area_type=1 với rank khác nhau
        Object[] row1 = {"2024103830", 1, 2026, 1, 1L}; // rank 1 trong local
        Object[] row2 = {"2024105943", 1, 2026, 1, 2L}; // rank 2 trong local
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(List.of(row1, row2));
        given(summaryResultYearRepo.aggregateForHorse()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(Collections.emptyList());
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then
        verify(summaryResultYearRepo).updateRankSameYear("2024103830", 1, 2026, 1, 1);
        verify(summaryResultYearRepo).updateRankSameYear("2024105943", 1, 2026, 1, 2);
    }

    // =========================================================================
    // Test 10: null defineId bị bỏ qua trong recalculateRankOfYear
    // =========================================================================

    @Test
    @DisplayName("recalculateAll() — bỏ qua row có defineId null trong calculateRankOfYear")
    void recalculateRankOfYear_shouldSkipRowsWithNullDefineId() {
        // Given
        List<Object[]> nullRows = new java.util.ArrayList<>();
        nullRows.add(new Object[]{null, 2, 2026, 1L}); // defineId null → bỏ qua
        given(summaryResultYearRepo.calculateRankOfYear()).willReturn(nullRows);
        given(summaryResultYearRepo.aggregateForHorse()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForJockey()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForTrainer()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateForOwner()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.aggregateSummaryRank()).willReturn(Collections.emptyList());
        given(summaryResultYearRepo.calculateRankSameYear()).willReturn(Collections.emptyList());
        given(summaryRankRepo.saveAll(anyList())).willAnswer(inv -> inv.getArgument(0));

        // When
        summaryService.recalculateAll();

        // Then — updateRankOfYear không được gọi cho null defineId
        verify(summaryResultYearRepo, never()).updateRankOfYear(any(), any(), any(), any());
    }
}
