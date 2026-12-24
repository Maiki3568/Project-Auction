package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.daugia.entity.DonHang;
import java.util.List;

public interface DonHangRepo extends JpaRepository<DonHang, Integer> {
    List<DonHang> findByMaNguoiMuaOrderByMaDHDesc(Integer maNguoiMua);
    List<DonHang> findAllByOrderByMaDHDesc();

    @Query("SELECT h.maNguoiMua, COUNT(h.maDH) FROM DonHang h GROUP BY h.maNguoiMua")
    List<Object[]> countGroupByMaNguoiMua();
}
