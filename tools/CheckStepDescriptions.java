import java.io.BufferedReader;
import java.io.FileReader;

public class CheckStepDescriptions {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\logs\\transcript.jsonl";
        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.contains("\"step_index\":2397") ||
                line.contains("\"step_index\":2477") ||
                line.contains("\"step_index\":2566") ||
                line.contains("\"step_index\":2718") ||
                line.contains("\"step_index\":2842") ||
                line.contains("\"step_index\":2850")) {

                int textIdx = line.indexOf("displayText");
                if (textIdx != -1) {
                    System.out.println(line.substring(textIdx, Math.min(line.length(), textIdx + 120)));
                } else {
                    int contentIdx = line.indexOf("content");
                    if (contentIdx != -1) {
                        System.out.println(line.substring(contentIdx, Math.min(line.length(), contentIdx + 140)));
                    }
                }
            }
        }
        br.close();
    }
}
