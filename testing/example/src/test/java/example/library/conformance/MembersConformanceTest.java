package example.library.conformance;

import static example.library.data.LookingGlass.HUMPTY_DUMPTY;
import static example.library.data.Wonderland.WHITE_RABBIT;
import static example.library.helper.ApiResponses.error;
import static example.library.helper.JsonReference.assertMatchesReference;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import example.library.data.Dates;
import example.library.data.LookingGlass;
import example.library.data.Wonderland;
import example.library.http.ApiError;

class MembersConformanceTest {

    private static final String MEMBERS = "/libraries/{id}/members";

    @Case(value = "CASE-001", expected = "Every member of the library, with all fields")
    void allMembers(CaseRun run) {
        String json = run.given().get(MEMBERS, Wonderland.LIBRARY.id())
                .then().statusCode(HTTP_OK).extract().asString();

        assertMatchesReference("wonderland-members.json", json, Dates.TOKENS);
    }

    @Case(value = "CASE-002", expected = "Only the members with a loan that is past its due date")
    void membersWhoAreLate(CaseRun run) {
        List<String> names = run.given().queryParam("late", true).get(MEMBERS, Wonderland.LIBRARY.id())
                .then().statusCode(HTTP_OK).extract().path("name");

        assertThat(names).containsExactly(WHITE_RABBIT.name());
    }

    @Case(value = "CASE-003", expected = "Only the member of the library in the request")
    void sameCardNumberInTwoLibraries(CaseRun run) {
        List<String> names = run.given().get(MEMBERS, LookingGlass.LIBRARY.id())
                .then().statusCode(HTTP_OK).extract().path("name");

        assertThat(names).containsExactly(HUMPTY_DUMPTY.name());
    }

    @Case(value = "CASE-004", expected = "Status 404")
    void unknownLibrary(CaseRun run) {
        run.given().get(MEMBERS, UUID.randomUUID()).then().spec(error(ApiError.UNKNOWN_LIBRARY));
    }

    @Case(value = "CASE-005", expected = "Status 400, and not a list that is not filtered")
    void unknownParameter(CaseRun run) {
        run.given().queryParam("overdue", true).get(MEMBERS, Wonderland.LIBRARY.id())
                .then().spec(error(ApiError.UNKNOWN_PARAMETER));
    }
}
