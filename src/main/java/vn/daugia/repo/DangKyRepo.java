package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.DangKy;
import java.util.List;
import java.util.Optional;

public interface DangKyRepo extends JpaRepository<DangKy, Integer> {
    List<DangKy> findByMaNDOrderByThoiDiemDesc(Integer maND);
    Optional<DangKy> findByMaNDAndMaPhien(Integer maND, Integer maPhien);
    List<DangKy> findByMaPhien(Integer maPhien);
}
