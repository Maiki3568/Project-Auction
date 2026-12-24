package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.daugia.dto.GiamDinhForm;
import vn.daugia.dto.VatPhamForm;
import vn.daugia.entity.DanhMuc;
import vn.daugia.entity.HinhAnh;
import vn.daugia.entity.NhanVien;
import vn.daugia.entity.PhienDauGia;
import vn.daugia.entity.VatPham;
import vn.daugia.repo.DanhMucRepo;
import vn.daugia.repo.HinhAnhRepo;
import vn.daugia.repo.NhanVienRepo;
import vn.daugia.repo.PhienRepo;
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

    public record PublicDetail(VatPham vp, String tenDM, String tenNVDuyet, List<String> anh, List<PhienDauGia> sessions) {
        public String anhChinh() {
            return anh.isEmpty() ? "/img/default.svg" : anh.get(0);
        }
        public PhienDauGia activeSession() {
            return sessions.stream()
                    .filter(p -> "DANG_DIEN_RA".equals(p.getTrangThai()) || "CHUA_DIEN_RA".equals(p.getTrangThai()))
                    .findFirst().orElse(null);
        }
    }

    private final VatPhamRepo vpRepo;
    private final HinhAnhRepo haRepo;
    private final DanhMucRepo dmRepo;
    private final NhanVienRepo nvRepo;
    private final PhienRepo phienRepo;
    private final DanhMucService dmService;

    public VatPhamService(VatPhamRepo vpRepo, HinhAnhRepo haRepo, DanhMucRepo dmRepo,
                          NhanVienRepo nvRepo, PhienRepo phienRepo, DanhMucService dmService) {
        this.vpRepo = vpRepo;
        this.haRepo = haRepo;
        this.dmRepo = dmRepo;
        this.nvRepo = nvRepo;
        this.phienRepo = phienRepo;
        this.dmService = dmService;
    }

    public List<View> listPublic() {
        return listAll().stream()
                .filter(v -> !"CHO_DUYET".equals(v.vp().getTrangThai()))
                .map(v -> new View(v.vp(), v.tenDM(), null, v.anh()))
                .toList();
    }

    public List<View> searchPublic(Integer maDM, String q, String tt) {
        if ("CHO_DUYET".equals(tt)) {
            return List.of();
        }
        return search(maDM, q, tt).stream()
                .filter(v -> !"CHO_DUYET".equals(v.vp().getTrangThai()))
                .map(v -> new View(v.vp(), v.tenDM(), null, v.anh()))
                .toList();
    }

    public List<View> search(Integer maDM, String q, String tt) {
        List<View> all = new ArrayList<>(listAll());
        if (maDM != null) {
            Set<Integer> dmIds = dmService.getDescendantIds(maDM);
            all.removeIf(v -> !dmIds.contains(v.vp().getMaDM()));
        }
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase(Locale.ROOT);
            all.removeIf(v -> {
                String name = v.vp().getTenVP() != null ? v.vp().getTenVP().toLowerCase(Locale.ROOT) : "";
                String desc = v.vp().getMoTa() != null ? v.vp().getMoTa().toLowerCase(Locale.ROOT) : "";
                String era = v.vp().getNienDai() != null ? v.vp().getNienDai().toLowerCase(Locale.ROOT) : "";
                String cat = v.tenDM() != null ? v.tenDM().toLowerCase(Locale.ROOT) : "";
                return !(name.contains(kw) || desc.contains(kw) || era.contains(kw) || cat.contains(kw));
            });
        }
        if (tt != null && !tt.isBlank()) {
            String st = tt.trim();
            all.removeIf(v -> !st.equals(v.vp().getTrangThai()));
        }
        return all;
    }

    public PublicDetail getPublicDetail(int maVP) {
        VatPham vp = vpRepo.findById(maVP).orElseThrow(() -> new NotFoundException("Không tìm thấy vật phẩm."));
        if ("CHO_DUYET".equals(vp.getTrangThai())) {
            throw new NotFoundException("Không tìm thấy vật phẩm.");
        }
        String tenDM = dmRepo.findById(vp.getMaDM()).map(DanhMuc::getTenDM).orElse("");
        List<String> anh = haRepo.findByMaVPOrderByMaHAAsc(maVP).stream().map(HinhAnh::getDuongDan).toList();
        if (anh.isEmpty()) anh = List.of("/img/default.svg");
        List<PhienDauGia> sessions = phienRepo.findByMaVPInOrderByMaPhienDesc(List.of(maVP));
        return new PublicDetail(vp, tenDM, null, anh, sessions);
    }

    public Map<Integer, PhienDauGia> findActiveSessionsByVp() {
        Map<Integer, PhienDauGia> map = new HashMap<>();
        for (PhienDauGia p : phienRepo.findAllByOrderByMaPhienDesc()) {
            if ("DANG_DIEN_RA".equals(p.getTrangThai()) || "CHUA_DIEN_RA".equals(p.getTrangThai())) {
                map.putIfAbsent(p.getMaVP(), p);
            }
        }
        return map;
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
        saveByAdmin(f, List.of());
    }

    public void validateBeforeSaveByAdmin(VatPhamForm f) {
        if (!dmRepo.existsById(f.getMaDM())) {
            throw new BizException("Danh mục không tồn tại.");
        }
        if (f.getMaVP() != null) {
            VatPham vp = vpRepo.findById(f.getMaVP()).orElseThrow(() -> new BizException("Không tìm thấy vật phẩm."));
            if ("DANG_DAU_GIA".equals(vp.getTrangThai()) || "DA_BAN".equals(vp.getTrangThai())) {
                throw new BizException("Không thể sửa vật phẩm đang đấu giá hoặc đã bán.");
            }
        }
        if (f.getDsAnh() != null) {
            for (String line : f.getDsAnh().split("\\r?\\n")) {
                String url = line.trim();
                if (url.length() > 500) {
                    throw new BizException("Đường dẫn ảnh tối đa 500 ký tự.");
                }
            }
        }
    }

    @Transactional
    public void saveByAdmin(VatPhamForm f, List<String> uploadedUrls) {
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
            List<String> allUrls = new ArrayList<>();
            if (f.getDsAnh() != null) {
                for (String line : f.getDsAnh().split("\\r?\\n")) {
                    String url = line.trim();
                    if (!url.isEmpty()) {
                        if (url.length() > 500) {
                            throw new BizException("Đường dẫn ảnh tối đa 500 ký tự.");
                        }
                        allUrls.add(url);
                    }
                }
            }
            if (uploadedUrls != null && !uploadedUrls.isEmpty()) {
                allUrls.addAll(uploadedUrls);
            }
            if (f.getDsAnh() != null || (uploadedUrls != null && !uploadedUrls.isEmpty())) {
                haRepo.deleteByMaVP(vp.getMaVP());
                haRepo.flush();
                for (String url : allUrls) {
                    HinhAnh ha = new HinhAnh();
                    ha.setMaVP(vp.getMaVP());
                    ha.setDuongDan(url);
                    haRepo.save(ha);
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
