package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.daugia.dto.GiamDinhForm;
import vn.daugia.dto.VatPhamForm;
import vn.daugia.entity.DanhMuc;
import vn.daugia.entity.HinhAnh;
import vn.daugia.entity.NhanVien;
import vn.daugia.entity.VatPham;
import vn.daugia.repo.DanhMucRepo;
import vn.daugia.repo.HinhAnhRepo;
import vn.daugia.repo.NhanVienRepo;
import vn.daugia.repo.VatPhamRepo;

import java.util.*;

@Service
public class VatPhamService {
    public record View(VatPham vp, String tenDM, String tenNVDuyet, List<String> anh) {
        public String anhChinh() {
            return anh.isEmpty() ? "/img/default.svg" : anh.get(0);
        }
        public boolean canEditAdmin() {
            return !"DANG_DAU_GIA".equals(vp.getTrangThai()) && !"DA_BAN".equals(vp.getTrangThai());
        }
        public boolean canGiamDinh() {
            return "CHO_DUYET".equals(vp.getTrangThai());
        }
    }

    private final VatPhamRepo vpRepo;
    private final HinhAnhRepo haRepo;
    private final DanhMucRepo dmRepo;
    private final NhanVienRepo nvRepo;

    public VatPhamService(VatPhamRepo vpRepo, HinhAnhRepo haRepo, DanhMucRepo dmRepo, NhanVienRepo nvRepo) {
        this.vpRepo = vpRepo;
        this.haRepo = haRepo;
        this.dmRepo = dmRepo;
        this.nvRepo = nvRepo;
    }

    public List<View> listAll() {
        List<VatPham> list = vpRepo.findAllByOrderByMaVPDesc();
        Map<Integer, String> dmMap = new HashMap<>();
        for (DanhMuc d : dmRepo.findAll()) dmMap.put(d.getMaDM(), d.getTenDM());
        Map<Integer, String> nvMap = new HashMap<>();
        for (NhanVien n : nvRepo.findAll()) nvMap.put(n.getMaNV(), n.getHoTen());
        Map<Integer, List<String>> imgMap = new HashMap<>();
        if (!list.isEmpty()) {
            List<Integer> ids = list.stream().map(VatPham::getMaVP).toList();
            for (HinhAnh h : haRepo.findByMaVPInOrderByMaHAAsc(ids)) {
                imgMap.computeIfAbsent(h.getMaVP(), k -> new ArrayList<>()).add(h.getDuongDan());
            }
        }
        return list.stream()
                .map(v -> new View(v, dmMap.getOrDefault(v.getMaDM(), ""),
                        v.getMaNVDuyet() != null ? nvMap.getOrDefault(v.getMaNVDuyet(), "") : null,
                        imgMap.getOrDefault(v.getMaVP(), List.of())))
                .toList();
    }

    public List<VatPham> findSanSang() {
        return vpRepo.findByTrangThaiOrderByMaVPDesc("SAN_SANG");
    }

    public VatPhamForm loadForm(int maVP) {
        VatPham vp = vpRepo.findById(maVP).orElseThrow(() -> new BizException("Không tìm thấy vật phẩm."));
        VatPhamForm f = new VatPhamForm();
        f.setMaVP(vp.getMaVP());
        f.setTenVP(vp.getTenVP());
        f.setMoTa(vp.getMoTa());
        f.setNienDai(vp.getNienDai());
        f.setTinhTrang(vp.getTinhTrang());
        f.setMaDM(vp.getMaDM());
        List<String> urls = haRepo.findByMaVPOrderByMaHAAsc(maVP).stream().map(HinhAnh::getDuongDan).toList();
        f.setDsAnh(String.join("\n", urls));
        return f;
    }

    public VatPham findById(int maVP) {
        return vpRepo.findById(maVP).orElseThrow(() -> new BizException("Không tìm thấy vật phẩm."));
    }

    @Transactional
    public void saveByAdmin(VatPhamForm f) {
        if (!dmRepo.existsById(f.getMaDM())) {
            throw new BizException("Danh mục không tồn tại.");
        }
        VatPham vp;
        if (f.getMaVP() == null) {
            vp = new VatPham();
            vp.setTrangThai("CHO_DUYET");
            vp.setMaNVDuyet(null);
        } else {
            vp = vpRepo.findById(f.getMaVP()).orElseThrow(() -> new BizException("Không tìm thấy vật phẩm."));
            if ("DANG_DAU_GIA".equals(vp.getTrangThai()) || "DA_BAN".equals(vp.getTrangThai())) {
                throw new BizException("Không thể sửa vật phẩm đang đấu giá hoặc đã bán.");
            }
        }
        vp.setTenVP(f.getTenVP().trim());
        vp.setMoTa(trimOrNull(f.getMoTa()));
        vp.setNienDai(trimOrNull(f.getNienDai()));
        vp.setTinhTrang(trimOrNull(f.getTinhTrang()));
        vp.setMaDM(f.getMaDM());
        try {
            vp = vpRepo.saveAndFlush(vp);
            if (f.getDsAnh() != null) {
                haRepo.deleteByMaVP(vp.getMaVP());
                haRepo.flush();
                String[] lines = f.getDsAnh().split("\\r?\\n");
                for (String line : lines) {
                    String url = line.trim();
                    if (!url.isEmpty()) {
                        if (url.length() > 500) {
                            throw new BizException("Đường dẫn ảnh tối đa 500 ký tự.");
                        }
                        HinhAnh ha = new HinhAnh();
                        ha.setMaVP(vp.getMaVP());
                        ha.setDuongDan(url);
                        haRepo.save(ha);
                    }
                }
            }
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }

    public void updateGiamDinh(int maVP, GiamDinhForm f) {
        VatPham vp = vpRepo.findById(maVP).orElseThrow(() -> new BizException("Không tìm thấy vật phẩm."));
        if (!"CHO_DUYET".equals(vp.getTrangThai())) {
            throw new BizException("Chỉ được cập nhật giám định khi vật phẩm ở trạng thái Chờ duyệt.");
        }
        vp.setNienDai(trimOrNull(f.getNienDai()));
        vp.setTinhTrang(trimOrNull(f.getTinhTrang()));
        try {
            vpRepo.save(vp);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
