package Test;

//package Test;

public class Config {

    private static Config instance;

    // Default constraint values
    int teamSize = 5;
    int gameCap = 2;
    int minRoles = 3;

    int minLeaders = 1;
    int maxLeaders = 1;

    int minThinkers = 1;
    int maxThinkers = 2;

    private Config() {}  // private constructor

    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }
}

