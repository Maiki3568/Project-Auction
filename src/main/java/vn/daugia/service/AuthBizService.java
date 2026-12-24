package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.PasswordForm;
import vn.daugia.dto.ProfileForm;
import vn.daugia.dto.RegisterForm;
import vn.daugia.entity.NguoiDung;
import vn.daugia.entity.NhanVien;
import vn.daugia.repo.DangKyRepo;
import vn.daugia.repo.DanhGiaRepo;
import vn.daugia.repo.DonHangRepo;
import vn.daugia.repo.NguoiDungRepo;
import vn.daugia.repo.NhanVienRepo;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthBizService {
    public record CustomerRow(NguoiDung nd, int soPhienDK, int soDonHang) {}

    private final NguoiDungRepo ndRepo;
    private final NhanVienRepo nvRepo;
    private final DangKyRepo dkRepo;
    private final DonHangRepo dhRepo;
    private final DanhGiaRepo dgRepo;
    private final PasswordEncoder encoder;

    public AuthBizService(NguoiDungRepo ndRepo, NhanVienRepo nvRepo, DangKyRepo dkRepo,
                          DonHangRepo dhRepo, DanhGiaRepo dgRepo, PasswordEncoder encoder) {
        this.ndRepo = ndRepo;
        this.nvRepo = nvRepo;
        this.dkRepo = dkRepo;
        this.dhRepo = dhRepo;
        this.dgRepo = dgRepo;
        this.encoder = encoder;
    }

    public NguoiDung getNguoiDung(int maND) {
        return ndRepo.findById(maND).orElseThrow(() -> new BizException("Không tìm thấy người dùng."));
    }

    public NhanVien getNhanVien(int maNV) {
        return nvRepo.findById(maNV).orElseThrow(() -> new BizException("Không tìm thấy nhân viên."));
    }

    public NguoiDung updateProfile(int maND, ProfileForm f) {
        NguoiDung nd = getNguoiDung(maND);
        String em = f.getEmail().trim();
        if (ndRepo.existsByEmailAndMaNDNot(em, maND)) {
            throw new BizException("Email này đã được tài khoản khác sử dụng.");
        }
        nd.setHoTen(f.getHoTen().trim());
        nd.setEmail(em);
        nd.setSdt(f.getSdt().trim());
        nd.setDiaChi(f.getDiaChi().trim());
        try {
            return ndRepo.save(nd);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }

    public void changePassword(AuthUser me, PasswordForm f) {
        if (!f.getMatKhauMoi().equals(f.getXacNhan())) {
            throw new BizException("Mật khẩu xác nhận không khớp.");
        }
        if (me.isStaff()) {
            NhanVien nv = getNhanVien(me.getId());
            if (!encoder.matches(f.getMatKhauCu(), nv.getMatKhau())) {
                throw new BizException("Mật khẩu hiện tại không đúng.");
            }
            nv.setMatKhau(encoder.encode(f.getMatKhauMoi()));
            nvRepo.save(nv);
        } else {
            NguoiDung nd = getNguoiDung(me.getId());
            if (!encoder.matches(f.getMatKhauCu(), nd.getMatKhau())) {
                throw new BizException("Mật khẩu hiện tại không đúng.");
            }
            nd.setMatKhau(encoder.encode(f.getMatKhauMoi()));
            ndRepo.save(nd);
        }
    }

    public List<CustomerRow> listCustomers() {
        List<NguoiDung> users = ndRepo.findAll();
        if (users.isEmpty()) return List.of();
        java.util.Map<Integer, Integer> dkCounts = new java.util.HashMap<>();
        for (Object[] row : dkRepo.countGroupByMaND()) {
            dkCounts.put((Integer) row[0], ((Number) row[1]).intValue());
        }
        java.util.Map<Integer, Integer> dhCounts = new java.util.HashMap<>();
        for (Object[] row : dhRepo.countGroupByMaNguoiMua()) {
            dhCounts.put((Integer) row[0], ((Number) row[1]).intValue());
        }
        List<CustomerRow> rows = new ArrayList<>();
        for (NguoiDung u : users) {
            rows.add(new CustomerRow(u,
                    dkCounts.getOrDefault(u.getMaND(), 0),
                    dhCounts.getOrDefault(u.getMaND(), 0)));
        }
        return rows;
    }

    public long countUsers() { return ndRepo.count(); }
    public long countReviews() { return dgRepo.count(); }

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
