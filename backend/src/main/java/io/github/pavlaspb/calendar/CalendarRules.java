package io.github.pavlaspb.calendar;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import io.github.pavlaspb.calendar.model.BookingWindow;
import io.github.pavlaspb.calendar.model.Slot;

final class CalendarRules {
	static final ZoneId OWNER_ZONE = ZoneId.of("Europe/Belgrade");
	static final LocalTime OPEN = LocalTime.of(9, 0);
	static final LocalTime CLOSE = LocalTime.of(18, 0);
	static final int STEP_MINUTES = 15;
	static final int WINDOW_DAYS = 14;

	record Interval(Instant start, Instant end) {}

	static Slot.StatusEnum status(Instant now, Interval slot, List<Interval> bookings) {
		for (var booking : bookings) {
			if (slot.start().isBefore(booking.end()) && booking.start().isBefore(slot.end())) {
				return Slot.StatusEnum.BUSY;
			}
		}
		var earliest = now.plusSeconds(30).truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.HOURS);
		return slot.start().isBefore(earliest) ? Slot.StatusEnum.TOO_SOON : Slot.StatusEnum.AVAILABLE;
	}

	static BookingWindow window(Instant now, int minutes, List<Interval> bookings) {
		var first = now.atZone(OWNER_ZONE).toLocalDate();
		var limit = first.plusDays(WINDOW_DAYS);
		var slots = new ArrayList<Slot>();
		for (var date = first; date.isBefore(limit); date = date.plusDays(1)) {
			if (date.getDayOfWeek().getValue() > 5) {
				continue;
			}
			var closing = date.atTime(CLOSE).atZone(OWNER_ZONE).toOffsetDateTime();
			var start = date.atTime(OPEN).atZone(OWNER_ZONE).toOffsetDateTime();
			while (!start.plusMinutes(minutes).isAfter(closing)) {
				if (start.toInstant().isAfter(now)) {
					var end = start.plusMinutes(minutes);
					var interval = new Interval(start.toInstant(), end.toInstant());
					slots.add(new Slot(start, end, status(now, interval, bookings)));
				}
				start = start.plusMinutes(STEP_MINUTES);
			}
		}
		return new BookingWindow(OWNER_ZONE.getId(), first.atStartOfDay(OWNER_ZONE).toOffsetDateTime(),
				limit.atStartOfDay(OWNER_ZONE).toOffsetDateTime(), slots);
	}
}
