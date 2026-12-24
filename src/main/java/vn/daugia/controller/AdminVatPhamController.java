package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.GiamDinhForm;
import vn.daugia.dto.VatPhamForm;
import vn.daugia.entity.VatPham;
import vn.daugia.service.BizException;
import vn.daugia.service.DanhMucService;
import vn.daugia.service.MediaStorageService;
import vn.daugia.service.SpDao;
import vn.daugia.service.VatPhamService;

import java.util.List;

@Controller
@RequestMapping("/admin/vat-pham")
public class AdminVatPhamController {
    private final VatPhamService vpService;
    private final DanhMucService dmService;
    private final MediaStorageService mediaService;
    private final SpDao spDao;

    public AdminVatPhamController(VatPhamService vpService, DanhMucService dmService,
                                  MediaStorageService mediaService, SpDao spDao) {
        this.vpService = vpService;
        this.dmService = dmService;
        this.mediaService = mediaService;
        this.spDao = spDao;
    }

    @GetMapping
    public String list(@RequestParam(value = "edit", required = false) Integer editId,
                       @RequestParam(value = "gd", required = false) Integer gdId,
                       @AuthenticationPrincipal AuthUser me,
                       Model m) {
        m.addAttribute("list", vpService.listAll());
        m.addAttribute("cats", dmService.treeList());
        if (me.hasRole("QUAN_TRI")) {
            if (!m.containsAttribute("form")) {
                VatPhamForm f = editId != null ? vpService.loadForm(editId) : new VatPhamForm();
                m.addAttribute("form", f);
            }
        }
        if (me.hasRole("GIAM_DINH") && gdId != null) {
            VatPham vp = vpService.findById(gdId);
            GiamDinhForm gf = new GiamDinhForm();
            gf.setNienDai(vp.getNienDai());
            gf.setTinhTrang(vp.getTinhTrang());
            m.addAttribute("gdTarget", vp);
            m.addAttribute("gdForm", gf);
        }
        return "admin/vat-pham";
    }

    @PostMapping("/luu")
    public String save(@Valid @ModelAttribute("form") VatPhamForm f,
                       BindingResult br,
                       @RequestParam(value = "files", required = false) MultipartFile[] files,
                       Model m,
                       RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("list", vpService.listAll());
            m.addAttribute("cats", dmService.treeList());
            return "admin/vat-pham";
        }
        List<String> uploaded = List.of();
        try {
            vpService.validateBeforeSaveByAdmin(f);
            mediaService.validateImages(files);
            uploaded = mediaService.storeImages(files);
            vpService.saveByAdmin(f, uploaded);
            ra.addFlashAttribute("ok", f.getMaVP() == null ? "Thêm vật phẩm thành công!" : "Cập nhật vật phẩm thành công!");
            return "redirect:/admin/vat-pham";
        } catch (BizException ex) {
            mediaService.deleteStoredImages(uploaded);
            m.addAttribute("err", ex.getMessage());
            m.addAttribute("list", vpService.listAll());
            m.addAttribute("cats", dmService.treeList());
            return "admin/vat-pham";
        } catch (RuntimeException ex) {
            mediaService.deleteStoredImages(uploaded);
            throw ex;
        }
    }

    @PostMapping("/{id}/giam-dinh")
    public String giamDinh(@PathVariable int id,
                           @Valid @ModelAttribute GiamDinhForm f,
                           BindingResult br,
                           RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("err", "Thông tin giám định không hợp lệ.");
            return "redirect:/admin/vat-pham?gd=" + id;
        }
        try {
            vpService.updateGiamDinh(id, f);
            ra.addFlashAttribute("ok", "Cập nhật thông tin giám định thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/vat-pham";
    }

    @PostMapping("/{id}/duyet")
    public String duyet(@PathVariable int id,
                        @AuthenticationPrincipal AuthUser me,
                        RedirectAttributes ra) {
        try {
            spDao.duyetVatPham(id, me.getId());
            ra.addFlashAttribute("ok", "Duyệt vật phẩm thành công! Vật phẩm đã sẵn sàng đấu giá.");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/vat-pham";
    }
}
