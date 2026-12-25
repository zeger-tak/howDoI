package example.library.conformance;

import static example.library.helper.ApiResponses.error;

import example.library.data.Wonderland;
import example.library.http.ApiError;

class AccessConformanceTest {

    private static final String MEMBERS = "/libraries/{id}/members";

    @Case(value = "CASE-006", expected = "Status 401")
    void noToken(CaseRun run) {
        run.givenNoToken().get(MEMBERS, Wonderland.LIBRARY.id())
                .then().spec(error(ApiError.INVALID_TOKEN));
    }

    @Case(value = "CASE-007", expected = "Status 401")
    void invalidToken(CaseRun run) {
        run.givenToken("something-else").get(MEMBERS, Wonderland.LIBRARY.id())
                .then().spec(error(ApiError.INVALID_TOKEN));
    }
}
