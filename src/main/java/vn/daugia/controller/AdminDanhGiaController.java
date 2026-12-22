package vn.daugia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.daugia.service.DonHangService;

@Controller
@RequestMapping("/admin/danh-gia")
public class AdminDanhGiaController {
    private final DonHangService dhService;

    public AdminDanhGiaController(DonHangService dhService) {
        this.dhService = dhService;
    }

    @GetMapping
    public String list(Model m) {
        m.addAttribute("list", dhService.listDanhGia());
        return "admin/danh-gia";
    }
}
