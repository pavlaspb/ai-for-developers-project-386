package io.github.pavlaspb.calendar;

import java.time.ZoneOffset;
import java.util.HashMap;

import io.github.pavlaspb.calendar.model.NewBooking;

final class BookingInput {
	static NewBooking validated(NewBooking request) {
		var name = trim(request.guestName());
		var email = trim(request.guestEmail());
		var comment = trim(request.comment());
		var fields = new HashMap<String, String>();
		if (request.meetingTypeId() == null) {
			fields.put("meetingTypeId", "Выберите тип встречи.");
		}
		if (request.start() == null) {
			fields.put("start", "Укажите время начала со смещением.");
		}
		if (name.isEmpty() || name.codePointCount(0, name.length()) > 100) {
			fields.put("guestName", "Введите имя от 1 до 100 символов.");
		}
		if (email.codePointCount(0, email.length()) > 254 || !email.matches("(?U)[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+")) {
			fields.put("guestEmail", "Введите email до 254 символов, например fox@example.org.");
		}
		if (comment.codePointCount(0, comment.length()) > 500) {
			fields.put("comment", "Сократите комментарий до 500 символов.");
		}
		if (!fields.isEmpty()) {
			throw new InvalidFieldsException(fields);
		}
		return new NewBooking(request.meetingTypeId(), request.start().withOffsetSameInstant(ZoneOffset.UTC),
				name, email, comment.isEmpty() ? null : comment);
	}

	private static String trim(String value) {
		return value == null ? "" : value.replaceAll("(?U)^\\s+|(?<!\\s)\\s+$", "");
	}
}
