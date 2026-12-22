package io.github.pavlaspb.calendar;

import java.util.UUID;

import io.github.pavlaspb.calendar.api.GuestCalendarApi;
import io.github.pavlaspb.calendar.model.BookingWindow;
import io.github.pavlaspb.calendar.model.MeetingType;
import io.github.pavlaspb.calendar.model.MeetingTypeNotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@RestController
record GuestCalendarController(CalendarStore calendar) implements GuestCalendarApi {
	@Override
	public ResponseEntity<MeetingType> getMeetingType(UUID id) {
		return ResponseEntity.ok(calendar.meetingType(id).orElseThrow(UnknownType::new));
	}

	@Override
	public ResponseEntity<BookingWindow> listSlots(UUID id) {
		return ResponseEntity.ok(calendar.slots(id).orElseThrow(UnknownType::new));
	}

	private static final class UnknownType extends RuntimeException {}

	@ExceptionHandler(UnknownType.class)
	ResponseEntity<MeetingTypeNotFound> unknownType() {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
				new MeetingTypeNotFound(MeetingTypeNotFound.CodeEnum.MEETING_TYPE_NOT_FOUND, "Тип встречи не найден"));
	}
}
