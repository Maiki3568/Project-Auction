package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.LuotDatGia;
import java.util.Collection;
import java.util.List;

public interface LuotDatGiaRepo extends JpaRepository<LuotDatGia, Integer> {
    List<LuotDatGia> findByMaDKInOrderBySoTienDescThoiDiemDesc(Collection<Integer> maDKs);
}
