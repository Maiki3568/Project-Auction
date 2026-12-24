package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import vn.daugia.dto.DanhGiaForm;
import vn.daugia.entity.*;
import vn.daugia.repo.*;

import java.math.BigDecimal;
import java.util.*;

@Service
public class DonHangService {
    public record UserView(
        DonHang dh,
        int maPhien,
        String tenVP,
        String anhChinh,
        BigDecimal tienCoc,
        BigDecimal conLai,
        DanhGia danhGia
    ) {}

    public record AdminView(
        DonHang dh,
        int maPhien,
        String tenVP,
        String tenNguoiMua,
        String sdt,
        String diaChi,
        BigDecimal tienCoc,
        BigDecimal conLai
    ) {}

    public record DanhGiaView(
        DanhGia dg,
        int maDH,
        int maPhien,
        String tenVP,
        String tenNguoiDG,
        String tenDN
    ) {}

    public record ThanhToanView(
        ThanhToan tt,
        String loai,
        Integer refId,
        String tenVP
    ) {}

    private final DonHangRepo dhRepo;
    private final KetQuaRepo kqRepo;
    private final PhienRepo pRepo;
    private final VatPhamRepo vpRepo;
    private final HinhAnhRepo haRepo;
    private final DangKyRepo dkRepo;
    private final DanhGiaRepo dgRepo;
    private final NguoiDungRepo ndRepo;
    private final ThanhToanRepo ttRepo;

    public DonHangService(DonHangRepo dhRepo, KetQuaRepo kqRepo, PhienRepo pRepo,
                          VatPhamRepo vpRepo, HinhAnhRepo haRepo, DangKyRepo dkRepo,
                          DanhGiaRepo dgRepo, NguoiDungRepo ndRepo, ThanhToanRepo ttRepo) {
        this.dhRepo = dhRepo;
        this.kqRepo = kqRepo;
        this.pRepo = pRepo;
        this.vpRepo = vpRepo;
        this.haRepo = haRepo;
        this.dkRepo = dkRepo;
        this.dgRepo = dgRepo;
        this.ndRepo = ndRepo;
        this.ttRepo = ttRepo;
    }

    public List<ThanhToanView> listThanhToanByUser(int maND) {
        List<DangKy> dks = dkRepo.findByMaNDOrderByThoiDiemDesc(maND);
        List<DonHang> dhs = dhRepo.findByMaNguoiMuaOrderByMaDHDesc(maND);
        List<ThanhToan> all = new ArrayList<>();
        Map<Integer, DangKy> dkMap = new HashMap<>();
        if (!dks.isEmpty()) {
            for (DangKy d : dks) dkMap.put(d.getMaDK(), d);
            all.addAll(ttRepo.findByMaDKIn(dkMap.keySet()));
        }
        Map<Integer, DonHang> dhMap = new HashMap<>();
        if (!dhs.isEmpty()) {
            for (DonHang h : dhs) dhMap.put(h.getMaDH(), h);
            all.addAll(ttRepo.findByMaDHIn(dhMap.keySet()));
        }
        if (all.isEmpty()) return List.of();

        Map<Integer, KetQua> kqMap = loadKq(dhMap.values());
        Set<Integer> phienIds = new HashSet<>();
        dkMap.values().forEach(d -> phienIds.add(d.getMaPhien()));
        kqMap.values().forEach(k -> phienIds.add(k.getMaPhien()));
        Map<Integer, PhienDauGia> pMap = new HashMap<>();
        if (!phienIds.isEmpty()) {
            for (PhienDauGia p : pRepo.findAllById(phienIds)) pMap.put(p.getMaPhien(), p);
        }
        Map<Integer, VatPham> vpMap = loadVp(pMap.values());

        all.sort(Comparator.comparing(ThanhToan::getMaTT).reversed());
        List<ThanhToanView> out = new ArrayList<>();
        for (ThanhToan t : all) {
            if (t.getMaDK() != null) {
                DangKy d = dkMap.get(t.getMaDK());
                PhienDauGia p = d != null ? pMap.get(d.getMaPhien()) : null;
                VatPham vp = p != null ? vpMap.get(p.getMaVP()) : null;
                out.add(new ThanhToanView(t, "DAT_COC", d != null ? d.getMaPhien() : null,
                        vp != null ? vp.getTenVP() : "Phiên #" + (d != null ? d.getMaPhien() : "")));
            } else {
                DonHang h = dhMap.get(t.getMaDH());
                KetQua k = h != null ? kqMap.get(h.getMaKQ()) : null;
                PhienDauGia p = k != null ? pMap.get(k.getMaPhien()) : null;
                VatPham vp = p != null ? vpMap.get(p.getMaVP()) : null;
                out.add(new ThanhToanView(t, "DON_HANG", t.getMaDH(),
                        vp != null ? vp.getTenVP() : "Đơn #" + t.getMaDH()));
            }
        }
        return out;
    }

    public BigDecimal sumDoanhThu() {
        return dhRepo.findAll().stream()
                .filter(d -> !"CHO_THANH_TOAN".equals(d.getTrangThai()) && !"DA_HUY".equals(d.getTrangThai()))
                .map(DonHang::getTongTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<UserView> listByUser(int maND) {
        List<DonHang> list = dhRepo.findByMaNguoiMuaOrderByMaDHDesc(maND);
        if (list.isEmpty()) return List.of();
        Map<Integer, KetQua> kqMap = loadKq(list);
        Map<Integer, PhienDauGia> pMap = loadPhien(kqMap.values());
        Map<Integer, VatPham> vpMap = loadVp(pMap.values());
        Map<Integer, String> imgMap = loadImg(vpMap.keySet());
        Map<Integer, DanhGia> dgMap = new HashMap<>();
        for (DanhGia d : dgRepo.findByMaDHIn(list.stream().map(DonHang::getMaDH).toList())) {
            dgMap.put(d.getMaDH(), d);
        }

        Map<String, BigDecimal> cocMap = loadCocMap(pMap.keySet());
        List<UserView> out = new ArrayList<>();
        for (DonHang dh : list) {
            KetQua kq = kqMap.get(dh.getMaKQ());
            PhienDauGia p = kq != null ? pMap.get(kq.getMaPhien()) : null;
            VatPham vp = p != null ? vpMap.get(p.getMaVP()) : null;
            BigDecimal coc = p != null ? cocMap.getOrDefault(maND + ":" + p.getMaPhien(), BigDecimal.ZERO) : BigDecimal.ZERO;
            BigDecimal conLai = calcConLai(dh, coc);
            out.add(new UserView(dh, p != null ? p.getMaPhien() : 0,
                    vp != null ? vp.getTenVP() : "",
                    vp != null ? imgMap.getOrDefault(vp.getMaVP(), "/img/default.svg") : "/img/default.svg",
                    coc, conLai, dgMap.get(dh.getMaDH())));
        }
        return out;
    }

    public List<AdminView> listAllAdmin() {
        List<DonHang> list = dhRepo.findAllByOrderByMaDHDesc();
        if (list.isEmpty()) return List.of();
        Map<Integer, KetQua> kqMap = loadKq(list);
        Map<Integer, PhienDauGia> pMap = loadPhien(kqMap.values());
        Map<Integer, VatPham> vpMap = loadVp(pMap.values());
        Map<Integer, NguoiDung> ndMap = new HashMap<>();
        for (NguoiDung u : ndRepo.findAllById(list.stream().map(DonHang::getMaNguoiMua).toList())) {
            ndMap.put(u.getMaND(), u);
        }

        Map<String, BigDecimal> cocMap = loadCocMap(pMap.keySet());
        List<AdminView> out = new ArrayList<>();
        for (DonHang dh : list) {
            KetQua kq = kqMap.get(dh.getMaKQ());
            PhienDauGia p = kq != null ? pMap.get(kq.getMaPhien()) : null;
            VatPham vp = p != null ? vpMap.get(p.getMaVP()) : null;
            NguoiDung nd = ndMap.get(dh.getMaNguoiMua());
            BigDecimal coc = p != null ? cocMap.getOrDefault(dh.getMaNguoiMua() + ":" + p.getMaPhien(), BigDecimal.ZERO) : BigDecimal.ZERO;
            out.add(new AdminView(dh, p != null ? p.getMaPhien() : 0,
                    vp != null ? vp.getTenVP() : "",
                    nd != null ? nd.getHoTen() : "",
                    nd != null ? nd.getSdt() : "",
                    nd != null ? nd.getDiaChi() : "",
                    coc, calcConLai(dh, coc)));
        }
        return out;
    }

    public void danhGia(int maND, int maDH, DanhGiaForm f) {
        DonHang dh = dhRepo.findById(maDH).orElseThrow(() -> new BizException("Không tìm thấy đơn hàng."));
        if (!dh.getMaNguoiMua().equals(maND)) {
            throw new BizException("Bạn không có quyền đánh giá đơn hàng này.");
        }
        if (!"HOAN_TAT".equals(dh.getTrangThai())) {
            throw new BizException("Chỉ được đánh giá khi đơn hàng đã hoàn tất.");
        }
        if (dgRepo.existsByMaDH(maDH)) {
            throw new BizException("Đơn hàng này đã được đánh giá rồi.");
        }
        DanhGia dg = new DanhGia();
        dg.setMaDH(maDH);
        dg.setMaNguoiDG(maND);
        dg.setSoSao(f.getSoSao());
        String nd = f.getNoiDung() == null ? null : f.getNoiDung().trim();
        dg.setNoiDung((nd == null || nd.isEmpty()) ? null : nd);
        try {
            dgRepo.save(dg);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }

    public List<DanhGiaView> listDanhGia() {
        List<DanhGia> list = dgRepo.findAllByOrderByMaDGDesc();
        if (list.isEmpty()) return List.of();
        Map<Integer, DonHang> dhMap = new HashMap<>();
        for (DonHang h : dhRepo.findAllById(list.stream().map(DanhGia::getMaDH).toList())) {
            dhMap.put(h.getMaDH(), h);
        }
        Map<Integer, KetQua> kqMap = loadKq(dhMap.values());
        Map<Integer, PhienDauGia> pMap = loadPhien(kqMap.values());
        Map<Integer, VatPham> vpMap = loadVp(pMap.values());
        Map<Integer, NguoiDung> ndMap = new HashMap<>();
        for (NguoiDung u : ndRepo.findAllById(list.stream().map(DanhGia::getMaNguoiDG).toList())) {
            ndMap.put(u.getMaND(), u);
        }
        List<DanhGiaView> out = new ArrayList<>();
        for (DanhGia dg : list) {
            DonHang dh = dhMap.get(dg.getMaDH());
            KetQua kq = dh != null ? kqMap.get(dh.getMaKQ()) : null;
            PhienDauGia p = kq != null ? pMap.get(kq.getMaPhien()) : null;
            VatPham vp = p != null ? vpMap.get(p.getMaVP()) : null;
            NguoiDung nd = ndMap.get(dg.getMaNguoiDG());
            out.add(new DanhGiaView(dg, dg.getMaDH(),
                    p != null ? p.getMaPhien() : 0,
                    vp != null ? vp.getTenVP() : "",
                    nd != null ? nd.getHoTen() : "",
                    nd != null ? nd.getTenDN() : ""));
        }
        return out;
    }

    private Map<String, BigDecimal> loadCocMap(Collection<Integer> phienIds) {
        Map<String, BigDecimal> m = new HashMap<>();
        if (phienIds.isEmpty()) return m;
        for (DangKy d : dkRepo.findByMaPhienIn(phienIds)) {
            m.put(d.getMaND() + ":" + d.getMaPhien(), d.getTienCoc());
        }
        return m;
    }

    private static BigDecimal calcConLai(DonHang dh, BigDecimal coc) {
        if (!"CHO_THANH_TOAN".equals(dh.getTrangThai())) {
            return BigDecimal.ZERO;
        }
        BigDecimal rem = dh.getTongTien().subtract(coc);
        return rem.signum() < 0 ? BigDecimal.ZERO : rem;
    }

    private Map<Integer, KetQua> loadKq(Collection<DonHang> list) {
        Map<Integer, KetQua> m = new HashMap<>();
        if (list.isEmpty()) return m;
        for (KetQua k : kqRepo.findByMaKQIn(list.stream().map(DonHang::getMaKQ).toList())) {
            m.put(k.getMaKQ(), k);
        }
        return m;
    }

    private Map<Integer, PhienDauGia> loadPhien(Collection<KetQua> kqs) {
        Map<Integer, PhienDauGia> m = new HashMap<>();
        if (kqs.isEmpty()) return m;
        for (PhienDauGia p : pRepo.findAllById(kqs.stream().map(KetQua::getMaPhien).toList())) {
            m.put(p.getMaPhien(), p);
        }
        return m;
    }

    private Map<Integer, VatPham> loadVp(Collection<PhienDauGia> ps) {
        Map<Integer, VatPham> m = new HashMap<>();
        if (ps.isEmpty()) return m;
        for (VatPham v : vpRepo.findAllById(ps.stream().map(PhienDauGia::getMaVP).toList())) {
            m.put(v.getMaVP(), v);
        }
        return m;
    }

    private Map<Integer, String> loadImg(Collection<Integer> vpIds) {
        Map<Integer, String> m = new HashMap<>();
        if (vpIds.isEmpty()) return m;
        for (HinhAnh h : haRepo.findByMaVPInOrderByMaHAAsc(vpIds)) {
            m.putIfAbsent(h.getMaVP(), h.getDuongDan());
        }
        return m;
    }
}
