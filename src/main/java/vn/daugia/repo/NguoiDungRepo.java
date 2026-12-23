package vn.daugia.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.daugia.entity.NguoiDung;
import java.util.Optional;

public interface NguoiDungRepo extends JpaRepository<NguoiDung, Integer> {
    Optional<NguoiDung> findByTenDN(String tenDN);
    boolean existsByTenDN(String tenDN);
    boolean existsByEmail(String email);
    boolean existsByEmailAndMaNDNot(String email, Integer maND);
}
