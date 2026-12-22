package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.dto.NhanVienForm;
import vn.daugia.service.BizException;
import vn.daugia.service.NhanVienService;

@Controller
@RequestMapping("/admin/nhan-vien")
public class AdminNhanVienController {
    private final NhanVienService nvService;

    public AdminNhanVienController(NhanVienService nvService) {
        this.nvService = nvService;
    }

    @GetMapping
    public String list(@RequestParam(value = "edit", required = false) Integer editId, Model m) {
        m.addAttribute("list", nvService.findAll());
        m.addAttribute("roles", NhanVienService.VALID_ROLES);
        if (!m.containsAttribute("form")) {
            m.addAttribute("form", editId != null ? nvService.loadForm(editId) : new NhanVienForm());
        }
        return "admin/nhan-vien";
    }

    @PostMapping("/luu")
    public String save(@Valid @ModelAttribute("form") NhanVienForm f,
                       BindingResult br,
                       Model m,
                       RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("list", nvService.findAll());
            m.addAttribute("roles", NhanVienService.VALID_ROLES);
            return "admin/nhan-vien";
        }
        try {
            nvService.save(f);
            ra.addFlashAttribute("ok", f.getMaNV() == null ? "Thêm nhân viên thành công!" : "Cập nhật nhân viên thành công!");
            return "redirect:/admin/nhan-vien";
        } catch (BizException ex) {
            m.addAttribute("err", ex.getMessage());
            m.addAttribute("list", nvService.findAll());
            m.addAttribute("roles", NhanVienService.VALID_ROLES);
            return "admin/nhan-vien";
        }
    }
}
