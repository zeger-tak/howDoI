package example.library.service;

import static example.library.helper.JsonReference.assertMatchesReference;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import example.library.data.Dates;
import example.library.data.LookingGlass;
import example.library.data.Wonderland;
import example.library.dto.Member;

class MemberExportTest {

    @Test
    void membersOfWonderland() {
        String json = new MemberExport().toJson(Wonderland.MEMBERS.reversed());

        assertMatchesReference("wonderland-members.json", json, Dates.TOKENS);
    }

    /** They have the same card number, in different libraries. */
    @Test
    void orderOfTheMembersMakesNoDifference() {
        List<Member> members = List.of(Wonderland.ALICE, LookingGlass.HUMPTY_DUMPTY);

        assertThat(new MemberExport().toJson(members)).isEqualTo(new MemberExport().toJson(members.reversed()));
    }
}
