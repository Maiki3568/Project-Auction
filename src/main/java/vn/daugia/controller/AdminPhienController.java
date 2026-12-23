package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.dto.PhienForm;
import vn.daugia.service.BizException;
import vn.daugia.service.PhienService;
import vn.daugia.service.SpDao;
import vn.daugia.service.VatPhamService;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/phien")
public class AdminPhienController {
    private final PhienService phienService;
    private final VatPhamService vpService;
    private final SpDao spDao;

    public AdminPhienController(PhienService phienService, VatPhamService vpService, SpDao spDao) {
        this.phienService = phienService;
        this.vpService = vpService;
        this.spDao = spDao;
    }

    @GetMapping
    public String list(@RequestParam(value = "tt", required = false) String tt,
                       @RequestParam(value = "q", required = false) String q,
                       Model m) {
        m.addAttribute("list", phienService.search(null, q, tt, null));
        m.addAttribute("tt", tt);
        m.addAttribute("q", q);
        m.addAttribute("vps", vpService.findSanSang());
        if (!m.containsAttribute("form")) {
            PhienForm f = new PhienForm();
            LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
            f.setBatDau(now.plusMinutes(3));
            f.setKetThuc(now.plusMinutes(10));
            m.addAttribute("form", f);
        }
        return "admin/phien";
    }

    @PostMapping("/tao")
    public String tao(@Valid @ModelAttribute("form") PhienForm f,
                      BindingResult br,
                      Model m,
                      RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("list", phienService.listAllForAdmin());
            m.addAttribute("vps", vpService.findSanSang());
            return "admin/phien";
        }
        try {
            spDao.taoPhien(f.getMaVP(), f.getGiaKD(), f.getBatDau(), f.getKetThuc());
            ra.addFlashAttribute("ok", "Tạo phiên đấu giá thành công!");
            return "redirect:/admin/phien";
        } catch (BizException ex) {
            m.addAttribute("err", ex.getMessage());
            m.addAttribute("list", phienService.listAllForAdmin());
            m.addAttribute("vps", vpService.findSanSang());
            return "admin/phien";
        }
    }

    @PostMapping("/{id}/huy")
    public String huy(@PathVariable int id, RedirectAttributes ra) {
        try {
            spDao.huyPhien(id);
            ra.addFlashAttribute("ok", "Huỷ phiên thành công! Tiền cọc đã được hoàn và vật phẩm đã sẵn sàng lại.");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/phien";
    }
}
