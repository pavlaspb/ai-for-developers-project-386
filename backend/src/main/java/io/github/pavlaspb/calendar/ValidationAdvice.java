package io.github.pavlaspb.calendar;

import java.util.Map;

import io.github.pavlaspb.calendar.model.ValidationError;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;

@RestControllerAdvice
class ValidationAdvice {
	@ExceptionHandler
	ResponseEntity<ValidationError> invalidFields(InvalidFieldsException error) {
		return invalid(error.fields);
	}

	@ExceptionHandler
	ResponseEntity<ValidationError> invalidParameter(MethodArgumentTypeMismatchException error) {
		return invalid(Map.of(error.getName(), "Неверный формат параметра."));
	}

	@ExceptionHandler
	ResponseEntity<ValidationError> invalidBody(HttpMessageNotReadableException error) {
		if (error.getCause() instanceof JacksonException cause && !cause.getPath().isEmpty()) {
			String field = cause.getPath().getFirst().getPropertyName();
			if (field != null) {
				return invalid(Map.of(field, field.equals("durationMinutes")
						? "Выберите 15, 30, 45 или 60 минут." : "Неверный формат поля."));
			}
		}
		return invalid(Map.of("body", "Неверный формат запроса."));
	}

	private ResponseEntity<ValidationError> invalid(Map<String, String> fields) {
		return ResponseEntity.badRequest().body(new ValidationError(ValidationError.CodeEnum.VALIDATION_ERROR, fields));
	}
}
