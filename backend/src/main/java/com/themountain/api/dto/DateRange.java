package com.themountain.api.dto;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;

/**
 * 날짜가 현실적인 범위인지 검사한다. 하한은 1990-01-01, 상한은 오늘 + maxFutureDays 이다.
 * 실제로 일어난 일(입고·판매·근태 등)은 기본값 0(미래 금지), 계획·예정·적용일은 maxFutureDays 를 지정한다.
 * LocalDate·LocalDateTime 모두 날짜 부분만 비교한다. 값이 없으면(null) 검사하지 않는다.
 */
@Documented
@Constraint(validatedBy = DateRange.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface DateRange {
    String message() default "날짜가 올바르지 않습니다.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** 오늘로부터 며칠 뒤까지 허용하는지. 0이면 오늘까지. */
    int maxFutureDays() default 0;

    LocalDate MIN_DATE = LocalDate.of(1990, 1, 1);

    class Validator implements ConstraintValidator<DateRange, Temporal> {
        private int maxFutureDays;

        @Override
        public void initialize(DateRange annotation) {
            this.maxFutureDays = annotation.maxFutureDays();
        }

        @Override
        public boolean isValid(Temporal value, ConstraintValidatorContext context) {
            if (value == null) return true;
            LocalDate date;
            if (value instanceof LocalDate d) date = d;
            else if (value instanceof LocalDateTime dt) date = dt.toLocalDate();
            else return true;

            LocalDate max = LocalDate.now().plusDays(maxFutureDays);
            if (!date.isBefore(MIN_DATE) && !date.isAfter(max)) return true;

            context.disableDefaultConstraintViolation();
            String message = date.isBefore(MIN_DATE)
                    ? "날짜는 1990-01-01 이후여야 합니다."
                    : (maxFutureDays == 0
                    ? "오늘 이후 날짜는 입력할 수 없습니다."
                    : "날짜는 " + max + " 이전이어야 합니다.");
            context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
            return false;
        }
    }
}
