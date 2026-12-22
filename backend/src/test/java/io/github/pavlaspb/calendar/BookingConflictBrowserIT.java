package io.github.pavlaspb.calendar;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = "spring.web.resources.static-locations=file:../frontend/dist/")
@AutoConfigureRestTestClient
@DirtiesContext
class BookingConflictBrowserIT {
	@LocalServerPort int port;
	@TestBean Clock clock;
	@Autowired RestTestClient client;
	@Autowired JsonMapper json;

	static Clock clock() {
		return Clock.fixed(Instant.parse("2027-03-05T07:00:00Z"), ZoneOffset.UTC);
	}

	@Test
	void guestsResolveAnOverlapAcrossMeetingTypes(@Autowired CalendarStore store) {
		CatalogFixtures.populate(store);
		try (var playwright = Playwright.create(); var browser = playwright.chromium().launch()) {
			var options = new Browser.NewContextOptions().setTimezoneId("Europe/Belgrade");
			var a = browser.newContext(options).newPage();
			var b = browser.newContext(options).newPage();
			fill(a, "07a53ea6-17ce-4d19-8fd0-941ff195a9b2", "10:30–11:00", "Лиса", "fox@example.org");
			fill(b, "17d7eb37-b142-475b-a925-3d59c9a9ebdc", "10:00–11:00", "Волк", "wolf@example.org");
			var review = confirm(b, "10:00", "11:00");
			assertThat(a.getByLabel("Комментарий")).isFocused();
			assertThat(button(a, "10:30–11:00")).hasAttribute("aria-pressed", "true");

			var conflict = submit(a);
			assertEquals(409, conflict.status());
			assertEquals("SLOT_BUSY", json.readTree(conflict.body()).path("code").asString());
			assertThat(a.getByText("Это время уже заняли, выберите другое")).isVisible();
			assertThat(button(a, "10:30–11:00 Занято")).isDisabled();
			assertThat(button(a, "10:30–11:00 Занято")).hasAttribute("aria-pressed", "false");
			assertThat(button(a, "10:45–11:15 Занято")).isDisabled();
			assertThat(button(a, "11:00–11:30")).isEnabled();
			assertThat(button(a, "Подтвердить запись")).isDisabled();
			assertThat(a.getByLabel("Имя или псевдоним")).hasValue("Лиса");
			assertThat(a.getByLabel("Email")).hasValue("fox@example.org");
			assertThat(a.getByLabel("Комментарий")).hasValue("Обсудим проект");
			assertSchedule(review);

			button(a, "11:00–11:30").click();
			var intro = confirm(a, "11:00", "11:30");
			assertNotEquals(key(conflict), key(intro));
			assertSchedule(review, intro);
		}
	}

	private void fill(Page page, String type, String interval, String name, String email) {
		page.clock().setFixedTime(clock.millis());
		page.navigate("http://127.0.0.1:" + port + "/book/" + type);
		button(page, interval).click();
		page.getByLabel("Имя или псевдоним").fill(name);
		page.getByLabel("Email").fill(email);
		page.getByLabel("Комментарий").fill("Обсудим проект");
	}

	private Locator button(Page page, String name) {
		return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
	}

	private Response submit(Page page) {
		return page.waitForResponse(r -> r.request().method().equals("POST") && r.url().endsWith("/api/bookings"),
				() -> button(page, "Подтвердить запись").click());
	}

	private Response confirm(Page page, String start, String end) {
		var response = submit(page);
		assertEquals(201, response.status());
		var confirmation = json.readTree(response.body());
		assertEquals("2027-03-05T" + start + ":00+01:00", confirmation.path("start").asString());
		assertEquals("2027-03-05T" + end + ":00+01:00", confirmation.path("end").asString());
		assertThat(page.getByText("Запись подтверждена")).isVisible();
		assertThat(page.getByText(start + "–" + end)).isVisible();
		return response;
	}

	private UUID key(Response response) {
		return UUID.fromString(response.request().headerValue("Idempotency-Key"));
	}

	private void assertSchedule(Response... confirmations) {
		var result = client.get().uri("/api/bookings").exchange().expectStatus().isOk()
				.expectBody().consumeWith(OpenApiContract::assertResponse).returnResult();
		JsonNode bookings = json.readTree(result.getResponseBody()).path("bookings");
		assertEquals(confirmations.length, bookings.size());
		for (int i = 0; i < confirmations.length; i++) {
			var response = confirmations[i];
			assertEquals(json.readTree(response.body()).path("id"), bookings.get(i).path("id"));
			assertEquals(json.readTree(response.request().postData()).path("guestName"), bookings.get(i).path("guestName"));
		}
	}
}
