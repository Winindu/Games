package code;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {

    // Participant class
    static class Participant {
        String id;
        String name;
        String email;
        String game;
        int skill;
        String role;
        int personalityScore;
        String personalityType;

        public Participant(String id, String name, String email, String game,
                           int skill, String role, int personalityScore, String personalityType) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.game = game;
            this.skill = skill;
            this.role = role;
            this.personalityScore = personalityScore;
            this.personalityType = personalityType;
        }
    }

    // Team class
    static class Team {
        ArrayList<Participant> members = new ArrayList<>();
        HashMap<String, Integer> gameCount = new HashMap<>();
        HashMap<String, Integer> roleCount = new HashMap<>();
        HashMap<String, Integer> personalityCount = new HashMap<>();
        int skillSum = 0;

        public void addMember(Participant p) {
            members.add(p);
            gameCount.put(p.game, gameCount.getOrDefault(p.game, 0) + 1);
            roleCount.put(p.role, roleCount.getOrDefault(p.role, 0) + 1);
            personalityCount.put(p.personalityType, personalityCount.getOrDefault(p.personalityType, 0) + 1);
            skillSum += p.skill;
        }

        public int size() { return members.size(); }

        public int avgSkill() { return skillSum / members.size(); }
    }

    // Load participants from CSV
    public static ArrayList<Participant> loadParticipants(String filename) {
        ArrayList<Participant> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Participant p = new Participant(
                        data[0], data[1], data[2], data[3],
                        Integer.parseInt(data[4]), data[5],
                        Integer.parseInt(data[6]), data[7]
                );
                list.add(p);
            }
        } catch (IOException e) {
            System.out.println("Error reading CSV: " + e.getMessage());
        }
        return list;
    }

    // Check if a team is balanced
    public static boolean isBalanced(Team t, int maxPerGame, int minRoles, int globalAvg) {
        // 1. Game cap
        for (String game : t.gameCount.keySet()) {
            if (t.gameCount.get(game) > maxPerGame) return false;
        }
        // 2. Role diversity
        if (t.roleCount.size() < minRoles) return false;
        // 3. Personality strict rule
        int leaders = t.personalityCount.getOrDefault("Leader",0);
        int thinkers = t.personalityCount.getOrDefault("Thinker",0);
        int balanced = t.personalityCount.getOrDefault("Balanced",0);
        int total = t.members.size();
        if (leaders !=1 || thinkers!=1) return false;
        if (balanced != total - leaders - thinkers) return false;
        // 4. Skill balance
        int diff = Math.abs(t.avgSkill() - globalAvg);
        if (diff > 15) return false;
        return true;
    }

    // Form teams strictly according to rules
    public static ArrayList<Team> formBalancedTeams(ArrayList<Participant> participants,
                                                    int teamSize, int maxPerGame, int minRoles) {

        ArrayList<Participant> leaders = new ArrayList<>();
        ArrayList<Participant> thinkers = new ArrayList<>();
        ArrayList<Participant> balanced = new ArrayList<>();

        int totalSkill = 0;
        for (Participant p : participants) {
            totalSkill += p.skill;
            switch(p.personalityType) {
                case "Leader": leaders.add(p); break;
                case "Thinker": thinkers.add(p); break;
                default: balanced.add(p); break;
            }
        }
        int globalAvg = totalSkill / participants.size();

        ArrayList<Team> teams = new ArrayList<>();

        while (!leaders.isEmpty() && !thinkers.isEmpty() && balanced.size() >= teamSize-2) {
            Team team = new Team();
            // pick leader
            Participant l = leaders.remove(0);
            team.addMember(l);
            // pick thinker
            Participant t = thinkers.remove(0);
            team.addMember(t);
            // pick balanced members
            ArrayList<Participant> toRemove = new ArrayList<>();
            for (Participant b : balanced) {
                if (team.size()>=teamSize) break;
                // check game cap
                int gameCount = team.gameCount.getOrDefault(b.game,0);
                if (gameCount >= maxPerGame) continue;
                // check role diversity potential (rough, since adding)
                team.addMember(b);
                if (isBalanced(team,maxPerGame,minRoles,globalAvg)) {
                    toRemove.add(b);
                } else {
                    team.members.remove(b); // undo add
                    continue;
                }
            }
            balanced.removeAll(toRemove);
            teams.add(team);
        }

        return teams;
    }

    public static void main(String[] args) {
        String csvFile = "C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code\\participants_sample.csv"; // your CSV file
        ArrayList<Participant> participants = loadParticipants(csvFile);

        int teamSize = 5;  // adjust as needed
        int maxPerGame = 2;
        int minRoles = 3;

        ArrayList<Team> teams = formBalancedTeams(participants,teamSize,maxPerGame,minRoles);

        // global skill avg
        int totalSkill=0;
        for (Participant p:participants) totalSkill+=p.skill;
        int globalAvg=totalSkill/participants.size();

        int balancedCount=0;
        int teamNumber=1;

        for (Team t:teams){
            boolean balanced = isBalanced(t,maxPerGame,minRoles,globalAvg);
            if (balanced) balancedCount++;
            System.out.println("=== TEAM "+teamNumber+" ===");
            for (Participant p:t.members){
                System.out.println(p.id+" | "+p.name+" | "+p.game+" | "+p.role+" | "+p.personalityType+" | Skill "+p.skill);
            }
            System.out.println("Balanced? : "+(balanced?"YES ✅":"NO ❌"));
            System.out.println();
            teamNumber++;
        }

        double percent = ((double)balancedCount/teams.size())*100;
        System.out.println("Balanced Teams: "+percent+"% ("+balancedCount+" of "+teams.size()+")");
    }
}
