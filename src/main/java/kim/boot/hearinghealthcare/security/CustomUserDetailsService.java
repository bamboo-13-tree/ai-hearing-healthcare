package kim.boot.hearinghealthcare.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberRepository members;

    public CustomUserDetailsService(MemberRepository members) {
        this.members = members;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) {
        var member = members.findByLoginId(loginId)
                .filter(row -> "USER".equals(row.getRole()) || "ADMIN".equals(row.getRole()))
                .filter(row -> row.getPasswordHash() != null && row.getPasswordHash().startsWith("$argon2id$"))
                .orElseThrow(() -> new UsernameNotFoundException("INVALID_CREDENTIALS"));
        return User.withUsername(member.getLoginId())
                .password(member.getPasswordHash())
                .roles(member.getRole())
                .build();
    }
}
