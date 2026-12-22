package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.HinhAnh;
import java.util.Collection;
import java.util.List;

public interface HinhAnhRepo extends JpaRepository<HinhAnh, Integer> {
    List<HinhAnh> findByMaVPOrderByMaHAAsc(Integer maVP);
    List<HinhAnh> findByMaVPInOrderByMaHAAsc(Collection<Integer> maVPs);
    void deleteByMaVP(Integer maVP);
}
