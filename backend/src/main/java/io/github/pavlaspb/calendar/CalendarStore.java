package io.github.pavlaspb.calendar;

import java.text.Collator;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import io.github.pavlaspb.calendar.model.BookingWindow;
import io.github.pavlaspb.calendar.model.MeetingType;
import org.springframework.stereotype.Component;

@Component
class CalendarStore {
	private final List<MeetingType> types = new ArrayList<>();

	private final List<CalendarRules.Interval> bookings = new ArrayList<>();
	private final Clock clock;

	CalendarStore(Clock clock) {
		this.clock = clock;
	}

	synchronized Optional<BookingWindow> slots(UUID id) {
		var now = clock.instant();
		bookings.removeIf(booking -> !booking.end().isAfter(now));
		return meetingType(id).map(type -> CalendarRules.window(now, type.durationMinutes().getValue().intValueExact(), bookings));
	}

	synchronized void addMeetingType(MeetingType type) {
		types.add(type);
	}

	synchronized Optional<MeetingType> meetingType(UUID id) {
		return types.stream().filter(type -> type.id().equals(id)).findFirst();
	}

	synchronized List<MeetingType> meetingTypes() {
		var titles = Collator.getInstance(Locale.forLanguageTag("ru"));
		titles.setStrength(Collator.SECONDARY);
		return types.stream()
				.sorted(Comparator.comparing((MeetingType type) -> type.durationMinutes().getValue())
						.thenComparing(MeetingType::title, titles))
				.toList();
	}

	synchronized void addBooking(CalendarRules.Interval booking) {
		bookings.add(booking);
	}

	synchronized MeetingType createMeetingType(String title, String description, MeetingType.DurationMinutesEnum duration) {
		if (types.stream().anyMatch(type -> type.title().equalsIgnoreCase(title) && type.durationMinutes() == duration)) {
			throw new DuplicateMeetingTypeException();
		}
		var type = new MeetingType(nextId(), title, description, duration);
		types.add(type);
		return type;
	}

	private UUID nextId() {
		while (true) {
			UUID id = UUID.randomUUID();
			if (types.stream().noneMatch(type -> type.id().equals(id))) {
				return id;
			}
		}
	}

	static class DuplicateMeetingTypeException extends RuntimeException {}
}
