package Test;

import java.io.*;
import java.util.*;

public class TeamBuilder {

    List<Participant> participants;
    List<Team> teams;

    int teamSize;
    int gameCap;
    int minRoles;
    double globalAvgSkill;

    int minLeaders, maxLeaders;
    int minThinkers, maxThinkers;

    // -------------------- CONSTRUCTOR --------------------
    public TeamBuilder(int teamSize, int gameCap, int minRoles,
                       int minLeaders, int maxLeaders,
                       int minThinkers, int maxThinkers) {

        this.participants = new ArrayList<>();
        this.teams = new ArrayList<>();

        this.teamSize = teamSize;
        this.gameCap = gameCap;
        this.minRoles = minRoles;

        this.minLeaders = minLeaders;
        this.maxLeaders = maxLeaders;

        this.minThinkers = minThinkers;
        this.maxThinkers = maxThinkers;
    }

    // -------------------- LOAD PARTICIPANTS --------------------
//    public void loadParticipants(String filename) throws IOException {
//        if (filename == null)
//            throw new IllegalArgumentException("CSV filename is null");
//
//        BufferedReader br = new BufferedReader(new FileReader(filename));
//        String line = br.readLine(); // skip header
//
//        int totalSkill = 0;
//
//        while ((line = br.readLine()) != null) {
//            String[] parts = line.split(",");
//            if (parts.length >= 7) {
//
//                String id = parts[0];
//                String name = parts[1];
//                String email = parts[2];
//                String game = parts[3];
//                int skill = Integer.parseInt(parts[4]);
//                String role = parts[5];
//                int personality = Integer.parseInt(parts[6]);
//
//                participants.add(new Participant(id, name, email, game, skill, role, personality));
//                totalSkill += skill;
//            }
//        }
//
//        br.close();
//
//        globalAvgSkill = participants.isEmpty() ? 0 :
//                (double) totalSkill / participants.size();
//    }

    private Participant validateAndCreate(String[] parts, int lineNum) {
        if (parts.length < 7) {
            System.out.println("⚠ Skipping line " + lineNum + ": Not enough columns");
            return null;
        }

        String id = parts[0].trim();
        String name = parts[1].trim();
        String email = parts[2].trim();
        String game = parts[3].trim();
        String role = parts[5].trim();

        int skill, personality;

        try {
            skill = Integer.parseInt(parts[4].trim());
            personality = Integer.parseInt(parts[6].trim());
        } catch (NumberFormatException e) {
            System.out.println("⚠ Skipping line " + lineNum + ": Skill or PersonalityScore is not a number");
            return null;
        }

        if (skill < 1 || skill > 10) {
            System.out.println("⚠ Skipping line " + lineNum + ": Skill out of range 1–10");
            return null;
        }

        if (personality < 1 || personality > 100) {
            System.out.println("⚠ Skipping line " + lineNum + ": PersonalityScore out of range");
            return null;
        }

        return new Participant(id, name, email, game, skill, role, personality);
    }

    public void loadParticipants(String filename) throws IOException {
        if (filename == null)
            throw new IllegalArgumentException("CSV filename is null");

        BufferedReader br = new BufferedReader(new FileReader(filename));
        br.readLine(); // skip header

        int lineNum = 1;
        int totalSkill = 0;

        String line;
        while ((line = br.readLine()) != null) {
            lineNum++;
            String[] parts = line.split(",");

            Participant p = validateAndCreate(parts, lineNum);
            if (p == null) continue; // skip invalid rows

            participants.add(p);
            totalSkill += p.skillLevel;
        }

        br.close();

        globalAvgSkill = participants.isEmpty() ? 0 :
                (double) totalSkill / participants.size();
    }


//    public void loadParticipants(String filename) throws IOException {
//        if (filename == null)
//            throw new IllegalArgumentException("CSV filename is null");
//
//        BufferedReader br = new BufferedReader(new FileReader(filename));
//        String line = br.readLine(); // skip header
//
//        int totalSkill = 0;
//        int lineNum = 1;
//        while ((line = br.readLine()) != null) {
//            lineNum++;
//
//            String[] parts = line.split(",");
//
//            // Must have at least 7 columns
//            if (parts.length < 7) {
//                System.out.println("⚠ Skipping line " + lineNum + ": Not enough columns");
//                continue;
//            }
//
//            String id = parts[0].trim();
//            String name = parts[1].trim();
//            String email = parts[2].trim();
//            String game = parts[3].trim();
//            String role = parts[5].trim();
//
//            int skill, personality;
//
//
//            // --- Parse numbers safely ---
//            try {
//                skill = Integer.parseInt(parts[4].trim());
//                personality = Integer.parseInt(parts[6].trim());
//            } catch (NumberFormatException e) {
//                System.out.println("⚠ Skipping line " + lineNum + ": Skill or PersonalityScore is not a number");
//                continue;
//            }
//
//            // --- Basic range checks (simple, not strict) ---
//            if (skill < 1 || skill > 10) {
//                System.out.println("⚠ Skipping line " + lineNum + ": Skill out of range 1–10");
//                continue;
//            }
//
//            if (personality < 1 || personality > 100) {
//                System.out.println("⚠ Skipping line " + lineNum + ": Invalid PersonalityScore");
//                continue;
//            }
//
//            // --- Create participant (personalityType auto-calculated) ---
//            participants.add(new Participant(id, name, email, game, skill, role, personality));
//            totalSkill += skill;
//        }
//        br.close();
//
//        // Compute global average
//        globalAvgSkill = participants.isEmpty() ? 0 :
//                (double) totalSkill / participants.size();
//    }

    // -------------------- SORTING --------------------
    private void sortParticipants() {
        participants.sort((a, b) -> {
            int p1 = getPriority(a.personalityType);
            int p2 = getPriority(b.personalityType);

            if (p1 != p2) return Integer.compare(p1, p2);
            return Integer.compare(b.skillLevel, a.skillLevel);
        });
    }

    private int getPriority(String type) {
        if (type.equals("Leader")) return 1;
        if (type.equals("Thinker")) return 2;
        if (type.equals("Balanced")) return 3;
        return 4;
    }

    public void addParticipant(Participant p) {
        participants.add(p);
    }

    // -------------------- COMPATIBILITY SCORE --------------------
    private int calculateCompatibility(Participant p, Team team) {
        int score = 0;

        // Game Cap
        if (team.getGameCount(p.game) < gameCap) score += 10;
        else score -= 50;

        // Role Diversity
        if (!team.roles.contains(p.role)) {
            if (team.roles.size() < minRoles) score += 40;
            else score += 15;
        } else score -= 5;

        // Personality Balance
        int lc = team.personalityCount.get("Leader");
        int tc = team.personalityCount.get("Thinker");

        if (p.personalityType.equals("Leader")) {
            if (lc < minLeaders) score += 25;
            else if (lc >= maxLeaders) score -= 40;
            else score += 10;
        }
        else if (p.personalityType.equals("Thinker")) {
            if (tc < minThinkers) score += 10;
            else if (tc >= maxThinkers) score -= 20;
            else score += 5;
        }
        else score += 12;

        // Skill Balance
        if (!team.members.isEmpty()) {
            double newAvg = (team.avgSkill * team.members.size() + p.skillLevel)
                    / (team.members.size() + 1);

            score -= (int)(Math.abs(newAvg - globalAvgSkill));
        }

        return score;
    }

    // -------------------- FORM TEAMS --------------------
    public void formTeams() {
        sortParticipants();

        int numTeams = participants.size() / teamSize;

        for (int i = 0; i < numTeams; i++)
            teams.add(new Team(i + 1));

        for (Participant p : participants) {
            int bestScore = Integer.MIN_VALUE;
            int idx = -1;

            for (int i = 0; i < teams.size(); i++) {
                Team t = teams.get(i);
                if (!t.isFull(teamSize)) {
                    int s = calculateCompatibility(p, t);
                    if (s > bestScore) {
                        bestScore = s;
                        idx = i;
                    }
                }
            }

            if (idx != -1) teams.get(idx).addMember(p);
        }
    }

    // -------------------- CHECK VIOLATIONS --------------------
    private List<String> checkViolations(Team t) {
        List<String> v = new ArrayList<>();

        for (var e : t.gameCount.entrySet()) {
            if (e.getValue() > gameCap) v.add("Game cap exceeded");
        }

        if (t.roles.size() < minRoles) v.add("Insufficient roles");

        int lc = t.personalityCount.get("Leader");
        int tc = t.personalityCount.get("Thinker");

        if (lc < minLeaders) v.add("Missing Leader");
        if (lc > maxLeaders) v.add("Too many Leaders");

        if (tc < minThinkers) v.add("Missing Thinker");
        if (tc > maxThinkers) v.add("Too many Thinkers");

        if (Math.abs(t.avgSkill - globalAvgSkill) > globalAvgSkill * 0.15)
            v.add("Skill imbalance");

        return v;
    }
    public int getBalancedTeamCount() {
        int count = 0;
        for (Team t : teams) {
            if (checkViolations(t).isEmpty()) count++;
        }
        return count;
    }

    // -------------------- OPTIMIZATION (Swapping) --------------------
    public void optimizeTeams() {
        int best = countBalancedTeams();
        int stagnant = 0;

        for (int iter = 0; iter < 10 && stagnant < 3; iter++) {

            for (Team t : teams)
                if (!checkViolations(t).isEmpty()) trySwap(t);

            int now = countBalancedTeams();
            if (now > best) {
                best = now;
                stagnant = 0;
            } else stagnant++;
        }
    }

    private boolean trySwap(Team T1) {
        List<String> before1 = checkViolations(T1);
        if (before1.isEmpty()) return false;

        for (Team T2 : teams) {
            if (T2 == T1) continue;

            List<String> before2 = checkViolations(T2);

            for (Participant p1 : new ArrayList<>(T1.members)) {
                for (Participant p2 : new ArrayList<>(T2.members)) {

                    T1.removeMember(p1);
                    T2.removeMember(p2);

                    T1.addMember(p2);
                    T2.addMember(p1);

                    int oldTotal = before1.size() + before2.size();
                    int newTotal = checkViolations(T1).size() +
                            checkViolations(T2).size();

                    if (newTotal < oldTotal) return true;

                    // rollback
                    T1.removeMember(p2);
                    T2.removeMember(p1);
                    T1.addMember(p1);
                    T2.addMember(p2);
                }
            }
        }

        return false;
    }

    private int countBalancedTeams() {
        int c = 0;
        for (Team t : teams)
            if (checkViolations(t).isEmpty()) c++;
        return c;
    }

    // -------------------- EXPORT --------------------
    public void saveTeams(String file) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("TeamID,PlayerID,Name,Game,Role,Personality,Skill\n");

        for (Team t : teams) {
            for (Participant p : t.members) {
                bw.write(t.teamId + "," + p.id + "," + p.name + "," +
                        p.game + "," + p.role + "," + p.personalityType +
                        "," + p.skillLevel + "\n");
            }
        }

        bw.close();
    }
    public void saveCombinedCSV(String file) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType\n");

        for (Participant p : participants) {
            bw.write(
                    p.id + "," +
                            p.name + "," +
                            p.email + "," +
                            p.game + "," +
                            p.skillLevel + "," +
                            p.role + "," +
                            p.personalityScore + "," +
                            p.personalityType + "\n"
            );
        }

        bw.close();
    }


    // -------------------- DISPLAY --------------------
    public void displayResults() {
        for (Team t : teams) {
            System.out.println(t);

            System.out.println(checkViolations(t).isEmpty()
                    ? "✓ BALANCED"
                    : "✗ Violations: " + checkViolations(t));

            System.out.println("--------------------------------");
        }
    }
}
