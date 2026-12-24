package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.daugia.entity.DangKy;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DangKyRepo extends JpaRepository<DangKy, Integer> {
    List<DangKy> findByMaNDOrderByThoiDiemDesc(Integer maND);
    Optional<DangKy> findByMaNDAndMaPhien(Integer maND, Integer maPhien);
    List<DangKy> findByMaPhien(Integer maPhien);
    List<DangKy> findByMaPhienIn(Collection<Integer> maPhiens);

    @Query("SELECT d.maND, COUNT(d.maDK) FROM DangKy d GROUP BY d.maND")
    List<Object[]> countGroupByMaND();
}
