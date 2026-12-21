package legacy;

import java.io.*;
import java.util.*;

/**
 * ORIGINAL (pre-refactoring) resume screening code, as handed over by the maintenance team.
 * Kept unchanged for comparison. It is deliberately NOT part of the Maven build's real sources.
 */
public class ResumeScreeningSystem {

    public String name;
    public String email;
    public String fileName;
    public String content;
    public List<String> log = new ArrayList<String>();

    // one giant method that validates, parses, scores and decides
    public String screen(String name, String email, String fileName, String content, String job) {
        this.name = name;
        this.email = email;
        this.fileName = fileName;
        this.content = content;
        String result = null;
        try {
            // validate name
            if (name == null || name.equals("")) {
                System.out.println("bad name");
                return "REJECT";
            }
            if (name.length() > 50) {
                System.out.println("bad name");
                return "REJECT";
            }
            // validate email
            if (email == null || email.equals("")) {
                System.out.println("bad email");
                return "REJECT";
            }
            if (email.indexOf("@") < 0) {
                System.out.println("bad email");
                return "REJECT";
            }
            // validate file
            if (!(fileName.endsWith(".pdf") || fileName.endsWith(".docx") || fileName.endsWith(".txt"))) {
                System.out.println("bad file");
                return "REJECT";
            }
            if (content.length() < 20) {
                System.out.println("empty");
                return "REJECT";
            }
            // parse skills
            int skillScore = 0;
            String lower = content.toLowerCase();
            if (job.equals("java developer")) {
                if (lower.contains("java")) skillScore += 20;
                if (lower.contains("spring")) skillScore += 20;
                if (lower.contains("sql")) skillScore += 20;
            } else if (job.equals("data analyst")) {
                if (lower.contains("python")) skillScore += 20;
                if (lower.contains("sql")) skillScore += 20;
                if (lower.contains("statistics")) skillScore += 20;
            } else if (job.equals("web developer")) {
                if (lower.contains("html")) skillScore += 20;
                if (lower.contains("javascript")) skillScore += 20;
                if (lower.contains("css")) skillScore += 20;
            }
            // parse experience
            int exp = 0;
            int idx = lower.indexOf("experience:");
            if (idx >= 0) {
                String rest = lower.substring(idx + 11).trim();
                String num = rest.split(" ")[0];
                exp = Integer.parseInt(num);
            }
            int expScore = exp * 5;
            if (expScore > 30) expScore = 30;
            // education
            int eduScore = 0;
            if (lower.contains("phd")) eduScore = 10;
            else if (lower.contains("masters")) eduScore = 8;
            else if (lower.contains("bachelors")) eduScore = 5;
            // "AI" call
            int total = skillScore + expScore + eduScore;
            AiModel model = new AiModel();
            int aiBoost = model.predict(content);
            total = total + aiBoost;
            if (total >= 75) result = "SHORTLIST";
            else if (total >= 50) result = "REVIEW";
            else result = "REJECT";
            log.add(name + " " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // almost the same code as screen(), copied for batch mode
    public List<String> screenBatch(List<String[]> apps, String job) {
        List<String> results = new ArrayList<String>();
        for (String[] a : apps) {
            String r = null;
            try {
                if (a[0] == null || a[0].equals("")) {
                    System.out.println("bad name");
                    results.add("REJECT");
                    continue;
                }
                if (a[1] == null || a[1].indexOf("@") < 0) {
                    System.out.println("bad email");
                    results.add("REJECT");
                    continue;
                }
                if (!(a[2].endsWith(".pdf") || a[2].endsWith(".docx") || a[2].endsWith(".txt"))) {
                    System.out.println("bad file");
                    results.add("REJECT");
                    continue;
                }
                r = screen(a[0], a[1], a[2], a[3], job);
                results.add(r);
            } catch (Exception e) {
                e.printStackTrace();
                results.add(null);
            }
        }
        return results;
    }

    /** Stand-in for the remote AI model; throws at random-ish times. */
    static class AiModel {
        int predict(String text) {
            if (text.length() > 5000) {
                throw new RuntimeException("model timeout");
            }
            return text.length() % 7;
        }
    }
}
