package Test;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamTest {

    @Test
    void testAddMemberIncreasesCount() {
        Team team = new Team(1);
        team.addMember(new Participant("P01", "Alex", "a","Game",5,"Role",60));

        assertEquals(1, team.members.size());
    }

    @Test
    void testIsFullTrueWhenLimitReached() {
        Team team = new Team(1);
        team.addMember(new Participant("P01","Alex","a","Game",5,"Role",60));
        team.addMember(new Participant("P01","Alex","a","Game",5,"Role",60));
        team.addMember(new Participant("P01","Alex","a","Game",5,"Role",60));
        team.addMember(new Participant("P01","Alex","a","Game",5,"Role",60));

        assertTrue(team.isFull(4));
    }
}
