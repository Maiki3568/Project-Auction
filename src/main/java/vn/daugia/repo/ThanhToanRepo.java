package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.ThanhToan;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ThanhToanRepo extends JpaRepository<ThanhToan, Integer> {
    List<ThanhToan> findByMaDKIn(Collection<Integer> maDKs);
    Optional<ThanhToan> findByMaDK(Integer maDK);
    List<ThanhToan> findByMaDHIn(Collection<Integer> maDHs);
}
