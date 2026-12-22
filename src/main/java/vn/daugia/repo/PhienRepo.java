package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.PhienDauGia;
import java.util.Collection;
import java.util.List;

public interface PhienRepo extends JpaRepository<PhienDauGia, Integer> {
    List<PhienDauGia> findAllByOrderByMaPhienDesc();
    List<PhienDauGia> findByMaVPInOrderByMaPhienDesc(Collection<Integer> maVPs);
}
