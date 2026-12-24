package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.daugia.dto.NhanVienForm;
import vn.daugia.entity.NhanVien;
import vn.daugia.repo.NguoiDungRepo;
import vn.daugia.repo.NhanVienRepo;

import java.util.List;
import java.util.Set;

@Service
public class NhanVienService {
    public static final Set<String> VALID_ROLES = Set.of(
            "QUAN_TRI", "DUYET", "GIAM_DINH", "DONG_GOI", "VAN_CHUYEN", "CSKH");

    private final NhanVienRepo nvRepo;
    private final NguoiDungRepo ndRepo;
    private final PasswordEncoder encoder;

    public NhanVienService(NhanVienRepo nvRepo, NguoiDungRepo ndRepo, PasswordEncoder encoder) {
        this.nvRepo = nvRepo;
        this.ndRepo = ndRepo;
        this.encoder = encoder;
    }

    public List<NhanVien> findAll() {
        return nvRepo.findAllByOrderByMaNVAsc();
    }

    public NhanVienForm loadForm(int maNV) {
        NhanVien nv = nvRepo.findById(maNV).orElseThrow(() -> new BizException("Không tìm thấy nhân viên."));
        NhanVienForm f = new NhanVienForm();
        f.setMaNV(nv.getMaNV());
        f.setHoTen(nv.getHoTen());
        f.setTaiKhoan(nv.getTaiKhoan());
        f.setChucVu(nv.getChucVu());
        return f;
    }

    @Transactional
    public void save(NhanVienForm f) {
        String tk = f.getTaiKhoan().trim();
        if (!VALID_ROLES.contains(f.getChucVu())) {
            throw new BizException("Chức vụ không hợp lệ.");
        }
        NhanVien nv;
        if (f.getMaNV() == null) {
            if (nvRepo.existsByTaiKhoan(tk) || ndRepo.existsByTenDN(tk)) {
                throw new BizException("Tài khoản đã tồn tại.");
            }
            if (f.getMatKhau() == null || f.getMatKhau().isBlank() || f.getMatKhau().length() < 6) {
                throw new BizException("Mật khẩu cho nhân viên mới tối thiểu 6 ký tự.");
            }
            nv = new NhanVien();
            nv.setMatKhau(encoder.encode(f.getMatKhau()));
        } else {
            nv = nvRepo.findById(f.getMaNV()).orElseThrow(() -> new BizException("Không tìm thấy nhân viên."));
            if (nvRepo.existsByTaiKhoanAndMaNVNot(tk, nv.getMaNV()) || ndRepo.existsByTenDN(tk)) {
                throw new BizException("Tài khoản đã tồn tại.");
            }
            if ("QUAN_TRI".equals(nv.getChucVu()) && !"QUAN_TRI".equals(f.getChucVu())) {
                List<Integer> adminIds = nvRepo.lockAdminIds();
                if (adminIds.size() <= 1) {
                    throw new BizException("Không thể đổi chức vụ của Quản trị viên duy nhất trong hệ thống.");
                }
            }
            if (f.getMatKhau() != null && !f.getMatKhau().isBlank()) {
                if (f.getMatKhau().length() < 6) {
                    throw new BizException("Mật khẩu tối thiểu 6 ký tự.");
                }
                nv.setMatKhau(encoder.encode(f.getMatKhau()));
            }
        }
        nv.setHoTen(f.getHoTen().trim());
        nv.setTaiKhoan(tk);
        nv.setChucVu(f.getChucVu());
        try {
            nvRepo.save(nv);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }
}
