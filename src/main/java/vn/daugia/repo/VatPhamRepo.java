package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.VatPham;
import java.util.List;

public interface VatPhamRepo extends JpaRepository<VatPham, Integer> {
    List<VatPham> findAllByOrderByMaVPDesc();
    List<VatPham> findByTrangThaiOrderByMaVPDesc(String trangThai);
}
