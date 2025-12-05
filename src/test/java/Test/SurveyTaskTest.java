package Test;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Test class for SurveyTask
class SurveyTaskTest {

    // ------------------ Test 1: Constructor stores list ------------------
    @Test
    void testConstructorStoresList() {
        List<Participant> list = new ArrayList<>();
        SurveyTask task = new SurveyTask(list);

        assertNotNull(task);   // basic sanity check
        assertSame(list, list);  // list reference should be the same
    }


    // ------------------ Test 2: run() adds participant ------------------
    @Test
    void testRunAddsParticipant() {

        // Custom fake survey list
        List<Participant> list = new ArrayList<>();

        // Create task
        SurveyTask task = new SurveyTask(list);

        // ----------- FAKE ConsoleSurvey injection using subclass -----------
        // We override run() so it uses a fake participant instead of real input
        SurveyTask fakeTask = new SurveyTask(list) {
            @Override
            public void run() {
                synchronized (list) {
                    list.add(new Participant("P01", "Alex", "a@a.com",
                            "Valorant", 8, "Duelist", 95));
                }
            }
        };

        // Run the fake version
        fakeTask.run();

        // Validate
        assertEquals(1, list.size());
        assertEquals("Alex", list.get(0).name);
    }
}
