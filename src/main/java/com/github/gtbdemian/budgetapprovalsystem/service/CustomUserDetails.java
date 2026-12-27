package com.github.gtbdemian.budgetapprovalsystem.service;

import com.github.gtbdemian.budgetapprovalsystem.domain.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security 인증 정보를 담는 UserDetails 구현체
 *
 * Spring Security 기본 User 객체는 사번, 비밀번호, 문자열 권한("ROLE_MANAGER" 등)만 담을 수 있어서
 * 화면마다 도메인 User 정보(id, 이름, UserRole 등)가 필요할 때 DB를 다시 조회해야 했습니다.
 *
 * 이 클래스는 도메인 User 객체를 통째로 보관하여,
 * 로그인 시 한 번만 조회하고 이후에는 세션에서 꺼내 쓸 수 있도록 설계하였습니다.
 */
@Getter
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmployeeNumber();
    }
}
