package com.ssafy.anvi.web.global.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ApiResponseTest {

    @Test
    @DisplayName("success(data)는 성공 응답 구조를 생성한다.")
    void success_WithData() {
        // Given
        String data = "hello";

        // When
        ApiResponse<String> response = ApiResponse.success(data);

        // Then
        assertThat(response.success()).isTrue();
        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("요청이 성공적으로 처리되었습니다.");
        assertThat(response.data()).isEqualTo("hello");
        assertThat(response.errors()).isNull();
    }

    @Test
    @DisplayName("success()는 data가 null인 성공 응답 구조를 생성한다.")
    void success_WithoutData() {
        // When
        ApiResponse<Void> response = ApiResponse.success(null);

        // Then
        assertThat(response.success()).isTrue();
        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.message()).isEqualTo("요청이 성공적으로 처리되었습니다.");
        assertThat(response.data()).isNull();
        assertThat(response.errors()).isNull();
    }

    @Test
    @DisplayName("fail(code, message)는 실패 응답 구조를 생성한다.")
    void fail_WithoutErrors() {
        // When
        ApiResponse<Void> response =
                ApiResponse.fail("COMMON-004", "요청한 리소스를 찾을 수 없습니다.");

        // Then
        assertThat(response.success()).isFalse();
        assertThat(response.code()).isEqualTo("COMMON-004");
        assertThat(response.message()).isEqualTo("요청한 리소스를 찾을 수 없습니다.");
        assertThat(response.data()).isNull();
        assertThat(response.errors()).isNull();
    }

    @Test
    @DisplayName("fail(code, message, errors)는 validation 에러 구조를 생성한다.")
    void fail_WithErrors() {
        // Given
        List<ApiResponse.FieldErrorDetail> errors = List.of(
                new ApiResponse.FieldErrorDetail("title", "", "시험명은 필수입니다.")
        );

        // When
        ApiResponse<Void> response =
                ApiResponse.fail("COMMON-002", "잘못된 요청입니다.", errors);

        // Then
        assertThat(response.success()).isFalse();
        assertThat(response.code()).isEqualTo("COMMON-002");
        assertThat(response.message()).isEqualTo("잘못된 요청입니다.");
        assertThat(response.data()).isNull();
        assertThat(response.errors()).hasSize(1);
        assertThat(response.errors().get(0).field()).isEqualTo("title");
        assertThat(response.errors().get(0).reason()).isEqualTo("시험명은 필수입니다.");
    }
}