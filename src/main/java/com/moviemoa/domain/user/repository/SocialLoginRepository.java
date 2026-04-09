package com.moviemoa.domain.user.repository;

import com.moviemoa.domain.user.entity.SocialLogin;
import com.moviemoa.domain.user.entity.SocialProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SocialLoginRepository extends JpaRepository<SocialLogin, Long> {
    Optional<SocialLogin> findByProviderAndProviderId(SocialProvider provider, String providerId);
}
