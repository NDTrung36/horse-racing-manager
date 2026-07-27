package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.entity.Breeder;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.BreederMapper;
import com.horseracing.backend.repository.BreederRepository;
import com.horseracing.backend.service.BreederService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Lớp triển khai (Implementation) các nghiệp vụ quản lý Nhà phối giống (Breeder).
 */
@Service
@RequiredArgsConstructor
public class BreederServiceImpl implements BreederService {

    private final BreederRepository breederRepository; // Repository giao tiếp bảng breeder trong DB
    private final BreederMapper breederMapper;         // Mapper chuyển đổi giữa Entity và DTO

    /**
     * Upsert: Nếu breederId đã tồn tại thì update, nếu chưa thì insert mới.
     * Note: Breeder.createdAt do DB quản lý (DEFAULT value trong DB) nên Service không set thủ công.
     */
    @Override
    @Transactional // Đảm bảo giao dịch (Transaction): Hoàn tác (Rollback) nếu xảy ra lỗi
    public BreederResponseDto save(BreederSaveRequestDto dto) {
        // 1. Kiểm tra xem Nhà phối giống đã có trong DB chưa
        Optional<Breeder> existing = breederRepository.findByBreederId(dto.getBreederId());

        Breeder breeder;
        if (existing.isPresent()) {
            // Đã tồn tại -> Lấy entity ra và ghi đè thông tin mới từ DTO vào
            breeder = existing.get();
            breederMapper.updateEntityFromDto(breeder, dto);
        } else {
            // Chưa tồn tại -> Chuyển DTO thành Entity mới
            breeder = breederMapper.toEntity(dto);
        }

        // 2. Lưu vào CSDL
        breeder = breederRepository.save(breeder);

        // 3. Chuyển sang DTO trả về cho Client
        return breederMapper.toAppResponseDto(breeder);
    }

    /**
     * Tìm kiếm thông tin Nhà phối giống theo mã breederId.
     */
    @Override
    @Transactional(readOnly = true) // Tối ưu hóa truy vấn chỉ đọc
    public BreederResponseDto findByBreederId(String breederId) {
        // Tìm trong DB, nếu không tìm thấy thì ném lỗi ResourceNotFoundException (lỗi 404)
        Breeder breeder = breederRepository.findByBreederId(breederId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Breeder không tồn tại với breederId: " + breederId));

        // Ánh xạ Entity thành DTO trả về
        return breederMapper.toAppResponseDto(breeder);
    }
}

