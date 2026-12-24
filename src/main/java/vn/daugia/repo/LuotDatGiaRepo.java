package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.daugia.entity.LuotDatGia;
import java.util.Collection;
import java.util.List;

public interface LuotDatGiaRepo extends JpaRepository<LuotDatGia, Integer> {
    List<LuotDatGia> findByMaDKInOrderBySoTienDescThoiDiemDesc(Collection<Integer> maDKs);

    @Query("SELECT d.maPhien, COUNT(l.maLuot) FROM LuotDatGia l, DangKy d WHERE l.maDK = d.maDK AND d.maPhien IN :phienIds GROUP BY d.maPhien")
    List<Object[]> countByPhienIds(@Param("phienIds") Collection<Integer> phienIds);
}
