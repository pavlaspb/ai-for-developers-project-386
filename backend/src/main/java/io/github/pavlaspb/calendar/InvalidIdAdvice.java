package io.github.pavlaspb.calendar;

import java.util.Map;

import io.github.pavlaspb.calendar.model.ValidationError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
class InvalidIdAdvice {
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<ValidationError> invalidId(MethodArgumentTypeMismatchException error) {
		return ResponseEntity.badRequest().body(new ValidationError(ValidationError.CodeEnum.VALIDATION_ERROR,
				Map.of(error.getName(), "Неверный идентификатор")));
	}
}
