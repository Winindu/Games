package Test;

//package Test;

public class Config {

    private static Config instance;

    // Default constraint values
    public int teamSize = 5;
    public int gameCap = 2;
    public int minRoles = 3;

    public int minLeaders = 1;
    public int maxLeaders = 1;

    public int minThinkers = 1;
    public int maxThinkers = 2;

    private Config() {}  // private constructor

    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }
}

