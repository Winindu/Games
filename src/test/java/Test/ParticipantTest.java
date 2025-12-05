package Test;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParticipantTest {

    @Test
    void testConstructorAssignsValuesCorrectly() {
        Participant p = new Participant(
                "P001",
                "Alex",
                "alex@gmail.com",
                "Valorant",
                8,
                "Duelist",
                95
        );

        assertEquals("P001", p.id);
        assertEquals("Alex", p.name);
        assertEquals("alex@gmail.com", p.email);
        assertEquals("Valorant", p.game);
        assertEquals(8, p.skillLevel);
        assertEquals("Duelist", p.role);
        assertEquals(95, p.personalityScore);
        assertEquals("Leader", p.personalityType);
    }

    @Test
    void testPersonalityTypeLeader() {
        Participant p = new Participant("1","A","a","Game",5,"Role",95);
        assertEquals("Leader", p.personalityType);
    }

    @Test
    void testPersonalityTypeBalanced() {
        Participant p = new Participant("1","A","a","Game",5,"Role",75);
        assertEquals("Balanced", p.personalityType);
    }

    @Test
    void testPersonalityTypeThinker() {
        Participant p = new Participant("1","A","a","Game",5,"Role",60);
        assertEquals("Thinker", p.personalityType);
    }

    @Test
    void testPersonalityTypeUnknown() {
        Participant p = new Participant("1","A","a","Game",5,"Role",40);
        assertEquals("Unknown", p.personalityType);
    }

    @Test
    void testToStringFormat() {
        Participant p = new Participant(
                "P001",
                "Alex",
                "alex@gmail.com",
                "Valorant",
                8,
                "Duelist",
                95
        );

        String expected = "Alex (P001) - Valorant, Duelist, Skill:8, Leader";

        assertEquals(expected, p.toString());
    }
}
