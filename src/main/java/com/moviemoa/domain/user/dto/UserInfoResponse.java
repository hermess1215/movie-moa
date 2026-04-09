package com.moviemoa.domain.user.dto;

import com.moviemoa.domain.user.entity.User;
import com.moviemoa.domain.user.entity.UserRole;

public record UserInfoResponse(
        Long userId,
        String email,
        String nickname,
        String profileImage,
        UserRole role
) {
    public static UserInfoResponse from(User user) {
        return new UserInfoResponse(
                user.getUserId(),
                user.getEmail(),
                user.getNickname(),
                user.getProfileImage(),
                user.getRole()
        );
    }
}
