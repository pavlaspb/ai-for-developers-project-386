package io.github.pavlaspb.calendar;

import java.util.List;

import io.github.pavlaspb.calendar.api.MeetingTypesApi;
import io.github.pavlaspb.calendar.model.MeetingType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
record MeetingTypesController(CalendarStore calendar) implements MeetingTypesApi {

	@Override
	public ResponseEntity<List<MeetingType>> listMeetingTypes() {
		return ResponseEntity.ok(calendar.meetingTypes());
	}
}
