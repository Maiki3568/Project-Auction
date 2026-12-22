package vn.daugia.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.daugia.dto.RegisterForm;
import vn.daugia.service.AuthBizService;
import vn.daugia.service.BizException;

@Controller
public class AuthController {
    private final AuthBizService authBiz;

    public AuthController(AuthBizService authBiz) {
        this.authBiz = authBiz;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model m) {
        if (!m.containsAttribute("form")) {
            m.addAttribute("form", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm f,
                           BindingResult br,
                           Model m,
                           RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "register";
        }
        try {
            authBiz.register(f);
            ra.addFlashAttribute("ok", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (BizException ex) {
            m.addAttribute("err", ex.getMessage());
            return "register";
        }
    }
}
