package vn.daugia.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.service.BizException;
import vn.daugia.service.DanhMucService;
import vn.daugia.service.DonHangService;
import vn.daugia.service.PhienService;
import vn.daugia.service.SpDao;
import vn.daugia.service.VatPhamService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Controller
public class HomeController {
    private static final Set<String> VALID_PT = Set.of("CHUYEN_KHOAN", "THE", "VI_DIEN_TU");
    private static final Pattern PLAIN_INT = Pattern.compile("^\\d+$");
    private static final Pattern GROUPED_INT = Pattern.compile("^\\d{1,3}(?:(\\.|,|\\s)\\d{3})(?:\\1\\d{3})*$");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999999999999");

    private final PhienService phienService;
    private final DanhMucService dmService;
    private final VatPhamService vpService;
    private final DonHangService dhService;
    private final SpDao spDao;

    public HomeController(PhienService phienService, DanhMucService dmService,
                          VatPhamService vpService, DonHangService dhService, SpDao spDao) {
        this.phienService = phienService;
        this.dmService = dmService;
        this.vpService = vpService;
        this.dhService = dhService;
        this.spDao = spDao;
    }

    @GetMapping("/")
    public String home(@RequestParam(value = "dm", required = false) Integer dm, Model m) {
        m.addAttribute("cats", dmService.treeList());
        m.addAttribute("rootCats", dmService.findAll().stream().filter(c -> c.getMaCha() == null).limit(4).toList());
        if (dm != null) {
            try {
                m.addAttribute("selectedDmName", dmService.findById(dm).getTenDM());
            } catch (BizException ex) {
                dm = null;
                m.addAttribute("err", "Danh mục bạn chọn không tồn tại. Đang hiển thị tất cả.");
            }
        }
        m.addAttribute("selectedDm", dm);
        List<PhienService.Card> sessions = phienService.list(dm);
        m.addAttribute("list", sessions);
        m.addAttribute("artifacts", vpService.listPublic().stream().limit(6).toList());
        m.addAttribute("activeSessionsByVp", vpService.findActiveSessionsByVp());
        m.addAttribute("reviews", dhService.listDanhGia().stream().limit(3).toList());
        return "index";
    }

    @GetMapping("/phien")
    public String listPhien(@RequestParam(value = "dm", required = false) Integer dm,
                            @RequestParam(value = "q", required = false) String q,
                            @RequestParam(value = "tt", required = false) String tt,
                            @RequestParam(value = "sort", required = false) String sort,
                            Model m) {
        m.addAttribute("cats", dmService.treeList());
        m.addAttribute("q", q);
        m.addAttribute("tt", tt);
        m.addAttribute("sort", sort);
        if (dm != null) {
            try {
                m.addAttribute("selectedDmName", dmService.findById(dm).getTenDM());
            } catch (BizException ex) {
                dm = null;
                m.addAttribute("err", "Danh mục bạn chọn không tồn tại. Đang hiển thị tất cả.");
            }
        }
        m.addAttribute("selectedDm", dm);
        m.addAttribute("list", phienService.search(dm, q, tt, sort));
        return "phien-list";
    }

    @GetMapping("/vat-pham")
    public String listVatPham(@RequestParam(value = "dm", required = false) Integer dm,
                              @RequestParam(value = "q", required = false) String q,
                              @RequestParam(value = "tt", required = false) String tt,
                              Model m) {
        m.addAttribute("cats", dmService.treeList());
        m.addAttribute("rootCats", dmService.findAll().stream().filter(c -> c.getMaCha() == null).toList());
        if (dm != null) {
            try {
                dmService.findById(dm);
            } catch (BizException ex) {
                dm = null;
                m.addAttribute("err", "Danh mục bạn chọn không tồn tại. Đang hiển thị tất cả.");
            }
        }
        m.addAttribute("selectedDm", dm);
        m.addAttribute("q", q);
        m.addAttribute("tt", tt);
        m.addAttribute("list", vpService.searchPublic(dm, q, tt));
        m.addAttribute("activeSessionsByVp", vpService.findActiveSessionsByVp());
        return "vat-pham-list";
    }

    @GetMapping("/vat-pham/{id}")
    public String vatPhamDetail(@PathVariable int id, Model m) {
        m.addAttribute("v", vpService.getPublicDetail(id));
        return "vat-pham-detail";
    }

    @GetMapping("/phien/{id}")
    public String detail(@PathVariable int id, @AuthenticationPrincipal AuthUser me, Model m) {
        m.addAttribute("d", phienService.getDetail(id, me));
        return "phien-detail";
    }

    @PostMapping("/phien/{id}/dang-ky")
    public String dangKy(@PathVariable int id,
                         @RequestParam(defaultValue = "CHUYEN_KHOAN") String pt,
                         @AuthenticationPrincipal AuthUser me,
                         RedirectAttributes ra) {
        if (!VALID_PT.contains(pt)) {
            ra.addFlashAttribute("err", "Phương thức thanh toán không hợp lệ.");
            return "redirect:/phien/" + id;
        }
        try {
            spDao.dangKy(me.getId(), id, pt);
            ra.addFlashAttribute("ok", "Đăng ký tham gia và nộp cọc thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/phien/" + id;
    }

    @PostMapping("/phien/{id}/dat-gia")
    public String datGia(@PathVariable int id,
                         @RequestParam(required = false) String soTien,
                         @AuthenticationPrincipal AuthUser me,
                         RedirectAttributes ra) {
        try {
            if (soTien == null || soTien.isBlank()) {
                throw new BizException("Vui lòng nhập số tiền đặt giá.");
            }
            String raw = soTien.trim();
            if (!PLAIN_INT.matcher(raw).matches() && !GROUPED_INT.matcher(raw).matches()) {
                throw new BizException("Số tiền đặt giá phải là số nguyên dương hợp lệ (VND).");
            }
            String clean = raw.replaceAll("[.,\\s]", "");
            BigDecimal val;
            try {
                val = new BigDecimal(clean);
            } catch (NumberFormatException ex) {
                throw new BizException("Số tiền đặt giá không hợp lệ.");
            }
            if (val.compareTo(BigDecimal.ZERO) <= 0 || val.compareTo(MAX_AMOUNT) > 0) {
                throw new BizException("Số tiền đặt giá vượt quá giới hạn hợp lệ.");
            }
            spDao.datGia(me.getId(), id, val);
            ra.addFlashAttribute("ok", "Đặt giá thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/phien/" + id;
    }
}
