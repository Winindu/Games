import java.util.ArrayList;
import java.util.List;

public class TeamSetsGenerator {

    public static void main(String[] args) {
        ArrayList<String> A = new ArrayList<>();
        ArrayList<String> B = new ArrayList<>();
        ArrayList<String> C = new ArrayList<>();

        fill(A, "A", 20);  // Example small sizes
        fill(B, "B", 20);
        fill(C, "C", 20);

        List<List<List<String>>> allTeamSets = new ArrayList<>();
        generateTeamSets(A, B, C, new ArrayList<>(), allTeamSets);

        System.out.println("Total team sets: " + allTeamSets.size());
//        for (List<List<String>> teamSet : allTeamSets) {
//            System.out.println(teamSet);
//        }
    }

    // Fill method
    public static void fill(ArrayList<String> list, String prefix, int size) {
        for (int i = 1; i <= size; i++) {
            list.add(prefix + i);
        }
    }

    // Recursive method to generate all team sets
    public static void generateTeamSets(
            ArrayList<String> A,
            ArrayList<String> B,
            ArrayList<String> C,
            List<List<String>> currentSet,
            List<List<List<String>>> allTeamSets
    ) {
        if (A.isEmpty() || B.isEmpty() || C.isEmpty()) {
            // When all pools are empty, add current team set
            if (A.isEmpty() && B.isEmpty() && C.isEmpty()) {
                allTeamSets.add(new ArrayList<>(currentSet));
            }
            return;
        }

        // Try every combination of one from each pool
        for (int i = 0; i < A.size(); i++) {
            String a = A.remove(i);
            for (int j = 0; j < B.size(); j++) {
                String b = B.remove(j);
                for (int k = 0; k < C.size(); k++) {
                    String c = C.remove(k);

                    // Form a team
                    List<String> team = new ArrayList<>();
                    team.add(a);
                    team.add(b);
                    team.add(c);
                    currentSet.add(team);

                    // Recurse for next teams
                    generateTeamSets(A, B, C, currentSet, allTeamSets);

                    // Backtrack
                    currentSet.remove(currentSet.size() - 1);
                    C.add(k, c);
                }
                B.add(j, b);
            }
            A.add(i, a);
        }
    }
}
