package Test;

//package AllInOne3;

import java.util.List;
import java.util.Scanner;

class SurveyTask implements Runnable {
    private List<Participant> surveyList;

    public SurveyTask(List<Participant> surveyList) {
        this.surveyList = surveyList;
    }

    @Override
    public void run() {
        ConsoleSurvey survey = new ConsoleSurvey(new Scanner(System.in));
        Participant p = survey.conduct();   // <-- template method
        synchronized (surveyList) {
            surveyList.add(p);
        }
        System.out.println("✔ Survey completed by " + p.name);
    }
}

