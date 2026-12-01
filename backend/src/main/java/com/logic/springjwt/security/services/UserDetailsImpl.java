package com.logic.springjwt.security.services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class UserDetailsImpl implements UserDetails {

    private String userid;
    private String username;
    private String fullName;
    private String email;
    @JsonIgnore
    private String password;
    private UserRole canonicalRole;
    private boolean active;
    private boolean mustChangePassword;
    private boolean emailVerified = true;
    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(String userid, String username, String email, String password,
                           Collection<? extends GrantedAuthority> authorities) {
        this(userid, username, null, email, password, null, true, false, true, authorities);
    }

    public UserDetailsImpl(String userid, String username, String fullName, String email, String password,
                           UserRole canonicalRole, boolean active, boolean mustChangePassword,
                           Collection<? extends GrantedAuthority> authorities) {
        this(userid, username, fullName, email, password, canonicalRole, active, mustChangePassword, true, authorities);
    }

    public UserDetailsImpl(String userid, String username, String fullName, String email, String password,
                           UserRole canonicalRole, boolean active, boolean mustChangePassword, boolean emailVerified,
                           Collection<? extends GrantedAuthority> authorities) {
        this.userid = userid;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.canonicalRole = canonicalRole;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
        this.emailVerified = emailVerified;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(User user) {
        UserRole canonical = user.getRole() != null ? user.getRole().canonical() : UserRole.MEDIA_OFFICER;
        GrantedAuthority authority = new SimpleGrantedAuthority(canonical.springAuthority());

        return new UserDetailsImpl(
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPassword(),
                canonical,
                user.isActive(),
                user.isMustChangePassword(),
                user.isEmailVerified(),
                Collections.singletonList(authority)
        );
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getCanonicalRole() {
        if (canonicalRole != null) {
            return canonicalRole;
        }
        if (authorities != null && !authorities.isEmpty()) {
            String first = authorities.iterator().next().getAuthority();
            try {
                return UserRole.parseCmsRole(first);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return UserRole.MEDIA_OFFICER;
    }

    public String getRoleName() {
        return getCanonicalRole().name();
    }

    public List<String> getPermissions() {
        return getCanonicalRole().permissions();
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public String getUserid() {
        return userid;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(userid, user.userid);
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }
}
