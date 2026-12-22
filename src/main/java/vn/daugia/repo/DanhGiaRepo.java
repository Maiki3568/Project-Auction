package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.DanhGia;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DanhGiaRepo extends JpaRepository<DanhGia, Integer> {
    Optional<DanhGia> findByMaDH(Integer maDH);
    List<DanhGia> findByMaDHIn(Collection<Integer> maDHs);
    boolean existsByMaDH(Integer maDH);
    List<DanhGia> findAllByOrderByMaDGDesc();
}
