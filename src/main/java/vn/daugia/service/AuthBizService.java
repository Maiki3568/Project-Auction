package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.daugia.dto.RegisterForm;
import vn.daugia.entity.NguoiDung;
import vn.daugia.repo.NguoiDungRepo;
import vn.daugia.repo.NhanVienRepo;

@Service
public class AuthBizService {
    private final NguoiDungRepo ndRepo;
    private final NhanVienRepo nvRepo;
    private final PasswordEncoder encoder;

    public AuthBizService(NguoiDungRepo ndRepo, NhanVienRepo nvRepo, PasswordEncoder encoder) {
        this.ndRepo = ndRepo;
        this.nvRepo = nvRepo;
        this.encoder = encoder;
    }

    public void register(RegisterForm f) {
        String u = f.getTenDN().trim();
        String em = f.getEmail().trim();
        if (ndRepo.existsByTenDN(u) || nvRepo.existsByTaiKhoan(u)) {
            throw new BizException("Tên đăng nhập đã tồn tại.");
        }
        if (ndRepo.existsByEmail(em)) {
            throw new BizException("Email đã được sử dụng.");
        }
        NguoiDung nd = new NguoiDung();
        nd.setTenDN(u);
        nd.setMatKhau(encoder.encode(f.getMatKhau()));
        nd.setEmail(em);
        nd.setHoTen(f.getHoTen().trim());
        nd.setSdt(f.getSdt().trim());
        nd.setDiaChi(f.getDiaChi().trim());
        try {
            ndRepo.save(nd);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }
}
