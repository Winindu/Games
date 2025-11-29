package Test;
import java.util.logging.Level;
import java.util.logging.Logger;
//package AllInOne3;

import java.util.List;
import java.util.Scanner;

class SurveyTask implements Runnable {

    private static final Logger logger = Logger.getLogger(SurveyTask.class.getName());

    private List<Participant> surveyList;

    public SurveyTask(List<Participant> surveyList) {

        this.surveyList = surveyList;
        logger.fine("SurveyTask created");

    }

    @Override
    public void run() {
        try {
            logger.info("Survey started");

            ConsoleSurvey survey = new ConsoleSurvey(new Scanner(System.in));
            Participant p = survey.conduct();   // <-- any error here is caught

            synchronized (surveyList) {
                surveyList.add(p);
            }
            logger.info("Survey completed successfully for participant: " + p.name);

            System.out.println("✔ Survey completed by " + p.name);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error during survey execution", e);

            System.out.println("⚠ An unexpected error occurred during the survey.");
            System.out.println("⚠ The survey was not saved.");

        }
    }
}

