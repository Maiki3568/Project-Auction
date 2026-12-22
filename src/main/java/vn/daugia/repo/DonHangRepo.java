package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.DonHang;
import java.util.List;

public interface DonHangRepo extends JpaRepository<DonHang, Integer> {
    List<DonHang> findByMaNguoiMuaOrderByMaDHDesc(Integer maNguoiMua);
    List<DonHang> findAllByOrderByMaDHDesc();
}
