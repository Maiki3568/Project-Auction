package vn.daugia.config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.daugia.entity.NguoiDung;
import vn.daugia.entity.NhanVien;
import vn.daugia.repo.NguoiDungRepo;
import vn.daugia.repo.NhanVienRepo;

import java.util.Optional;

@Service
public class AuthService implements UserDetailsService {
    private final NhanVienRepo nvRepo;
    private final NguoiDungRepo ndRepo;

    public AuthService(NhanVienRepo nvRepo, NguoiDungRepo ndRepo) {
        this.nvRepo = nvRepo;
        this.ndRepo = ndRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String u) throws UsernameNotFoundException {
        Optional<NhanVien> nv = nvRepo.findByTaiKhoan(u);
        if (nv.isPresent()) {
            NhanVien e = nv.get();
            return new AuthUser(e.getMaNV(), e.getTaiKhoan(), e.getMatKhau(), e.getHoTen(), e.getChucVu(), true);
        }
        Optional<NguoiDung> nd = ndRepo.findByTenDN(u);
        if (nd.isPresent()) {
            NguoiDung e = nd.get();
            return new AuthUser(e.getMaND(), e.getTenDN(), e.getMatKhau(), e.getHoTen(), "USER", false);
        }
        throw new UsernameNotFoundException("Không tìm thấy tài khoản: " + u);
    }
}
