package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.daugia.entity.NhanVien;
import java.util.List;
import java.util.Optional;

public interface NhanVienRepo extends JpaRepository<NhanVien, Integer> {
    Optional<NhanVien> findByTaiKhoan(String taiKhoan);
    boolean existsByTaiKhoan(String taiKhoan);
    boolean existsByTaiKhoanAndMaNVNot(String taiKhoan, Integer maNV);
    List<NhanVien> findAllByOrderByMaNVAsc();

    @Query(value = "SELECT MaNV FROM NhanVien WITH (UPDLOCK, HOLDLOCK) WHERE ChucVu = 'QUAN_TRI'", nativeQuery = true)
    List<Integer> lockAdminIds();
}
