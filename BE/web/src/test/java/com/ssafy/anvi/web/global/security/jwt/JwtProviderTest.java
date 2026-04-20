package com.ssafy.anvi.web.global.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.ssafy.anvi.web.global.security.principal.CustomUserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

class JwtProviderTest {

    private final JwtProperties jwtProperties =
            new JwtProperties("your-very-long-secret-key-your-very-long-secret-key", 3600000L);

    private final JwtProvider jwtProvider = new JwtProvider(jwtProperties);

    @Test
    @DisplayName("정상적인 사용자 정보가 주어지면 Access Token을 생성한다.")
    void createAccessToken_Success() {
        // Given
        Integer userId = 1;
        String role = "ROLE_USER";

        // When
        String accessToken = jwtProvider.createAccessToken(userId, role);

        // Then
        assertThat(accessToken).isNotBlank();
    }

    @Test
    @DisplayName("정상적으로 생성된 토큰은 validateToken 호출 시 true를 반환한다.")
    void validateToken_Success() {
        // Given
        String accessToken = jwtProvider.createAccessToken(1, "ROLE_USER");

        // When
        boolean result = jwtProvider.validateToken(accessToken);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("변조된 토큰은 validateToken 호출 시 false를 반환한다.")
    void validateToken_InvalidToken_ReturnsFalse() {
        // Given
        String invalidToken = "invalid.token.value";

        // When
        boolean result = jwtProvider.validateToken(invalidToken);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("정상 토큰에서 Authentication을 추출할 수 있다.")
    void getAuthentication_Success() {
        // Given
        Integer userId = 1;
        String role = "ROLE_USER";
        String accessToken = jwtProvider.createAccessToken(userId, role);

        // When
        Authentication authentication = jwtProvider.getAuthentication(accessToken);

        // Then
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isInstanceOf(
                CustomUserPrincipal.class
        );

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();

        assertThat(principal.getUserId()).isEqualTo(userId);
        assertThat(principal.getRole()).isEqualTo(role);
        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .contains(role);
    }
}