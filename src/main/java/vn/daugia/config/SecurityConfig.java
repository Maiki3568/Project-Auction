package vn.daugia.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import java.net.URI;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           ObjectProvider<WebInvocationPrivilegeEvaluator> privilegeEvaluatorProvider) throws Exception {
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        AuthenticationSuccessHandler onSuccess = (req, res, auth) -> {
            SavedRequest saved = cache.getRequest(req, res);
            if (saved != null) {
                cache.removeRequest(req, res);
                String url = saved.getRedirectUrl();
                if ("GET".equalsIgnoreCase(saved.getMethod()) && url != null
                        && !url.contains("/login") && !url.contains("/error")
                        && !url.contains("favicon") && !url.contains("/api/")) {
                    try {
                        URI uri = URI.create(url);
                        boolean sameHost = uri.getHost() == null || uri.getHost().equalsIgnoreCase(req.getServerName());
                        String path = uri.getRawPath();
                        String ctx = req.getContextPath();
                        if (ctx != null && !ctx.isEmpty() && path != null && path.startsWith(ctx)) {
                            path = path.substring(ctx.length());
                        }
                        WebInvocationPrivilegeEvaluator evaluator = privilegeEvaluatorProvider.getIfAvailable();
                        if (sameHost && path != null && evaluator != null
                                && evaluator.isAllowed(ctx == null ? "" : ctx, path, "GET", auth)) {
                            res.sendRedirect(url);
                            return;
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Fall through to default role target
                    }
                }
            }
            String target = "/";
            if (auth.getPrincipal() instanceof AuthUser u) {
                target = u.isStaff() ? "/admin" : "/";
            }
            res.sendRedirect(target);
        };

        http
            .requestCache(c -> c.requestCache(cache))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/", "/phien", "/phien/*", "/vat-pham", "/vat-pham/*", "/api/phien/*").permitAll()
                .requestMatchers("/img/**", "/css/**", "/js/**", "/media/**", "/favicon.ico", "/login", "/register", "/error/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/phien/*/dang-ky", "/phien/*/dat-gia").hasRole("USER")
                .requestMatchers("/toi/ho-so", "/toi/doi-mat-khau").authenticated()
                .requestMatchers("/toi/**").hasRole("USER")
                .requestMatchers("/admin").hasAnyRole("QUAN_TRI", "DUYET", "GIAM_DINH", "DONG_GOI", "VAN_CHUYEN", "CSKH")
                .requestMatchers("/admin/nguoi-dung").hasAnyRole("QUAN_TRI", "CSKH")
                .requestMatchers("/admin/danh-muc/**", "/admin/phien/**", "/admin/nhan-vien/**").hasRole("QUAN_TRI")
                .requestMatchers(HttpMethod.GET, "/admin/vat-pham").hasAnyRole("QUAN_TRI", "GIAM_DINH", "DUYET")
                .requestMatchers(HttpMethod.POST, "/admin/vat-pham/luu").hasRole("QUAN_TRI")
                .requestMatchers(HttpMethod.POST, "/admin/vat-pham/*/giam-dinh").hasRole("GIAM_DINH")
                .requestMatchers(HttpMethod.POST, "/admin/vat-pham/*/duyet").hasRole("DUYET")
                .requestMatchers(HttpMethod.GET, "/admin/don-hang").hasAnyRole("DONG_GOI", "VAN_CHUYEN", "CSKH")
                .requestMatchers(HttpMethod.POST, "/admin/don-hang/*/dong-goi").hasRole("DONG_GOI")
                .requestMatchers(HttpMethod.POST, "/admin/don-hang/*/giao-hang").hasRole("VAN_CHUYEN")
                .requestMatchers("/admin/danh-gia/**").hasRole("CSKH")
                .anyRequest().authenticated()
            )
            .formLogin(f -> f
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(onSuccess)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(l -> l
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(e -> e.accessDeniedPage("/error/403"));

        return http.build();
    }
}
