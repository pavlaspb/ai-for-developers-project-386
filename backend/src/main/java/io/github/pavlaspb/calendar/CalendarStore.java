package io.github.pavlaspb.calendar;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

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
}
