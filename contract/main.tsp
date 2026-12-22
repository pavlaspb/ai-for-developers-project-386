import "@typespec/http";
import "@typespec/openapi";
import "@typespec/openapi3";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

@service(#{ title: "Календарь звонков" })
namespace Calendar;

@format("uuid")
scalar Id extends string;

model NewMeetingType {
  /** 1–100 символов после обрезки внешних пробелов. */
  title: string;
  /** 1–500 символов после обрезки внешних пробелов. */
  description: string;
  durationMinutes: 15 | 30 | 45 | 60;
}

model MeetingType {
  id: Id;
  ...NewMeetingType;
}

@tag("MeetingTypes")
@route("/api/meeting-types")
@get
op listMeetingTypes(): MeetingType[];

model ValidationError {
  code: "VALIDATION_ERROR";
  fields: Record<string>;
}

model MeetingTypeNotFound {
  code: "MEETING_TYPE_NOT_FOUND";
  message: string;
}

alias MeetingTypeError = {
  @statusCode status: 400;
  @body error: ValidationError;
} | {
  @statusCode status: 404;
  @body error: MeetingTypeNotFound;
};

model Slot {
  start: offsetDateTime;
  end: offsetDateTime;
  status: "AVAILABLE" | "BUSY" | "TOO_SOON";
}

model BookingWindow {
  ownerTimeZone: string;
  windowStart: offsetDateTime;
  windowEnd: offsetDateTime;
  slots: Slot[];
}

@tag("GuestCalendar")
@route("/api/meeting-types/{id}")
@get
op getMeetingType(@path id: Id): MeetingType | MeetingTypeError;

@tag("GuestCalendar")
@route("/api/meeting-types/{id}/slots")
@get
op listSlots(@path id: Id): BookingWindow | MeetingTypeError;

model MeetingTypeAlreadyExists {
  code: "MEETING_TYPE_ALREADY_EXISTS";
  fields: Record<string>;
}

@tag("MeetingTypes")
@route("/api/meeting-types")
@post
op createMeetingType(@body newMeetingType: NewMeetingType): {
  @statusCode status: 201;
  @body body: MeetingType;
} | {
  @statusCode status: 400;
  @body error: ValidationError;
} | {
  @statusCode status: 409;
  @body error: MeetingTypeAlreadyExists;
};
