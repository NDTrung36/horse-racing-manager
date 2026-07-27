package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.HorseMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.service.HorseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lớp triển khai (Implementation) các nghiệp vụ liên quan đến Ngựa (Horse).
 */
@Slf4j // Tự động inject logger 'log'
@Service // Khai báo Spring Bean Service
@RequiredArgsConstructor // Tự động inject các biến final qua Constructor
public class HorseServiceImpl implements HorseService {

    private final HorseRepository horseRepository;       // Thao tác DB bảng horse
    private final HorseMapper horseMapper;               // Ánh xạ giữa Entity Horse và các DTO
    private final RaceDetailRepository raceDetailRepository; // Thao tác DB bảng chi tiết giải đua
    private final RaceRepository raceRepository;         // Thao tác DB bảng giải đua
    private final JockeyRepository jockeyRepository;     // Thao tác DB bảng kỵ sĩ

    /**
     * Thêm mới hoặc cập nhật thông tin Ngựa (Upsert logic).
     */
    @Override
    @Transactional // Đảm bảo toàn vẹn dữ liệu
    public HorseResponseDto save(HorseSaveRequestDto dto) {
        // 1. Kiểm tra xem con ngựa đã tồn tại trong hệ thống chưa
        Optional<Horse> existing = horseRepository.findByHorseId(dto.getHorseId());

        Horse horse;
        if (existing.isPresent()) {
            // Đã tồn tại -> Cập nhật dữ liệu mới đè lên entity cũ
            horse = existing.get();
            horseMapper.updateEntityFromDto(horse, dto);
        } else {
            // Chưa tồn tại -> Tạo mới entity từ DTO và gán ngày tạo
            horse = horseMapper.toEntity(dto);
            horse.setCreatedAt(LocalDateTime.now());
        }

        // 2. Lưu xuống Database
        horse = horseRepository.save(horse);

        // 3. Trả về DTO ứng dụng
        return horseMapper.toAppResponseDto(horse);
    }

    /**
     * Tìm thông tin chi tiết Ngựa theo horseId.
     */
    @Override
    @Transactional(readOnly = true) // Tối ưu hiệu năng cho truy vấn read-only
    public com.horseracing.backend.dto.web.HorseResponseDto findByHorseId(String horseId) {
        // Tìm ngựa theo mã horseId, nếu không có thì ném lỗi 404
        Horse horse = horseRepository.findByHorseId(horseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horse không tồn tại với horseId: " + horseId));

        // Ánh xạ sang DTO cho màn hình Web
        return horseMapper.toWebResponseDto(horse);
    }

    /**
     * Lấy lịch sử thi đấu và thống kê thành tích của ngựa.
     */
    @Override
    @Transactional(readOnly = true)
    public HorseHistoryResponseDto getHorseHistory(HorseHistoryRequestDto request) {
        // 1. Kiểm tra sự tồn tại của con ngựa
        Horse horse = horseRepository.findByHorseId(request.getHorseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horse không tồn tại với horseId: " + request.getHorseId()));

        // 2. Xử lý thông tin phân trang (Trang mặc định = 0, Kích thước mặc định = 20)
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // 3. Lấy danh sách các trận đua con ngựa tham gia (có phân trang)
        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByHorseId(request.getHorseId(), pageable);

        // Các biến lưu thông số thống kê
        int firstPlaces = 0, secondPlaces = 0, thirdPlaces = 0;
        double totalEarnings = 0.0;
        List<HorseHistoryResponseDto.HorseHistoryRecordDto> records = new ArrayList<>();

        // 4. Duyệt từng chi tiết trận đua để đếm thành tích & tính tổng tiền thưởng
        for (RaceDetail rd : raceDetailPage.getContent()) {
            // Đếm số lần về nhất, nhì, ba
            if (rd.getResultNumber() != null) {
                if (rd.getResultNumber() == 1) firstPlaces++;
                else if (rd.getResultNumber() == 2) secondPlaces++;
                else if (rd.getResultNumber() == 3) thirdPlaces++;
            }

            // Parse và cộng dồn tiền thưởng (Bỏ qua các ký tự không phải là số)
            if (rd.getPrizeMoney() != null) {
                try {
                    String cleaned = rd.getPrizeMoney().replaceAll("[^0-9.]", "");
                    if (!cleaned.isEmpty()) {
                        totalEarnings += Double.parseDouble(cleaned);
                    }
                } catch (NumberFormatException e) {
                    log.warn("Không thể parse prizeMoney: {} cho raceId={}, horseId={}",
                            rd.getPrizeMoney(), rd.getRaceId(), rd.getHorseId());
                }
            }

            // Lấy thông tin phụ: Tên cuộc đua & Tên kỵ sĩ cưỡi
            Race race = raceRepository.findByRaceId(rd.getRaceId()).orElse(null);
            String jockeyName = rd.getJockeyId() != null
                    ? jockeyRepository.findByJockeyId(rd.getJockeyId())
                            .map(Jockey::getName).orElse(null)
                    : null;

            // Thêm từng bản ghi lịch sử vào danh sách
            records.add(HorseHistoryResponseDto.HorseHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .resultNumber(rd.getResultNumber())
                    .horseNumber(rd.getHorseNumber())
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockeyName)
                    .weight(rd.getWeight())
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // 5. Đóng gói kết quả thống kê tổng hợp và danh sách lịch sử để trả về
        return HorseHistoryResponseDto.builder()
                .horseId(horse.getHorseId())
                .horseName(horse.getName())
                .totalRuns((int) raceDetailPage.getTotalElements()) // Tổng số lượt đua
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .totalEarnings(totalEarnings)
                .historyRecords(records)
                .build();
    }
}

