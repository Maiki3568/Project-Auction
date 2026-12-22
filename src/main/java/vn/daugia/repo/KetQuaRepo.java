package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.KetQua;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KetQuaRepo extends JpaRepository<KetQua, Integer> {
    Optional<KetQua> findByMaPhien(Integer maPhien);
    List<KetQua> findByMaKQIn(Collection<Integer> maKQs);
}
