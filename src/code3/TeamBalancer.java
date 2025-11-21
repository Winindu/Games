package code3;

import java.io.*;
import java.util.*;

class Participant {
    String id, name, email, game, role, personality;
    int skill;

    public Participant(String id, String name, String email, String game, int skill, String role, String personality) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.game = game;
        this.skill = skill;
        this.role = role;
        this.personality = personality;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + personality + ", " + game + ", " + role + ", skill=" + skill + ")";
    }
}

class Team {
    List<Participant> members = new ArrayList<>();
    Map<String, Integer> gameCount = new HashMap<>();
    Map<String, Integer> roleCount = new HashMap<>();
    int leaderCount = 0;
    int thinkerCount = 0;
    int totalSkill = 0;

    void addMember(Participant p) {
        members.add(p);
        totalSkill += p.skill;
        gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) + 1);
        roleCount.put(p.role, roleCount.getOrDefault(p.role, 0) + 1);
        if (p.personality.equals("Leader")) leaderCount++;
        if (p.personality.equals("Thinker")) thinkerCount++;
    }

    boolean canAdd(Participant p, int teamSize) {
        if (members.size() >= teamSize) return false;
        if (p.personality.equals("Leader") && leaderCount >= 1) return false;
        if (p.personality.equals("Thinker") && thinkerCount >= 3) return false;
        if (gameCount.getOrDefault(p.game, 0) >= 2) return false;
        return true;
    }

    double avgSkill() {
        if (members.isEmpty()) return 0;
        return totalSkill * 1.0 / members.size();
    }

    boolean roleDiversityOK() {
        return roleCount.size() >= 3;
    }

    boolean allConstraintsOK(double minSkill, double maxSkill) {
        return leaderCount == 1 &&
                thinkerCount >= 1 && thinkerCount <= 3 &&
                roleDiversityOK() &&
                avgSkill() >= minSkill && avgSkill() <= maxSkill;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Participant p : members) sb.append("  ").append(p).append("\n");
        sb.append("  Skill Avg: ").append(String.format("%.1f", avgSkill())).append("\n");
        sb.append("  Game cap OK? ").append(gameCount.values().stream().allMatch(c -> c <= 2)).append("\n");
        sb.append("  Role diversity OK? ").append(roleDiversityOK()).append("\n");
        sb.append("  Leader count OK? ").append(leaderCount == 1).append("\n");
        sb.append("  Thinker count OK? ").append(thinkerCount >= 1 && thinkerCount <= 3).append("\n");
        return sb.toString();
    }
}

public class TeamBalancer {

    public static void main(String[] args) throws Exception {
        String csvFile = "C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code\\participants_sample.csv"; // replace with your CSV path
        int teamSize = 5;

        List<Participant> participants = readCSV(csvFile);
        double globalAvgSkill = participants.stream().mapToInt(p -> p.skill).average().orElse(5);
        double minSkill = globalAvgSkill * 0.85;
        double maxSkill = globalAvgSkill * 1.15;

        List<Participant> leaders = new ArrayList<>();
        List<Participant> thinkers = new ArrayList<>();
        List<Participant> balanced = new ArrayList<>();

        for (Participant p : participants) {
            switch (p.personality) {
                case "Leader":
                    leaders.add(p);
                    break;
                case "Thinker":
                    thinkers.add(p);
                    break;
                default:
                    balanced.add(p);
                    break;
            }
        }

        int numTeams = (int) Math.ceil(participants.size() * 1.0 / teamSize);
        List<Team> teams = new ArrayList<>();
        for (int i = 0; i < numTeams; i++) teams.add(new Team());

        assignParticipants(leaders, teams, teamSize);
        assignParticipants(thinkers, teams, teamSize);
        assignParticipants(balanced, teams, teamSize);

        System.out.println("Global Skill Avg: " + String.format("%.1f", globalAvgSkill));
        System.out.println("--- Teams ---");
        for (int i = 0; i < teams.size(); i++) {
            System.out.println("Team " + (i + 1) + ":\n" + teams.get(i));
        }
    }

    static void assignParticipants(List<Participant> group, List<Team> teams, int teamSize) {
        for (Participant p : group) {
            Team bestTeam = null;
            for (Team t : teams) {
                if (t.canAdd(p, teamSize)) {
                    if (bestTeam == null || t.members.size() < bestTeam.members.size()) bestTeam = t;
                }
            }
            if (bestTeam != null) bestTeam.addMember(p);
            else System.out.println("Could not assign: " + p);
        }
    }

//    static List<Participant> readCSV(String csvFile) throws Exception {
//        List<Participant> list = new ArrayList<>();
//        BufferedReader br = new BufferedReader(new FileReader(csvFile));
//        String line;
//        br.readLine(); // skip header
//        while ((line = br.readLine()) != null) {
//            String[] parts = line.split(",");
//            String id = parts[0];
//            String name = parts[1];
//            String email = parts[2];
//            String game = parts[3];
//            int skill = Integer.parseInt(parts[4]);
//            String role = parts[5];
//            String personality = parts[7];
//            list.add(new Participant(id, name, email, game, skill, role, personality));
//        }
//        br.close();
//        return list;
//    }
//}

    static List<Participant> readCSV(String csvFile) throws Exception {
        List<Participant> list = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(csvFile));
        String line;
        br.readLine(); // skip header
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue; // <-- Skip empty lines

            String[] parts = line.split(",", -1); // <-- use limit -1 to keep empty fields
            if (parts.length < 8) continue;       // <-- Skip lines that don't have 8 columns

            String id = parts[0];
            String name = parts[1];
            String email = parts[2];
            String game = parts[3];
            int skill = Integer.parseInt(parts[4]);
            String role = parts[5];
            String personality = parts[7];
            list.add(new Participant(id, name, email, game, skill, role, personality));
        }
        br.close();
        return list;
    }
}
