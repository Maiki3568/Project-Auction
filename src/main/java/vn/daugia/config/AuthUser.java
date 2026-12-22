package vn.daugia.config;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AuthUser implements UserDetails {
    private final Integer id;
    private final String username;
    private final String password;
    private final String hoTen;
    private final String role;
    private final boolean staff;

    public AuthUser(Integer id, String username, String password, String hoTen, String role, boolean staff) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.hoTen = hoTen;
        this.role = role;
        this.staff = staff;
    }

    public Integer getId() { return id; }
    public String getHoTen() { return hoTen; }
    public String getRole() { return role; }
    public boolean isStaff() { return staff; }
    public boolean isUser() { return !staff && "USER".equals(role); }
    public boolean hasRole(String r) { return role.equals(r); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }
}
