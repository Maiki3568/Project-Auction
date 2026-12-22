package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.dto.DanhMucForm;
import vn.daugia.entity.DanhMuc;
import vn.daugia.service.BizException;
import vn.daugia.service.DanhMucService;

@Controller
@RequestMapping("/admin/danh-muc")
public class AdminDanhMucController {
    private final DanhMucService dmService;

    public AdminDanhMucController(DanhMucService dmService) {
        this.dmService = dmService;
    }

    @GetMapping
    public String list(@RequestParam(value = "edit", required = false) Integer editId, Model m) {
        m.addAttribute("nodes", dmService.treeList());
        if (!m.containsAttribute("form")) {
            DanhMucForm f = new DanhMucForm();
            if (editId != null) {
                DanhMuc d = dmService.findById(editId);
                f.setMaDM(d.getMaDM());
                f.setTenDM(d.getTenDM());
                f.setMoTa(d.getMoTa());
                f.setMaCha(d.getMaCha());
            }
            m.addAttribute("form", f);
        }
        return "admin/danh-muc";
    }

    @PostMapping("/luu")
    public String save(@Valid @ModelAttribute("form") DanhMucForm f,
                       BindingResult br,
                       Model m,
                       RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("nodes", dmService.treeList());
            return "admin/danh-muc";
        }
        try {
            dmService.save(f);
            ra.addFlashAttribute("ok", f.getMaDM() == null ? "Thêm danh mục thành công!" : "Cập nhật danh mục thành công!");
            return "redirect:/admin/danh-muc";
        } catch (BizException ex) {
            m.addAttribute("err", ex.getMessage());
            m.addAttribute("nodes", dmService.treeList());
            return "admin/danh-muc";
        }
    }
}
