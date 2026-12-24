package vn.daugia.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.daugia.config.AuthUser;
import vn.daugia.service.AuthBizService;
import vn.daugia.service.DonHangService;
import vn.daugia.service.PhienService;
import vn.daugia.service.VatPhamService;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final VatPhamService vpService;
    private final PhienService phienService;
    private final DonHangService dhService;
    private final AuthBizService authBiz;

    public AdminDashboardController(VatPhamService vpService, PhienService phienService,
                                    DonHangService dhService, AuthBizService authBiz) {
        this.vpService = vpService;
        this.phienService = phienService;
        this.dhService = dhService;
        this.authBiz = authBiz;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal AuthUser me, Model m) {
        var vps = vpService.listAll();
        var sessions = phienService.listAllForAdmin();
        var orders = dhService.listAllAdmin();
        var reviews = dhService.listDanhGia();

        m.addAttribute("tongVP", vps.size());
        m.addAttribute("choDuyet", vps.stream().filter(v -> "CHO_DUYET".equals(v.vp().getTrangThai())).count());
        m.addAttribute("sanSang", vps.stream().filter(v -> "SAN_SANG".equals(v.vp().getTrangThai())).count());
        m.addAttribute("phienDangMo", sessions.stream().filter(c -> "DANG_DIEN_RA".equals(c.phien().getTrangThai())).count());
        m.addAttribute("phienSapMo", sessions.stream().filter(c -> "CHUA_DIEN_RA".equals(c.phien().getTrangThai())).count());
        m.addAttribute("tongDH", orders.size());
        m.addAttribute("dhCanXuLy", orders.stream().filter(o ->
                "DA_THANH_TOAN".equals(o.dh().getTrangThai()) || "DA_DONG_GOI".equals(o.dh().getTrangThai())).count());
        if (me != null && me.hasRole("QUAN_TRI")) {
            m.addAttribute("doanhThu", dhService.sumDoanhThu());
        }
        m.addAttribute("tongUser", authBiz.countUsers());
        m.addAttribute("tongDG", reviews.size());

        m.addAttribute("pendingItems", vps.stream().filter(v -> "CHO_DUYET".equals(v.vp().getTrangThai())).limit(5).toList());
        m.addAttribute("recentSessions", sessions.stream().limit(5).toList());
        m.addAttribute("recentOrders", orders.stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/nguoi-dung")
    public String nguoiDung(Model m) {
        m.addAttribute("list", authBiz.listCustomers());
        return "admin/nguoi-dung";
    }
}
