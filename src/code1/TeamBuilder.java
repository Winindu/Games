package code1;

import java.io.*;
import java.util.*;

class Participant {
    String id, name, email, game, role, personalityType;
    int skillLevel, personalityScore;

    public Participant(String id, String name, String email, String game, int skillLevel,
                       String role, int personalityScore) {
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
        if (score >= 90) return "Leader";
        else if (score >= 70) return "Balanced";
        else if (score >= 50) return "Thinker";
        else return "Unknown";
    }

    @Override
    public String toString() {
        return name + " (" + id + ") - " + game + ", " + role + ", Skill:" + skillLevel + ", " + personalityType;
    }
}

class Team {
    int teamId;
    List<Participant> members = new ArrayList<>();
    Map<String, Integer> gameCount = new HashMap<>();
    Set<String> roles = new HashSet<>();
    Map<String, Integer> personalityCount = new HashMap<>();
    double avgSkill = 0.0;

    public Team(int teamId) {
        this.teamId = teamId;
        personalityCount.put("Leader", 0);
        personalityCount.put("Thinker", 0);
        personalityCount.put("Balanced", 0);
    }

    public void addMember(Participant p) {
        members.add(p);
        gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) + 1);
        roles.add(p.role);
        personalityCount.put(p.personalityType, personalityCount.get(p.personalityType) + 1);
        updateAvgSkill();
    }

    public void removeMember(Participant p) {
        members.remove(p);
        gameCount.put(p.game, gameCount.get(p.game) - 1);
        if (gameCount.get(p.game) == 0) gameCount.remove(p.game);
        personalityCount.put(p.personalityType, personalityCount.get(p.personalityType) - 1);

        roles.clear();
        for (Participant m : members) roles.add(m.role);
        updateAvgSkill();
    }

    private void updateAvgSkill() {
        if (members.isEmpty()) { avgSkill = 0; return; }
        int total = 0;
        for (Participant p : members) total += p.skillLevel;
        avgSkill = (double) total / members.size();
    }

    public boolean isFull(int teamSize) { return members.size() >= teamSize; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== Team ").append(teamId).append(" ===\n");
        sb.append("Members: ").append(members.size()).append("\n");
        sb.append("Avg Skill: ").append(String.format("%.2f", avgSkill)).append("\n");
        sb.append("Roles: ").append(roles).append("\n");
        sb.append("Personalities: Leader=").append(personalityCount.get("Leader"))
                .append(", Thinker=").append(personalityCount.get("Thinker"))
                .append(", Balanced=").append(personalityCount.get("Balanced")).append("\n");
        sb.append("Games: ").append(gameCount).append("\n");
        sb.append("Players:\n");
        for (Participant p : members) sb.append("  - ").append(p).append("\n");
        return sb.toString();
    }
}

public class TeamBuilder {
    private List<Participant> participants = new ArrayList<>();
    private List<Team> teams = new ArrayList<>();
    private int teamSize, gameCap, minRoles;
    private double globalAvgSkill;

    public TeamBuilder(int teamSize, int gameCap, int minRoles) {
        this.teamSize = teamSize;
        this.gameCap = gameCap;
        this.minRoles = minRoles;
    }

    public void loadParticipants(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line = br.readLine(); // skip header
        int totalSkill = 0;

        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                String id = parts[0].trim();
                String name = parts[1].trim();
                String email = parts[2].trim();
                String game = parts[3].trim();
                int skill = Integer.parseInt(parts[4].trim());
                String role = parts[5].trim();
                int personality = Integer.parseInt(parts[6].trim());

                Participant p = new Participant(id, name, email, game, skill, role, personality);
                participants.add(p);
                totalSkill += skill;
            }
        }
        br.close();
        globalAvgSkill = (double) totalSkill / participants.size();
        System.out.println("Loaded " + participants.size() + " participants. Global Avg Skill: " + globalAvgSkill);
    }

    private void sortParticipants() {
        participants.sort((p1, p2) -> {
            int prio1 = getPriority(p1.personalityType);
            int prio2 = getPriority(p2.personalityType);
            if (prio1 != prio2) return Integer.compare(prio1, prio2);
            return Integer.compare(p2.skillLevel, p1.skillLevel);
        });
    }

    private int getPriority(String type) {
        if (type.equals("Leader")) return 1;
        if (type.equals("Thinker")) return 2;
        if (type.equals("Balanced")) return 3;
        return 4;
    }

    private int calculateCompatibility(Participant p, Team t) {
        int score = 0;
        if (t.gameCount.getOrDefault(p.game, 0) < gameCap) score += 10; else score -= 50;
        if (!t.roles.contains(p.role)) score += 15; else if (t.members.size() < teamSize) score += 5;

        if (p.personalityType.equals("Leader")) {
            if (t.personalityCount.get("Leader") == 0) score += 20; else score -= 100;
        } else if (p.personalityType.equals("Thinker")) {
            int cnt = t.personalityCount.get("Thinker");
            if (cnt < 1) score += 10; else if (cnt >= 2) score -= 20; else score += 5;
        } else score += 8;

        if (t.members.size() > 0) {
            double newAvg = (t.avgSkill * t.members.size() + p.skillLevel) / (t.members.size() + 1);
            score -= (int)(Math.abs(newAvg - globalAvgSkill) * 2);
        }
        return score;
    }

    public void formTeams() {
        sortParticipants();
        int numTeams = participants.size() / teamSize;
        for (int i = 0; i < numTeams; i++) teams.add(new Team(i + 1));

        for (Participant p : participants) {
            int bestIdx = -1, bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < teams.size(); i++) {
                Team t = teams.get(i);
                if (!t.isFull(teamSize)) {
                    int score = calculateCompatibility(p, t);
                    if (score > bestScore) { bestScore = score; bestIdx = i; }
                }
            }
            if (bestIdx != -1) teams.get(bestIdx).addMember(p);
        }
    }

    private List<String> checkViolations(Team t) {
        List<String> violations = new ArrayList<>();
        for (Map.Entry<String,Integer> e : t.gameCount.entrySet())
            if (e.getValue() > gameCap) violations.add("Game cap exceeded: " + e.getKey());
        if (t.roles.size() < minRoles) violations.add("Insufficient role diversity");
        if (t.personalityCount.get("Leader") < 1) violations.add("Missing Leader");
        if (t.personalityCount.get("Thinker") < 1) violations.add("Insufficient Thinkers");
        if (Math.abs(t.avgSkill - globalAvgSkill) > globalAvgSkill * 0.15) violations.add("Skill imbalance");
        return violations;
    }

    public void displayResults() {
        System.out.println("\nTEAM FORMATION RESULTS");
        for (Team t : teams) {
            System.out.println(t);
            List<String> violations = checkViolations(t);
            if (violations.isEmpty()) System.out.println("✓ BALANCED TEAM");
            else System.out.println("✗ VIOLATIONS: " + violations);
            System.out.println("-------------------------------");
        }
    }

    public static void main(String[] args) {
        int teamSize = 5;  // adjust according to your participants
        int gameCap = 2;
        int minRoles = 2;

        TeamBuilder builder = new TeamBuilder(teamSize, gameCap, minRoles);
        try {
            builder.loadParticipants("C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code1\\participants_sample.csv"); // CSV path
            builder.formTeams();
            builder.displayResults();
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }
    }
}
