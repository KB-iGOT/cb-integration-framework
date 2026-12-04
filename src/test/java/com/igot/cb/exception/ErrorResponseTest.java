package com.igot.cb.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    private static ErrorResponse build(String code, String message, Map<String, String> errors, String httpStatusCode) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .errors(errors)
                .httpStatusCode(httpStatusCode)
                .build();
    }

    @Test
    void shouldBuildAndExposeFields() {
        Map<String, String> errors = Map.of("field", "is invalid");
        ErrorResponse errorResponse = build("CODE", "message", errors, "400");

        assertThat(errorResponse.getCode()).isEqualTo("CODE");
        assertThat(errorResponse.getMessage()).isEqualTo("message");
        assertThat(errorResponse.getErrors()).isEqualTo(errors);
        assertThat(errorResponse.getHttpStatusCode()).isEqualTo("400");
    }

    @Test
    void shouldExposeNullFieldsWhenNotSet() {
        ErrorResponse errorResponse = ErrorResponse.builder().build();

        assertThat(errorResponse.getCode()).isNull();
        assertThat(errorResponse.getMessage()).isNull();
        assertThat(errorResponse.getErrors()).isNull();
        assertThat(errorResponse.getHttpStatusCode()).isNull();
    }

    @Test
    void shouldBeEqualToItself() {
        ErrorResponse errorResponse = build("CODE", "message", Map.of("a", "b"), "400");

        assertThat(errorResponse)
                .isEqualTo(errorResponse)
                .hasSameHashCodeAs(errorResponse);
    }

    @Test
    void shouldNotBeEqualToNullOrDifferentType() {
        ErrorResponse errorResponse = build("CODE", "message", Map.of("a", "b"), "400");

        assertThat(errorResponse)
                .isNotEqualTo(null)
                .isNotEqualTo("some string");
    }

    @Test
    void shouldBeEqualWhenAllFieldsMatch() {
        Map<String, String> errors = Map.of("a", "b");
        ErrorResponse first = build("CODE", "message", errors, "400");
        ErrorResponse second = build("CODE", "message", errors, "400");

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("oneFieldDifferingResponses")
    void shouldNotBeEqualWhenOneFieldDiffers(String scenario, ErrorResponse first, ErrorResponse second) {
        assertThat(first).isNotEqualTo(second);
    }

    private static Stream<Arguments> oneFieldDifferingResponses() {
        Map<String, String> errors = Map.of("a", "b");
        return Stream.of(
                Arguments.of("code differs",
                        build("CODE", "message", errors, "400"),
                        build("OTHER", "message", errors, "400")),
                Arguments.of("message differs",
                        build("CODE", "message", errors, "400"),
                        build("CODE", "other message", errors, "400")),
                Arguments.of("errors differ",
                        build("CODE", "message", Map.of("a", "b"), "400"),
                        build("CODE", "message", Map.of("c", "d"), "400"))
        );
    }

    @Test
    void shouldNotBeEqualWhenHttpStatusCodeDiffers() {
        Map<String, String> errors = Map.of("a", "b");
        ErrorResponse first = build("CODE", "message", errors, "400");
        ErrorResponse second = build("CODE", "message", errors, "500");

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldNotBeEqualWhenOneFieldIsNullAndOtherIsNot() {
        ErrorResponse withCode = build("CODE", null, null, null);
        ErrorResponse withoutCode = build(null, null, null, null);

        assertThat(withCode).isNotEqualTo(withoutCode);
        assertThat(withoutCode).isNotEqualTo(withCode);
    }

    @Test
    void shouldNotBeEqualWhenMessageIsNullOnEitherSide() {
        ErrorResponse withMessage = build(null, "message", null, null);
        ErrorResponse withoutMessage = build(null, null, null, null);

        assertThat(withMessage).isNotEqualTo(withoutMessage);
        assertThat(withoutMessage).isNotEqualTo(withMessage);
    }

    @Test
    void shouldNotBeEqualWhenErrorsIsNullOnEitherSide() {
        ErrorResponse withErrors = build(null, null, Map.of("a", "b"), null);
        ErrorResponse withoutErrors = build(null, null, null, null);

        assertThat(withErrors).isNotEqualTo(withoutErrors);
        assertThat(withoutErrors).isNotEqualTo(withErrors);
    }

    @Test
    void shouldNotBeEqualWhenHttpStatusCodeIsNullOnEitherSide() {
        ErrorResponse withStatus = build(null, null, null, "400");
        ErrorResponse withoutStatus = build(null, null, null, null);

        assertThat(withStatus).isNotEqualTo(withoutStatus);
        assertThat(withoutStatus).isNotEqualTo(withStatus);
    }

    @Test
    void shouldBeEqualWhenAllFieldsAreNull() {
        ErrorResponse first = build(null, null, null, null);
        ErrorResponse second = build(null, null, null, null);

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void shouldExposeHumanReadableToString() {
        ErrorResponse errorResponse = build("CODE", "message", Map.of("a", "b"), "400");

        assertThat(errorResponse.toString())
                .contains("CODE")
                .contains("message")
                .contains("400");
    }

    @Test
    void builderShouldExposeHumanReadableToString() {
        ErrorResponse.ErrorResponseBuilder builder = ErrorResponse.builder()
                .code("CODE")
                .message("message")
                .errors(Map.of("a", "b"))
                .httpStatusCode("400");

        assertThat(builder.toString()).contains("CODE").contains("message").contains("400");
        assertThat(builder.build()).isNotNull();
    }
}
