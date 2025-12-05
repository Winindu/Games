package Test;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TeamBuilderTest {

    // ----------------------------------------------------------
    //  TEST 1: validateAndCreate()
    // ----------------------------------------------------------
    @Test
    void testValidateAndCreateValidRow() throws Exception {

        TeamBuilder tb = new TeamBuilder(3, 2, 1, 1, 3, 1, 3);

        // row of 7 columns (valid)
        String[] data = {
                "P01", "Alex", "alex@mail.com", "Valorant",
                "8", "Duelist", "90"
        };

        // call private validateAndCreate() via reflection
        Method m = TeamBuilder.class.getDeclaredMethod(
                "validateAndCreate", String[].class, int.class
        );
        m.setAccessible(true);

        Participant p = (Participant) m.invoke(tb, data, 1);

        assertNotNull(p);
        assertEquals("P01", p.id);
        assertEquals("Alex", p.name);
        assertEquals(8, p.skillLevel);
        assertEquals("Leader", p.personalityType);
    }

    // ----------------------------------------------------------
    //  TEST 2: getBalancedTeamCount()
    // ----------------------------------------------------------

    @Test
    void testBalancedTeamWithGlobalAverageSkill() throws Exception {

        TeamBuilder tb = new TeamBuilder(
                4,   // teamSize
                2,   // gameCap
                3,   // minRoles
                1, 3, 1, 3
        );

        // ---------- SET GLOBAL AVERAGE SKILL VIA REFLECTION ----------
        Field f = TeamBuilder.class.getDeclaredField("globalAvgSkill");
        f.setAccessible(true);
        f.set(tb, 7.0);   // <-- CUSTOM VALUE FOR TESTING

        // ---------- Build test team ----------
        Team t = new Team(1);

        t.addMember(new Participant("P01","Alex","a","Valorant",7,"Attacker",95)); // Leader
        t.addMember(new Participant("P02","Ben","b","FIFA",7,"Defender",80));     // Balanced
        t.addMember(new Participant("P03","Kim","k","DOTA 2",7,"Strategist",75));   // Balanced
        t.addMember(new Participant("P04","Ray","r","FIFA",7,"Defender",65));     // Thinker

        tb.teams.add(t);
        System.out.println(tb.teams.size());
        // ---------- Call method under test ----------
        int balanced = tb.getBalancedTeamCount();
        System.out.println(balanced);
        // ---------- Assert ----------
        assertEquals(1, balanced, "Team should be balanced when globalAvgSkill=7");
    }
}
