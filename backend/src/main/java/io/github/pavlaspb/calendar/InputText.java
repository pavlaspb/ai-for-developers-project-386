package io.github.pavlaspb.calendar;

final class InputText {
	static String trim(String value) {
		return value == null ? "" : value.replaceAll("(?U)^\\s+|(?<!\\s)\\s+$", "");
	}
}
