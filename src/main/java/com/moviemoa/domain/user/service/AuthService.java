package com.moviemoa.domain.user.service;

import com.moviemoa.domain.user.dto.*;
import com.moviemoa.domain.user.entity.User;
import com.moviemoa.domain.user.entity.UserRole;
import com.moviemoa.domain.user.repository.UserRepository;
import com.moviemoa.global.exception.BusinessException;
import com.moviemoa.global.exception.ErrorCode;
import com.moviemoa.global.jwt.JwtTokenProvider;
import com.moviemoa.global.jwt.TokenDto;
import com.moviemoa.infra.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisService redisService;

    @Value("${jwt.refresh-token-validity}")
    private long refreshTokenValidity;

    public UserInfoResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role(UserRole.ROLE_USER)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        return UserInfoResponse.from(savedUser);
    }

    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.isActive()) {
            throw new BusinessException(ErrorCode.USER_INACTIVE);
        }

        if (user.getPassword() == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                String.valueOf(user.getUserId()),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );

        TokenDto tokenDto = jwtTokenProvider.generateTokenDto(authentication);
        redisService.saveRefreshToken(user.getUserId(), tokenDto.getRefreshToken(), refreshTokenValidity);

        return new TokenResponse(
                tokenDto.getGrantType(),
                tokenDto.getAccessToken(),
                tokenDto.getRefreshToken(),
                tokenDto.getAccessTokenExpiresIn()
        );
    }

    public TokenResponse reissue(ReissueRequest request) {
        String refreshToken = request.refreshToken();

        String userId = jwtTokenProvider.getSubject(refreshToken);
        Long userIdLong = Long.parseLong(userId);

        String storedToken = redisService.getRefreshToken(userIdLong)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_NOT_FOUND));

        if (!storedToken.equals(refreshToken)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_MISMATCH);
        }

        User user = userRepository.findById(userIdLong)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                String.valueOf(user.getUserId()),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );

        TokenDto tokenDto = jwtTokenProvider.generateTokenDto(authentication);
        redisService.saveRefreshToken(userIdLong, tokenDto.getRefreshToken(), refreshTokenValidity);

        return new TokenResponse(
                tokenDto.getGrantType(),
                tokenDto.getAccessToken(),
                tokenDto.getRefreshToken(),
                tokenDto.getAccessTokenExpiresIn()
        );
    }

    public void logout(Long userId) {
        redisService.deleteRefreshToken(userId);
        log.debug("사용자 로그아웃 완료: userId={}", userId);
    }
}
