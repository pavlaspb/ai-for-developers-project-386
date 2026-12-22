import "@typespec/http";
import "@typespec/openapi";
import "@typespec/openapi3";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

@service(#{ title: "Календарь звонков" })
namespace Calendar;

@format("uuid")
scalar Id extends string;

model MeetingType {
  id: Id;
  title: string;
  description: string;
  durationMinutes: 15 | 30 | 45 | 60;
}

@tag("MeetingTypes")
@route("/api/meeting-types")
@get
op listMeetingTypes(): MeetingType[];
