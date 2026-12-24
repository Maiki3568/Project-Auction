package vn.daugia.service;

import org.springframework.stereotype.Service;
import vn.daugia.config.AuthUser;
import vn.daugia.config.Fmt;
import vn.daugia.dto.PhienApiDto;
import vn.daugia.entity.*;
import vn.daugia.repo.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PhienService {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public record Card(PhienDauGia phien, VatPham vp, String tenDM, String anhChinh, int soLuot) {}

    public record BidRow(String nguoi, BigDecimal soTien, LocalDateTime thoiDiem, boolean cuaToi) {}

    public record Detail(
        PhienDauGia phien,
        VatPham vp,
        String tenDM,
        List<String> anh,
        BigDecimal tienCoc,
        DangKy dangKyCuaToi,
        String trangThaiCoc,
        List<BidRow> lichSu,
        KetQua ketQua,
        String tenNguoiThang,
        boolean toiThang,
        LocalDateTime serverNow
    ) {
        public boolean daDangKy() { return dangKyCuaToi != null; }
        public boolean daCoc() { return "THANH_CONG".equals(trangThaiCoc); }
    }

    public record DangKyView(DangKy dk, PhienDauGia phien, VatPham vp, String anhChinh, String trangThaiTT, String phuongThuc) {}

    private final PhienRepo phienRepo;
    private final VatPhamRepo vpRepo;
    private final DanhMucRepo dmRepo;
    private final HinhAnhRepo haRepo;
    private final DangKyRepo dkRepo;
    private final LuotDatGiaRepo luotRepo;
    private final KetQuaRepo kqRepo;
    private final ThanhToanRepo ttRepo;
    private final DanhMucService dmService;
    private final Fmt fmt;

    public PhienService(PhienRepo phienRepo, VatPhamRepo vpRepo, DanhMucRepo dmRepo,
                        HinhAnhRepo haRepo, DangKyRepo dkRepo, LuotDatGiaRepo luotRepo,
                        KetQuaRepo kqRepo, ThanhToanRepo ttRepo, DanhMucService dmService, Fmt fmt) {
        this.phienRepo = phienRepo;
        this.vpRepo = vpRepo;
        this.dmRepo = dmRepo;
        this.haRepo = haRepo;
        this.dkRepo = dkRepo;
        this.luotRepo = luotRepo;
        this.kqRepo = kqRepo;
        this.ttRepo = ttRepo;
        this.dmService = dmService;
        this.fmt = fmt;
    }

    public List<Card> list(Integer maDM) {
        List<VatPham> vps = vpRepo.findAll();
        Map<Integer, VatPham> vpMap = new HashMap<>();
        Set<Integer> allowedVp = new HashSet<>();
        Set<Integer> dmIds = maDM != null ? dmService.getDescendantIds(maDM) : null;
        for (VatPham v : vps) {
            vpMap.put(v.getMaVP(), v);
            if (dmIds == null || dmIds.contains(v.getMaDM())) {
                allowedVp.add(v.getMaVP());
            }
        }
        List<PhienDauGia> sessions;
        if (dmIds == null) {
            sessions = phienRepo.findAllByOrderByMaPhienDesc();
        } else if (allowedVp.isEmpty()) {
            return List.of();
        } else {
            sessions = phienRepo.findByMaVPInOrderByMaPhienDesc(allowedVp);
        }

        Map<Integer, String> dmMap = new HashMap<>();
        for (DanhMuc d : dmRepo.findAll()) dmMap.put(d.getMaDM(), d.getTenDM());

        Map<Integer, String> imgMap = new HashMap<>();
        if (!allowedVp.isEmpty()) {
            for (HinhAnh h : haRepo.findByMaVPInOrderByMaHAAsc(allowedVp)) {
                imgMap.putIfAbsent(h.getMaVP(), h.getDuongDan());
            }
        }

        Map<Integer, Integer> bidCountMap = new HashMap<>();
        if (!sessions.isEmpty()) {
            List<Integer> phienIds = sessions.stream().map(PhienDauGia::getMaPhien).toList();
            for (Object[] row : luotRepo.countByPhienIds(phienIds)) {
                bidCountMap.put((Integer) row[0], ((Number) row[1]).intValue());
            }
        }

        List<Card> cards = new ArrayList<>();
        for (PhienDauGia p : sessions) {
            VatPham v = vpMap.get(p.getMaVP());
            if (v == null) continue;
            int count = bidCountMap.getOrDefault(p.getMaPhien(), 0);
            cards.add(new Card(p, v, dmMap.getOrDefault(v.getMaDM(), ""),
                    imgMap.getOrDefault(v.getMaVP(), "/img/default.svg"), count));
        }

        cards.sort(Comparator.comparingInt((Card c) -> statusOrder(c.phien().getTrangThai()))
                .thenComparing(c -> -c.phien().getMaPhien()));
        return cards;
    }

    public List<Card> search(Integer maDM, String q, String tt, String sort) {
        List<Card> cards = new ArrayList<>(list(maDM));
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase(Locale.ROOT);
            cards.removeIf(c -> {
                String name = c.vp().getTenVP() != null ? c.vp().getTenVP().toLowerCase(Locale.ROOT) : "";
                String desc = c.vp().getMoTa() != null ? c.vp().getMoTa().toLowerCase(Locale.ROOT) : "";
                String era = c.vp().getNienDai() != null ? c.vp().getNienDai().toLowerCase(Locale.ROOT) : "";
                String cat = c.tenDM() != null ? c.tenDM().toLowerCase(Locale.ROOT) : "";
                return !(name.contains(kw) || desc.contains(kw) || era.contains(kw) || cat.contains(kw));
            });
        }
        if (tt != null && !tt.isBlank()) {
            String st = tt.trim();
            cards.removeIf(c -> !st.equals(c.phien().getTrangThai()));
        }
        if (sort != null) {
            switch (sort) {
                case "gia-cao" -> cards.sort(Comparator.comparing((Card c) -> c.phien().getGiaHT()).reversed());
                case "gia-thap" -> cards.sort(Comparator.comparing(c -> c.phien().getGiaHT()));
                case "sap-ket-thuc" -> cards.sort(Comparator.comparingInt((Card c) -> statusOrder(c.phien().getTrangThai()))
                        .thenComparing(c -> c.phien().getKetThuc()));
                case "moi-nhat" -> cards.sort(Comparator.comparing((Card c) -> c.phien().getMaPhien()).reversed());
                default -> { }
            }
        }
        return cards;
    }

    public List<Card> listAllForAdmin() {
        return list(null);
    }

    public Detail getDetail(int maPhien, AuthUser me) {
        PhienDauGia p = phienRepo.findById(maPhien).orElseThrow(() -> new NotFoundException("Không tìm thấy phiên đấu giá."));
        VatPham vp = vpRepo.findById(p.getMaVP()).orElseThrow(() -> new NotFoundException("Không tìm thấy vật phẩm."));
        String tenDM = dmRepo.findById(vp.getMaDM()).map(DanhMuc::getTenDM).orElse("");
        List<String> anh = haRepo.findByMaVPOrderByMaHAAsc(vp.getMaVP()).stream().map(HinhAnh::getDuongDan).toList();
        if (anh.isEmpty()) anh = List.of("/img/default.svg");

        BigDecimal tienCoc = p.getGiaKD().multiply(new BigDecimal("0.1")).setScale(0, RoundingMode.CEILING);
        List<DangKy> dks = dkRepo.findByMaPhien(maPhien);
        Map<Integer, DangKy> dkMap = new HashMap<>();
        DangKy myDk = null;
        Integer myNdId = (me != null && me.isUser()) ? me.getId() : null;
        for (DangKy d : dks) {
            dkMap.put(d.getMaDK(), d);
            if (myNdId != null && myNdId.equals(d.getMaND())) {
                myDk = d;
            }
        }

        String ttCoc = null;
        if (myDk != null) {
            ThanhToan deposit = pickDepositPayment(ttRepo.findByMaDKOrderByMaTTDesc(myDk.getMaDK()));
            ttCoc = deposit != null ? deposit.getTrangThai() : "CHO_XU_LY";
        }

        List<BidRow> history = new ArrayList<>();
        if (!dks.isEmpty()) {
            List<LuotDatGia> bids = luotRepo.findByMaDKInOrderBySoTienDescThoiDiemDesc(
                    dks.stream().map(DangKy::getMaDK).toList());
            for (LuotDatGia b : bids) {
                DangKy d = dkMap.get(b.getMaDK());
                boolean mine = myNdId != null && d != null && myNdId.equals(d.getMaND());
                String label = "Người tham gia #" + b.getMaDK() + (mine ? " (Bạn)" : "");
                history.add(new BidRow(label, b.getSoTien(), b.getThoiDiem(), mine));
            }
        }

        KetQua kq = kqRepo.findByMaPhien(maPhien).orElse(null);
        String tenNguoiThang = null;
        boolean toiThang = false;
        if (kq != null && kq.getMaNguoiThang() != null) {
            Integer winNd = kq.getMaNguoiThang();
            toiThang = myNdId != null && myNdId.equals(winNd);
            Integer winDk = dks.stream().filter(d -> winNd.equals(d.getMaND())).map(DangKy::getMaDK).findFirst().orElse(null);
            tenNguoiThang = toiThang
                    ? "Bạn đã thắng phiên đấu giá này!"
                    : (winDk != null ? "Người tham gia #" + winDk : "Người tham gia đã thắng");
        } else if (kq != null) {
            tenNguoiThang = "Không có người đặt giá";
        }

        return new Detail(p, vp, tenDM, anh, tienCoc, myDk, ttCoc, history, kq, tenNguoiThang, toiThang, LocalDateTime.now().withNano(0));
    }

    public PhienApiDto getApiDto(int maPhien, AuthUser me) {
        Detail d = getDetail(maPhien, me);
        PhienDauGia p = d.phien();
        List<PhienApiDto.BidItem> items = d.lichSu().stream()
                .map(b -> new PhienApiDto.BidItem(b.nguoi(), b.soTien(), fmt.vnd(b.soTien()), fmt.dt(b.thoiDiem()), b.cuaToi()))
                .toList();
        return new PhienApiDto(
            p.getMaPhien(),
            p.getTrangThai(),
            fmt.ttPhien(p.getTrangThai()),
            fmt.badgePhien(p.getTrangThai()),
            p.getGiaKD(),
            p.getGiaHT(),
            fmt.vnd(p.getGiaHT()),
            p.getBatDau().format(ISO),
            p.getKetThuc().format(ISO),
            d.serverNow().format(ISO),
            d.ketQua() != null,
            d.tenNguoiThang(),
            d.toiThang(),
            d.ketQua() != null ? d.ketQua().getGiaChot() : null,
            d.ketQua() != null && d.ketQua().getGiaChot() != null ? fmt.vnd(d.ketQua().getGiaChot()) : null,
            d.daDangKy(),
            d.daCoc(),
            d.trangThaiCoc() != null ? fmt.ttTt(d.trangThaiCoc()) : null,
            items
        );
    }

    public List<DangKyView> listDangKyCuaToi(int maND) {
        List<DangKy> list = dkRepo.findByMaNDOrderByThoiDiemDesc(maND);
        if (list.isEmpty()) return List.of();
        Map<Integer, List<ThanhToan>> ttGroups = new HashMap<>();
        for (ThanhToan t : ttRepo.findByMaDKInOrderByMaTTDesc(list.stream().map(DangKy::getMaDK).toList())) {
            ttGroups.computeIfAbsent(t.getMaDK(), k -> new ArrayList<>()).add(t);
        }
        Map<Integer, ThanhToan> ttMap = new HashMap<>();
        for (Map.Entry<Integer, List<ThanhToan>> e : ttGroups.entrySet()) {
            ThanhToan chosen = pickDepositPayment(e.getValue());
            if (chosen != null) ttMap.put(e.getKey(), chosen);
        }
        Map<Integer, PhienDauGia> pMap = new HashMap<>();
        for (PhienDauGia p : phienRepo.findAllById(list.stream().map(DangKy::getMaPhien).toList())) {
            pMap.put(p.getMaPhien(), p);
        }
        Set<Integer> vpIds = new HashSet<>();
        pMap.values().forEach(p -> vpIds.add(p.getMaVP()));
        Map<Integer, VatPham> vpMap = new HashMap<>();
        for (VatPham v : vpRepo.findAllById(vpIds)) vpMap.put(v.getMaVP(), v);
        Map<Integer, String> imgMap = new HashMap<>();
        if (!vpIds.isEmpty()) {
            for (HinhAnh h : haRepo.findByMaVPInOrderByMaHAAsc(vpIds)) {
                imgMap.putIfAbsent(h.getMaVP(), h.getDuongDan());
            }
        }
        List<DangKyView> out = new ArrayList<>();
        for (DangKy dk : list) {
            PhienDauGia p = pMap.get(dk.getMaPhien());
            VatPham v = p != null ? vpMap.get(p.getMaVP()) : null;
            ThanhToan t = ttMap.get(dk.getMaDK());
            out.add(new DangKyView(dk, p, v,
                    v != null ? imgMap.getOrDefault(v.getMaVP(), "/img/default.svg") : "/img/default.svg",
                    t != null ? t.getTrangThai() : "CHO_XU_LY",
                    t != null ? t.getPhuongThuc() : ""));
        }
        return out;
    }

    private static ThanhToan pickDepositPayment(List<ThanhToan> descList) {
        if (descList == null || descList.isEmpty()) return null;
        for (ThanhToan t : descList) {
            if ("THANH_CONG".equals(t.getTrangThai())) return t;
        }
        for (ThanhToan t : descList) {
            if ("DA_HOAN".equals(t.getTrangThai())) return t;
        }
        return descList.get(0);
    }

    private static int statusOrder(String s) {
        if (s == null) return 9;
        return switch (s) {
            case "DANG_DIEN_RA" -> 0;
            case "CHUA_DIEN_RA" -> 1;
            case "DA_KET_THUC" -> 2;
            case "DA_HUY" -> 3;
            default -> 4;
        };
    }
}
