package Test;

//package AllInOne3;

class Participant {
    String id;
    String name;
    String email;
    String game;
    int skillLevel;
    String role;
    int personalityScore;
    String personalityType;

    public Participant(String id, String name, String email, String game,
                       int skillLevel, String role, int personalityScore) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.game = game;
        this.skillLevel = skillLevel;
        this.role = role;
        this.personalityScore = personalityScore;
        this.personalityType = calculatePersonalityType(personalityScore);
    }

    private String calculatePersonalityType(int score) {
        if (score >= 90 && score <= 100) return "Leader";
        else if (score >= 70 && score <= 89) return "Balanced";
        else if (score >= 50 && score <= 69) return "Thinker";
        else return "Unknown";
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s, %s, Skill:%d, %s",
                name, id, game, role, skillLevel, personalityType);
    }
}

