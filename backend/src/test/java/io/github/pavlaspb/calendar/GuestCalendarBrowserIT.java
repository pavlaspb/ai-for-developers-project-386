package io.github.pavlaspb.calendar;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import io.github.pavlaspb.calendar.model.MeetingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.convention.TestBean;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = "spring.web.resources.static-locations=file:../frontend/dist/")
@DirtiesContext
class GuestCalendarBrowserIT {
	@LocalServerPort
	int port;

	@TestBean
	Clock clock;

	static Clock clock() {
		return Clock.fixed(Instant.parse("2027-02-20T07:00:00Z"), ZoneOffset.UTC);
	}

	@Test
	void selectsLastSlotOnFifteenthLocalDateInTokyo(@Autowired CalendarStore calendar) {
		var type = new MeetingType(UUID.randomUUID(), "Разбор", "Ревью проекта",
				MeetingType.DurationMinutesEnum.NUMBER_45);
		calendar.addMeetingType(type);
		try (var playwright = Playwright.create(); var browser = playwright.chromium().launch()) {
			var page = browser.newPage(new Browser.NewPageOptions()
					.setTimezoneId("Asia/Tokyo").setViewportSize(375, 820));
			page.clock().setFixedTime(clock.millis());
			var url = "http://127.0.0.1:" + port + "/book";
			page.navigate(url);
			page.getByText("Выбрать время").click();
			assertThat(page).hasURL(url + "/" + type.id());
			assertThat(page.getByText("Asia/Tokyo")).isVisible();
			page.reload();
			assertThat(page.getByText("Ревью проекта")).isVisible();
			assertThat(page.getByText("45 минут")).isVisible();
			page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("6 марта 2027")).click();
			var slot = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("01:15–02:00"));
			slot.click();
			assertThat(slot).hasAttribute("aria-pressed", "true");
			assertThat(page.getByRole(AriaRole.STATUS)).containsText("01:15–02:00");
			org.assertj.core.api.Assertions.assertThat(page.evaluate(
					"document.documentElement.scrollWidth <= window.innerWidth")).isEqualTo(true);
		}
	}
}
