package com.lli.service;

import com.lli.dto.*;
import com.lli.model.*;
import com.lli.repository.*;
import com.lli.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final AccountRepository accountRepo;
    private final MembershipRepository membershipRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, AccountRepository accountRepo,
                       MembershipRepository membershipRepo, PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.accountRepo = accountRepo;
        this.membershipRepo = membershipRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        Account account = new Account();
        account.setName(req.accountName());
        account = accountRepo.save(account);

        User user = new User();
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName());
        user = userRepo.save(user);

        Membership membership = new Membership();
        membership.setUser(user);
        membership.setAccount(account);
        membership.setRole(Membership.Role.ACCOUNT_ADMIN);
        membershipRepo.save(membership);

        String token = jwtUtil.generateToken(user.getId(), account.getId(), user.getEmail(), membership.getRole().name());
        return new AuthResponse(token, user.getId(), account.getId(), user.getEmail(), membership.getRole().name());
    }

    public AuthResponse login(AuthRequest req) {
        User user = userRepo.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        Membership membership = membershipRepo.findByUserId(user.getId()).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No account membership found"));

        String token = jwtUtil.generateToken(user.getId(), membership.getAccount().getId(),
                user.getEmail(), membership.getRole().name());
        return new AuthResponse(token, user.getId(), membership.getAccount().getId(),
                user.getEmail(), membership.getRole().name());
    }
}
