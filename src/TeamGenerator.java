import java.util.ArrayList;
import java.util.List;

public class TeamGenerator {

    public static void main(String[] args) {

        // ----- 5 ARRAYLISTS -----
        ArrayList<String> A = new ArrayList<>();
        ArrayList<String> B = new ArrayList<>();
        ArrayList<String> C = new ArrayList<>();
        ArrayList<String> D = new ArrayList<>();
        ArrayList<String> E = new ArrayList<>();

        // Example: fill them with a1, a2, b1, b2 ... etc
        fill(A, "A", 25);  // size example
        fill(B, "B", 20);
        fill(C, "C", 18);
        fill(D, "D", 22);
        fill(E, "E", 15);

        // Put them into a master list
        List<ArrayList<String>> lists = List.of(A, B, C, D, E);

        // All team combinations
        List<List<String>> allTeams = generateAllTeams(lists);

        System.out.println("Total teams generated: " + allTeams.size());
        // Print sample
        for (int i = 0; i < Math.min(10, allTeams.size()); i++) {
            System.out.println(allTeams.get(i));
        }
//        int count = 1;
//        for (List<String> team : allTeams) {
//            System.out.println(count+". "+team);
//            count++;
//        }
    }

    // Fills list with A1, A2, A3 ...
    static void fill(ArrayList<String> list, String prefix, int count) {
        for (int i = 1; i <= count; i++) {
            list.add(prefix + i);
        }
    }

    // Generate all valid teams of 3 (one from 3 different lists)
    static List<List<String>> generateAllTeams(List<ArrayList<String>> lists) {

        List<List<String>> teams = new ArrayList<>();

        // Choose 3 different lists out of 5
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                for (int k = j + 1; k < 5; k++) {

                    ArrayList<String> L1 = lists.get(i);
                    ArrayList<String> L2 = lists.get(j);
                    ArrayList<String> L3 = lists.get(k);

                    // Pick 1 from each list → form team of 3
                    for (String p1 : L1) {
                        for (String p2 : L2) {
                            for (String p3 : L3) {
                                List<String> team = List.of(p1, p2, p3);
                                teams.add(team);
                            }
                        }
                    }
                }
            }
        }
        return teams;
    }
}
