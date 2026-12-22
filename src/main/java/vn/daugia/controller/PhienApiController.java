package vn.daugia.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.PhienApiDto;
import vn.daugia.service.PhienService;

@RestController
public class PhienApiController {
    private final PhienService phienService;

    public PhienApiController(PhienService phienService) {
        this.phienService = phienService;
    }

    @GetMapping("/api/phien/{id}")
    public PhienApiDto get(@PathVariable int id, @AuthenticationPrincipal AuthUser me) {
        return phienService.getApiDto(id, me);
    }
}
