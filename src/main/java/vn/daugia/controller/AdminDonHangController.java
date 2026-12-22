package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.GiaoHangForm;
import vn.daugia.service.BizException;
import vn.daugia.service.DonHangService;
import vn.daugia.service.SpDao;

@Controller
@RequestMapping("/admin/don-hang")
public class AdminDonHangController {
    private final DonHangService dhService;
    private final SpDao spDao;

    public AdminDonHangController(DonHangService dhService, SpDao spDao) {
        this.dhService = dhService;
        this.spDao = spDao;
    }

    @GetMapping
    public String list(Model m) {
        m.addAttribute("list", dhService.listAllAdmin());
        return "admin/don-hang";
    }

    @PostMapping("/{id}/dong-goi")
    public String dongGoi(@PathVariable int id,
                          @AuthenticationPrincipal AuthUser me,
                          RedirectAttributes ra) {
        try {
            spDao.dongGoi(me.getId(), id);
            ra.addFlashAttribute("ok", "Đã xác nhận đóng gói đơn hàng #" + id + ".");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/don-hang";
    }

    @PostMapping("/{id}/giao-hang")
    public String giaoHang(@PathVariable int id,
                           @Valid @ModelAttribute GiaoHangForm f,
                           BindingResult br,
                           @AuthenticationPrincipal AuthUser me,
                           RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("err", "Vui lòng nhập đầy đủ đơn vị vận chuyển và mã vận đơn.");
            return "redirect:/admin/don-hang";
        }
        try {
            spDao.giaoHang(me.getId(), id, f.getDonViVC().trim(), f.getMaVanDon().trim());
            ra.addFlashAttribute("ok", "Đã chuyển sang trạng thái Đang giao cho đơn hàng #" + id + ".");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/don-hang";
    }
}
