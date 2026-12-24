package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.ThanhToan;
import java.util.Collection;
import java.util.List;

public interface ThanhToanRepo extends JpaRepository<ThanhToan, Integer> {
    List<ThanhToan> findByMaDKIn(Collection<Integer> maDKs);
    List<ThanhToan> findByMaDKOrderByMaTTDesc(Integer maDK);
    List<ThanhToan> findByMaDKInOrderByMaTTDesc(Collection<Integer> maDKs);
    List<ThanhToan> findByMaDHIn(Collection<Integer> maDHs);
}
