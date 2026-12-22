package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.DanhMuc;
import java.util.List;

public interface DanhMucRepo extends JpaRepository<DanhMuc, Integer> {
    List<DanhMuc> findAllByOrderByMaDMAsc();
    boolean existsByTenDM(String tenDM);
    boolean existsByTenDMAndMaDMNot(String tenDM, Integer maDM);
}
