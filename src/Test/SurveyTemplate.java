package Test;


public abstract class SurveyTemplate {

    // ---- TEMPLATE METHOD (cannot be changed by subclasses) ----
    public final Participant conduct() {

        String name = askName();
        String email = askEmail();
        String game = askGame();
        String role = askRole();
        int skill = askSkill();
        int personality = askPersonalityScore();

        return new Participant(
                java.util.UUID.randomUUID().toString(),
                name, email, game, skill, role, personality
        );
    }

    // ------- Steps to be provided by subclasses -------
    protected abstract String askName();
    protected abstract String askEmail();
    protected abstract String askGame();
    protected abstract int askSkill();
    protected abstract String askRole();
    protected abstract int askPersonalityScore();
}

