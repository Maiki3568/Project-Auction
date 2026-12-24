package vn.daugia.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import vn.daugia.service.BizException;

import java.util.Map;

@ControllerAdvice
public class GlobalAdvice {
    private static final Logger log = LoggerFactory.getLogger(GlobalAdvice.class);
    private final Fmt fmt;

    public GlobalAdvice(Fmt fmt) {
        this.fmt = fmt;
    }

    @ModelAttribute("me")
    public AuthUser me() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a != null && a.getPrincipal() instanceof AuthUser u) return u;
        return null;
    }

    @ModelAttribute("fmt")
    public Fmt fmt() {
        return fmt;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object notFound(NoResourceFoundException ex, HttpServletRequest req, HttpServletResponse res, Model m) {
        if (req.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Không tìm thấy tài nguyên"));
        }
        res.setStatus(404);
        m.addAttribute("msg", "Trang bạn tìm không tồn tại.");
        return "error";
    }

    @ExceptionHandler(BizException.class)
    public Object bizError(BizException ex, HttpServletRequest req, HttpServletResponse res, Model m) {
        if (req.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        }
        res.setStatus(400);
        m.addAttribute("msg", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public Object handleAny(Exception ex, HttpServletRequest req, HttpServletResponse res, Model m) {
        log.error("Lỗi xử lý tại {}: {}", req.getRequestURI(), ex.getMessage());
        if (req.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Đã xảy ra lỗi hệ thống."));
        }
        res.setStatus(500);
        m.addAttribute("msg", "Đã xảy ra lỗi khi xử lý yêu cầu. Vui lòng thử lại sau.");
        return "error";
    }
}
