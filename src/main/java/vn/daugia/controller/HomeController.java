package vn.daugia.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.service.BizException;
import vn.daugia.service.DanhMucService;
import vn.daugia.service.PhienService;
import vn.daugia.service.SpDao;

import java.math.BigDecimal;
import java.util.Set;

@Controller
public class HomeController {
    private static final Set<String> VALID_PT = Set.of("CHUYEN_KHOAN", "THE", "VI_DIEN_TU");

    private final PhienService phienService;
    private final DanhMucService dmService;
    private final SpDao spDao;

    public HomeController(PhienService phienService, DanhMucService dmService, SpDao spDao) {
        this.phienService = phienService;
        this.dmService = dmService;
        this.spDao = spDao;
    }

    @GetMapping("/")
    public String home(@RequestParam(value = "dm", required = false) Integer dm, Model m) {
        m.addAttribute("cats", dmService.treeList());
        m.addAttribute("selectedDm", dm);
        if (dm != null) {
            try {
                m.addAttribute("selectedDmName", dmService.findById(dm).getTenDM());
            } catch (BizException ex) {
                dm = null;
            }
        }
        m.addAttribute("list", phienService.list(dm));
        return "index";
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
            String clean = soTien.replaceAll("[.,\\s]", "");
            BigDecimal val;
            try {
                val = new BigDecimal(clean);
            } catch (NumberFormatException ex) {
                throw new BizException("Số tiền đặt giá không hợp lệ.");
            }
            spDao.datGia(me.getId(), id, val);
            ra.addFlashAttribute("ok", "Đặt giá thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/phien/" + id;
    }
}
