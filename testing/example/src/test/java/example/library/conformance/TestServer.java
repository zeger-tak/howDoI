package example.library.conformance;

import java.util.Set;

import example.library.data.FixedData;
import example.library.data.LookingGlass;
import example.library.data.Wonderland;
import example.library.http.LibraryServer;

/** A server that contains the fixed data. */
final class TestServer {

    static final String TOKEN = "only-for-tests";

    private TestServer() {
    }

    static LibraryServer start() {
        return new LibraryServer(
                Set.of(Wonderland.LIBRARY.id(), LookingGlass.LIBRARY.id()), FixedData.load().members(), TOKEN);
    }
}
