package vn.daugia.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.DanhGiaForm;
import vn.daugia.dto.PasswordForm;
import vn.daugia.dto.ProfileForm;
import vn.daugia.entity.NguoiDung;
import vn.daugia.entity.NhanVien;
import vn.daugia.service.AuthBizService;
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
    private final AuthBizService authBiz;
    private final SpDao spDao;

    public ToiController(PhienService phienService, DonHangService dhService,
                         AuthBizService authBiz, SpDao spDao) {
        this.phienService = phienService;
        this.dhService = dhService;
        this.authBiz = authBiz;
        this.spDao = spDao;
    }

    @GetMapping("/ho-so")
    public String hoSo(@AuthenticationPrincipal AuthUser me, Model m) {
        if (me.isStaff()) {
            NhanVien nv = authBiz.getNhanVien(me.getId());
            m.addAttribute("nv", nv);
        } else {
            NguoiDung nd = authBiz.getNguoiDung(me.getId());
            m.addAttribute("nd", nd);
            if (!m.containsAttribute("profileForm")) {
                ProfileForm pf = new ProfileForm();
                pf.setHoTen(nd.getHoTen());
                pf.setEmail(nd.getEmail());
                pf.setSdt(nd.getSdt());
                pf.setDiaChi(nd.getDiaChi());
                m.addAttribute("profileForm", pf);
            }
            var dks = phienService.listDangKyCuaToi(me.getId());
            var dhs = dhService.listByUser(me.getId());
            m.addAttribute("soDangKy", dks.size());
            m.addAttribute("soDonHang", dhs.size());
            m.addAttribute("soHoanCoc", dks.stream().filter(r -> "DA_HOAN".equals(r.trangThaiTT())).count());
        }
        if (!m.containsAttribute("pwForm")) {
            m.addAttribute("pwForm", new PasswordForm());
        }
        return "toi/ho-so";
    }

    @PostMapping("/ho-so")
    public String capNhatHoSo(@Valid @ModelAttribute("profileForm") ProfileForm pf,
                              BindingResult br,
                              @AuthenticationPrincipal AuthUser me,
                              HttpServletRequest req,
                              RedirectAttributes ra) {
        if (me.isStaff()) {
            ra.addFlashAttribute("err", "Tài khoản nhân viên do Quản trị viên cập nhật thông tin.");
            return "redirect:/toi/ho-so";
        }
        if (br.hasErrors()) {
            ra.addFlashAttribute("err", br.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/toi/ho-so";
        }
        try {
            NguoiDung updated = authBiz.updateProfile(me.getId(), pf);
            AuthUser fresh = new AuthUser(me.getId(), updated.getTenDN(), updated.getMatKhau(),
                    updated.getHoTen(), me.getRole(), me.isStaff());
            Authentication cur = SecurityContextHolder.getContext().getAuthentication();
            Authentication next = new UsernamePasswordAuthenticationToken(
                    fresh, cur != null ? cur.getCredentials() : null, fresh.getAuthorities());
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(next);
            SecurityContextHolder.setContext(ctx);
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, ctx);
            }
            ra.addFlashAttribute("ok", "Cập nhật hồ sơ cá nhân thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/toi/ho-so";
    }

    @PostMapping("/doi-mat-khau")
    public String doiMatKhau(@Valid @ModelAttribute("pwForm") PasswordForm f,
                             BindingResult br,
                             @AuthenticationPrincipal AuthUser me,
                             RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("err", br.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/toi/ho-so";
        }
        try {
            authBiz.changePassword(me, f);
            ra.addFlashAttribute("ok", "Đổi mật khẩu thành công!");
        } catch (BizException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/toi/ho-so";
    }

    @GetMapping("/thanh-toan")
    public String thanhToanList(@AuthenticationPrincipal AuthUser me, Model m) {
        m.addAttribute("list", dhService.listThanhToanByUser(me.getId()));
        return "toi/thanh-toan";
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
