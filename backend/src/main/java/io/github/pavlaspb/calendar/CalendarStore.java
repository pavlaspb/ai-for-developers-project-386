package io.github.pavlaspb.calendar;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import io.github.pavlaspb.calendar.model.MeetingType;
import org.springframework.stereotype.Component;

@Component
class CalendarStore {
	private final List<MeetingType> types = new ArrayList<>();

	synchronized void addMeetingType(MeetingType type) {
		types.add(type);
	}

	synchronized List<MeetingType> meetingTypes() {
		var titles = Collator.getInstance(Locale.forLanguageTag("ru"));
		titles.setStrength(Collator.SECONDARY);
		return types.stream()
				.sorted(Comparator.comparing((MeetingType type) -> type.durationMinutes().getValue())
						.thenComparing(MeetingType::title, titles))
				.toList();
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
