package code;

import java.io.*;
import java.util.*;

public class Main2 {

    static class Participant {
        String id, name, email, game, role, personalityType;
        int skill;
        Participant(String id,String name,String email,String game,int skill,String role,String personalityType){
            this.id=id; this.name=name; this.email=email; this.game=game; this.skill=skill; this.role=role; this.personalityType=personalityType;
        }
    }

    static class Team{
        ArrayList<Participant> members = new ArrayList<>();
        HashMap<String,Integer> gameCount = new HashMap<>();
        HashMap<String,Integer> roleCount = new HashMap<>();
        HashMap<String,Integer> personalityCount = new HashMap<>();
        int skillSum=0;

        void addMember(Participant p){
            members.add(p);
            gameCount.put(p.game, gameCount.getOrDefault(p.game,0)+1);
            roleCount.put(p.role, roleCount.getOrDefault(p.role,0)+1);
            personalityCount.put(p.personalityType, personalityCount.getOrDefault(p.personalityType,0)+1);
            skillSum+=p.skill;
        }

        int avgSkill(){ return skillSum/members.size();}
    }

    static ArrayList<Participant> loadCSV(String filename){
        ArrayList<Participant> list = new ArrayList<>();
        try(BufferedReader br=new BufferedReader(new FileReader(filename))){
            br.readLine(); // skip header
            String line;
            while((line=br.readLine())!=null){
                String[] d = line.split(",");
                Participant p = new Participant(d[0],d[1],d[2],d[3],Integer.parseInt(d[4]),d[5],d[7]);
                list.add(p);
            }
        }catch(IOException e){System.out.println("CSV error:"+e.getMessage());}
        return list;
    }

    static boolean isBalanced(Team t,int maxPerGame,int minRoles,int globalAvg){
        for(String g:t.gameCount.keySet()) if(t.gameCount.get(g)>maxPerGame) return false;
        if(t.roleCount.size()<minRoles) return false;
        int leaders=t.personalityCount.getOrDefault("Leader",0);
        int thinkers=t.personalityCount.getOrDefault("Thinker",0);
        int balanced=t.personalityCount.getOrDefault("Balanced",0);
        int total=t.members.size();
        if(leaders!=1 || thinkers!=1 || balanced!=total-leaders-thinkers) return false;
        if(Math.abs(t.avgSkill()-globalAvg)>15) return false;
        return true;
    }

    static ArrayList<Team> formTeams(ArrayList<Participant> participants,int teamSize,int maxPerGame,int minRoles){
        ArrayList<Participant> leaders = new ArrayList<>();
        ArrayList<Participant> thinkers = new ArrayList<>();
        ArrayList<Participant> balanced = new ArrayList<>();

        int totalSkill=0;
        for(Participant p:participants){
            totalSkill+=p.skill;
            switch(p.personalityType){
                case "Leader": leaders.add(p); break;
                case "Thinker": thinkers.add(p); break;
                default: balanced.add(p); break;
            }
        }
        int globalAvg = totalSkill/participants.size();

        ArrayList<Team> teams = new ArrayList<>();

        while(!leaders.isEmpty() || !thinkers.isEmpty() || !balanced.isEmpty()){
            Team team = new Team();
            // Add 1 Leader
            if(!leaders.isEmpty()){
                team.addMember(leaders.remove(0));
            }
            // Add 1 Thinker
            if(!thinkers.isEmpty()){
                team.addMember(thinkers.remove(0));
            }
            // Add remaining Balanced members
            while(team.members.size()<teamSize && !balanced.isEmpty()){
                Participant candidate = balanced.get(0);
                int count = team.gameCount.getOrDefault(candidate.game,0);
                if(count>=maxPerGame){
                    // If game cap reached, rotate candidate to end
                    balanced.remove(0);
                    balanced.add(candidate);
                    continue;
                }
                team.addMember(candidate);
                balanced.remove(0);
            }
            // If still less than 5, fill from any remaining thinkers/leaders to reach teamSize
            while(team.members.size()<teamSize){
                if(!thinkers.isEmpty()){ team.addMember(thinkers.remove(0)); continue;}
                if(!leaders.isEmpty()){ team.addMember(leaders.remove(0)); continue;}
                if(!balanced.isEmpty()){ team.addMember(balanced.remove(0)); continue;}
            }
            teams.add(team);
        }

        return teams;
    }

    public static void main(String[] args){
        ArrayList<Participant> participants = loadCSV("C:\\Users\\RichardxMartin\\OneDrive\\OOP\\oopcw\\src\\code\\participants_sample.csv");

        int teamSize=5;
        int maxPerGame=2;
        int minRoles=3;

        int totalSkill=0;
        for(Participant p:participants) totalSkill+=p.skill;
        int globalAvg=totalSkill/participants.size();

        ArrayList<Team> teams = formTeams(participants,teamSize,maxPerGame,minRoles);

        int balancedCount=0;
        int teamNum=1;
        for(Team t:teams){
            boolean balanced=isBalanced(t,maxPerGame,minRoles,globalAvg);
            if(balanced) balancedCount++;
            System.out.println("=== TEAM "+teamNum+" ===");
            for(Participant p:t.members){
                System.out.println(p.id+" | "+p.name+" | "+p.game+" | "+p.role+" | "+p.personalityType+" | Skill "+p.skill);
            }
            System.out.println("Balanced? :"+(balanced?"YES ✅":"NO ❌"));
            System.out.println();
            teamNum++;
        }

        System.out.println("Balanced Teams: "+((double)balancedCount/teams.size()*100)+"% ("+balancedCount+" of "+teams.size()+")");
        System.out.println("Total teams formed: "+teams.size());
    }
}

