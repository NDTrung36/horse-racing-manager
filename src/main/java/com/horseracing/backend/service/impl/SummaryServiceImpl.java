// com/horseracing/backend/service/impl/SummaryServiceImpl.java
package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.web.SummaryRankDto;
import com.horseracing.backend.dto.web.SummaryResultYearDto;
import com.horseracing.backend.entity.SummaryRank;
import com.horseracing.backend.entity.SummaryResultYear;
import com.horseracing.backend.mapper.SummaryMapper;
import com.horseracing.backend.repository.SummaryRankRepository;
import com.horseracing.backend.repository.SummaryResultYearRepository;
import com.horseracing.backend.service.SummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SummaryServiceImpl implements SummaryService {

    private final SummaryResultYearRepository summaryResultYearRepo;
    private final SummaryRankRepository summaryRankRepo;
    private final SummaryMapper summaryMapper;

    // =========================================================================
    // recalculateAll — dùng cho Scheduled job lẫn manual API trigger
    // =========================================================================

    /**
     * Tính lại TOÀN BỘ summary_result_year và summary_rank từ dữ liệu race_detail hiện có.
     * Chiến lược: DELETE ALL → INSERT lại (đơn giản, đảm bảo nhất quán).
     */
    @Override
    @Transactional
    public void recalculateAll() {
        log.info("Bắt đầu tính lại summary_result_year...");
        long start = System.currentTimeMillis();

        // Bước 1: xoá toàn bộ dữ liệu cũ
        summaryResultYearRepo.deleteAllRecords();

        // Bước 2: tính và insert summary_result_year cho 4 loại entity
        int total = 0;
        total += processBatch(summaryResultYearRepo.aggregateForHorse());
        total += processBatch(summaryResultYearRepo.aggregateForJockey());
        total += processBatch(summaryResultYearRepo.aggregateForTrainer());
        total += processBatch(summaryResultYearRepo.aggregateForOwner());

        log.info("Đã tính xong summary_result_year: {} bản ghi trong {}ms",
                total, System.currentTimeMillis() - start);

        // Bước 3: tính summary_rank từ summary_result_year vừa insert
        recalculateSummaryRank();

        // Bước 4: tính rank_of_year (xếp hạng trong cùng năm, gộp cả 2 area)
        recalculateRankOfYear();

        // Bước 5: tính rank_same_year (xếp hạng trong cùng năm + cùng area)
        recalculateRankSameYear();

        // graded_wins / graded_stats: GIỮ NULL — dữ liệu NAR không có race.level (đua địa phương
        // không phân cấp giải), sẽ tính khi bổ sung dữ liệu JRA (trung ương) sau này.

        log.info("Hoàn tất recalculateAll trong {}ms", System.currentTimeMillis() - start);
    }

    /**
     * Chuyển đổi Object[] từ native query → entity SummaryResultYear và batch save.
     * Thứ tự cột: [defineId, defineType, yearNum, areaType,
     *              result1st, result2nd, result3rd, resultOther, totalTimeRace]
     *
     * @return số bản ghi đã lưu
     */
    private int processBatch(List<Object[]> rows) {
        List<SummaryResultYear> entities = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            String defineId = (String) row[0];
            if (defineId == null) {
                // bỏ qua hàng có define_id null
                continue;
            }
            Integer defineType = ((Number) row[1]).intValue();
            Integer yearNum    = ((Number) row[2]).intValue();
            Integer areaType   = ((Number) row[3]).intValue();
            Integer r1st       = ((Number) row[4]).intValue();
            Integer r2nd       = ((Number) row[5]).intValue();
            Integer r3rd       = ((Number) row[6]).intValue();
            Integer rOther     = ((Number) row[7]).intValue();
            Integer totalRace  = ((Number) row[8]).intValue();

            SummaryResultYear entity = SummaryResultYear.builder()
                    .defineId(defineId)
                    .defineType(defineType)
                    .yearNum(yearNum)
                    .areaType(areaType)
                    .result1st(r1st)
                    .result2nd(r2nd)
                    .result3rd(r3rd)
                    .resultOther(rOther)
                    .totalTimeRace(totalRace)
                    .createdAt(LocalDateTime.now())
                    // rankOfYear, rankSameYear, gradedWins, gradedStats: null (tính sau)
                    .build();

            entities.add(entity);
        }
        summaryResultYearRepo.saveAll(entities);
        return entities.size();
    }

    /**
     * Xóa và tính lại summary_rank từ dữ liệu summary_result_year hiện có.
     * Phải gọi SAU khi processBatch hoàn tất (trong cùng transaction).
     */
    private void recalculateSummaryRank() {
        summaryRankRepo.deleteAllRecords();
        List<Object[]> rows = summaryResultYearRepo.aggregateSummaryRank();
        List<SummaryRank> ranks = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            SummaryRank rank = SummaryRank.builder()
                    .type((String) row[0])
                    .winCount(((Number) row[1]).longValue())
                    .thirdCount(((Number) row[2]).longValue())
                    .build();
            ranks.add(rank);
        }
        summaryRankRepo.saveAll(ranks);
        log.info("Đã tính xong summary_rank: {} loại", ranks.size());
    }

    /**
     * Tính và cập nhật rank_of_year vào tất cả records trong summary_result_year.
     * rank_of_year = xếp hạng trong (define_type, year_num) theo tổng result_1st
     * của cả 2 area_type gộp lại.
     *
     * Vì rank_of_year là thuộc tính của entity-trong-năm (không phân biệt area),
     * mỗi nhóm (defineId, defineType, yearNum) có đúng 1 giá trị rank, được ghi
     * vào TẤT CẢ record của nhóm đó (có thể 1 hoặc 2 record tùy entity có
     * tham gia ở 1 hay cả 2 khu vực).
     *
     * Phải gọi SAU khi processBatch() đã hoàn tất.
     */
    private void recalculateRankOfYear() {
        List<Object[]> rows = summaryResultYearRepo.calculateRankOfYear();
        int updated = 0;
        for (Object[] row : rows) {
            String defineId    = (String) row[0];
            Integer defineType = ((Number) row[1]).intValue();
            Integer yearNum    = ((Number) row[2]).intValue();
            Integer rank       = ((Number) row[3]).intValue();
            if (defineId == null) continue;
            // update tất cả record của entity này trong năm đó (cả 2 area_type)
            summaryResultYearRepo.updateRankOfYear(defineId, defineType, yearNum, rank);
            updated++;
        }
        log.info("Đã cập nhật rank_of_year cho {} nhóm (defineId, defineType, yearNum)", updated);
    }

    /**
     * Tính và cập nhật rank_same_year vào tất cả records trong summary_result_year.
     * rank_same_year = xếp hạng trong (define_type, year_num, area_type) theo result_1st.
     * Mỗi record có đúng 1 giá trị rank_same_year riêng.
     *
     * Phải gọi SAU khi processBatch() đã hoàn tất.
     */
    private void recalculateRankSameYear() {
        List<Object[]> rows = summaryResultYearRepo.calculateRankSameYear();
        int updated = 0;
        for (Object[] row : rows) {
            String defineId    = (String) row[0];
            Integer defineType = ((Number) row[1]).intValue();
            Integer yearNum    = ((Number) row[2]).intValue();
            Integer areaType   = ((Number) row[3]).intValue();
            Integer rank       = ((Number) row[4]).intValue();
            if (defineId == null) continue;
            summaryResultYearRepo.updateRankSameYear(
                    defineId, defineType, yearNum, areaType, rank);
            updated++;
        }
        log.info("Đã cập nhật rank_same_year cho {} records", updated);
    }

    // =========================================================================
    // updateForEntity — incremental upsert cho 1 thực thể
    // =========================================================================

    /**
     * Incremental update: upsert thống kê cho 1 thực thể trong 1 năm/khu vực.
     * Dùng khi có race mới được lưu — không cần tính lại toàn bộ.
     */
    @Override
    @Transactional
    public void updateForEntity(String defineId, int defineType, int yearNum, int areaType,
                                 int result1st, int result2nd, int result3rd,
                                 int resultOther, int totalTimeRace) {
        summaryResultYearRepo
                .findByDefineIdAndDefineTypeAndYearNumAndAreaType(
                        defineId, defineType, yearNum, areaType)
                .ifPresentOrElse(
                        existing -> {
                            existing.setResult1st(result1st);
                            existing.setResult2nd(result2nd);
                            existing.setResult3rd(result3rd);
                            existing.setResultOther(resultOther);
                            existing.setTotalTimeRace(totalTimeRace);
                            summaryResultYearRepo.save(existing);
                        },
                        () -> {
                            SummaryResultYear newRecord = SummaryResultYear.builder()
                                    .defineId(defineId)
                                    .defineType(defineType)
                                    .yearNum(yearNum)
                                    .areaType(areaType)
                                    .result1st(result1st)
                                    .result2nd(result2nd)
                                    .result3rd(result3rd)
                                    .resultOther(resultOther)
                                    .totalTimeRace(totalTimeRace)
                                    .createdAt(LocalDateTime.now())
                                    .build();
                            summaryResultYearRepo.save(newRecord);
                        }
                );
    }

    // =========================================================================
    // Query methods — cho Web API
    // =========================================================================

    /**
     * Lấy thống kê theo năm cho 1 thực thể cụ thể.
     * Nếu {@code year} null → trả tất cả năm; nếu có → filter thêm yearNum.
     */
    @Override
    @Transactional(readOnly = true)
    public List<SummaryResultYearDto> getResultYear(String defineId, Integer defineType, Integer year) {
        List<SummaryResultYear> entities;
        if (year != null) {
            entities = summaryResultYearRepo
                    .findByDefineIdAndDefineTypeAndYearNum(defineId, defineType, year);
        } else {
            entities = summaryResultYearRepo
                    .findByDefineIdAndDefineType(defineId, defineType);
        }
        return entities.stream()
                .map(summaryMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Lấy summary rank theo loại entity.
     * Nếu {@code type} null → trả tất cả; nếu có → tìm theo type.
     */
    @Override
    @Transactional(readOnly = true)
    public List<SummaryRankDto> getRank(String type) {
        if (type != null && !type.isBlank()) {
            return summaryRankRepo.findByType(type)
                    .map(summaryMapper::toDto)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        return summaryRankRepo.findAll()
                .stream()
                .map(summaryMapper::toDto)
                .collect(Collectors.toList());
    }
}
