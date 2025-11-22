package code;

import java.util.*;

// Team class - represents a formed team
class Team {
    int teamId;
    List<Participant> members;
    Map<String, Integer> gameCount;
    Set<String> roles;
    Map<String, Integer> personalityCount;
    double avgSkill;

    public Team(int teamId) {
        this.teamId = teamId;
        this.members = new ArrayList<>();
        this.gameCount = new HashMap<>();
        this.roles = new HashSet<>();
        this.personalityCount = new HashMap<>();
        this.personalityCount.put("Leader", 0);
        this.personalityCount.put("Thinker", 0);
        this.personalityCount.put("Balanced", 0);
        this.personalityCount.put("Unknown", 0);

        this.avgSkill = 0.0;
    }

    public void addMember(Participant p) {
        members.add(p);
        gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) + 1);
        roles.add(p.role);
        personalityCount.put(p.personalityType,
                personalityCount.get(p.personalityType) + 1);
        updateAvgSkill();
    }

    public void removeMember(Participant p) {
        members.remove(p);
        gameCount.put(p.game, gameCount.get(p.game) - 1);
        if (gameCount.get(p.game) == 0) {
            gameCount.remove(p.game);
        }
        personalityCount.put(p.personalityType,
                personalityCount.get(p.personalityType) - 1);

        // Recalculate roles
        roles.clear();
        for (Participant m : members) {
            roles.add(m.role);
        }
        updateAvgSkill();
    }

    private void updateAvgSkill() {
        if (members.isEmpty()) {
            avgSkill = 0.0;
            return;
        }
        int total = 0;
        for (Participant p : members) {
            total += p.skillLevel;
        }
        avgSkill = (double) total / members.size();
    }

    public int getGameCount(String game) {
        return gameCount.getOrDefault(game, 0);
    }

    public boolean isFull(int teamSize) {
        return members.size() >= teamSize;
    }

    public int size() {
        return members.size();
    }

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
        for (Participant p : members) {
            sb.append("  - ").append(p).append("\n");
        }
        return sb.toString();
    }
}
