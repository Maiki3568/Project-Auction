package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.DanhGiaForm;
import vn.daugia.service.BizException;
import vn.daugia.service.DonHangService;
import vn.daugia.service.PhienService;
import vn.daugia.service.SpDao;

import java.util.Set;

@Controller
@RequestMapping("/toi")
public class ToiController {
    private static final Set<String> VALID_PT = Set.of("CHUYEN_KHOAN", "THE", "VI_DIEN_TU");

    private final PhienService phienService;
    private final DonHangService dhService;
    private final SpDao spDao;

    public ToiController(PhienService phienService, DonHangService dhService, SpDao spDao) {
        this.phienService = phienService;
        this.dhService = dhService;
        this.spDao = spDao;
    }

    @GetMapping("/dang-ky")
    public String dangKy(@AuthenticationPrincipal AuthUser me, Model m) {
        m.addAttribute("list", phienService.listDangKyCuaToi(me.getId()));
        return "toi/dang-ky";
    }

    @GetMapping("/don-hang")
    public String donHang(@AuthenticationPrincipal AuthUser me, Model m) {
        m.addAttribute("list", dhService.listByUser(me.getId()));
        return "toi/don-hang";
    }

    @PostMapping("/don-hang/{id}/thanh-toan")
    public String thanhToan(@PathVariable int id,
                            @RequestParam(defaultValue = "CHUYEN_KHOAN") String pt,
                            @AuthenticationPrincipal AuthUser me,
                            RedirectAttributes ra) {
        if (!VALID_PT.contains(pt)) {
            ra.addFlashAttribute("err", "Phương thức thanh toán không hợp lệ.");
            return "redirect:/toi/don-hang";
        }
        try {
            spDao.thanhToanDon(me.getId(), id, pt);
            ra.addFlashAttribute("ok", "Thanh toán đơn hàng thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/toi/don-hang";
    }

    @PostMapping("/don-hang/{id}/nhan-hang")
    public String nhanHang(@PathVariable int id,
                           @AuthenticationPrincipal AuthUser me,
                           RedirectAttributes ra) {
        try {
            spDao.nhanHang(me.getId(), id);
            ra.addFlashAttribute("ok", "Xác nhận đã nhận hàng thành công. Bạn có thể đánh giá đơn hàng!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/toi/don-hang";
    }

    @PostMapping("/don-hang/{id}/danh-gia")
    public String danhGia(@PathVariable int id,
                          @Valid @ModelAttribute DanhGiaForm f,
                          BindingResult br,
                          @AuthenticationPrincipal AuthUser me,
                          RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("err", "Vui lòng chọn số sao từ 1 đến 5 và nhập nội dung hợp lệ.");
            return "redirect:/toi/don-hang";
        }
        try {
            dhService.danhGia(me.getId(), id, f);
            ra.addFlashAttribute("ok", "Cảm ơn bạn đã đánh giá đơn hàng!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/toi/don-hang";
    }
}
