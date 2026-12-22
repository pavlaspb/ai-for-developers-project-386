package io.github.pavlaspb.calendar;

import java.util.UUID;

import io.github.pavlaspb.calendar.model.MeetingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class MeetingTypesApiTest {

	@Test
	void catalogStartsEmpty(@Autowired RestTestClient client) {
		assertCatalog(client, "[]");
	}

	@Test
	@DirtiesContext
	void listsFullMeetingTypesByDuration(@Autowired RestTestClient client, @Autowired CalendarStore calendar) {
		CatalogFixtures.populate(calendar);
		assertCatalog(client, """
				[
				  {"id":"07a53ea6-17ce-4d19-8fd0-941ff195a9b2","title":"Знакомство",
				   "description":"Вводный звонок","durationMinutes":30},
				  {"id":"17d7eb37-b142-475b-a925-3d59c9a9ebdc","title":"Разбор",
				   "description":"Обсудим проект и наметим следующие шаги.","durationMinutes":60}
				]
				""");
	}

	@Test
	@DirtiesContext
	void sortsSameDurationByTitleIgnoringCase(@Autowired RestTestClient client, @Autowired CalendarStore calendar) {
		for (var title : new String[]{"Язык", "ёж", "анализ"}) {
			calendar.addMeetingType(new MeetingType(UUID.randomUUID(), title, "Обсуждение",
					MeetingType.DurationMinutesEnum.NUMBER_15));
		}
		client.get().uri("/api/meeting-types").exchange()
				.expectStatus().isOk()
				.expectBody().consumeWith(OpenApiContract::assertResponse)
				.jsonPath("$[0].title").isEqualTo("анализ")
				.jsonPath("$[1].title").isEqualTo("ёж")
				.jsonPath("$[2].title").isEqualTo("Язык");
	}

	private static void assertCatalog(RestTestClient client, String expected) {
		client.get().uri("/api/meeting-types").exchange()
				.expectStatus().isOk()
				.expectHeader().contentType(MediaType.APPLICATION_JSON)
				.expectBody().consumeWith(OpenApiContract::assertResponse)
				.json(expected, JsonCompareMode.STRICT);
	}
}
