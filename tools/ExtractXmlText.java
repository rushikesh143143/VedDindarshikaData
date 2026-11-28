import java.io.BufferedReader;
import java.io.FileReader;

public class ExtractXmlText {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\logs\\transcript.jsonl";
        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.contains("\"step_index\":2397") || line.contains("\"step_index\":2477") || line.contains("\"step_index\":2718")) {
                int start = line.indexOf("step_index");
                System.out.println("=== " + line.substring(start, start + 20) + " ===");
                // Look for text attributes in XML
                int idx = 0;
                while ((idx = line.indexOf("text=\\\"", idx)) != -1) {
                    int end = line.indexOf("\\\"", idx + 7);
                    if (end != -1) {
                        String t = line.substring(idx + 7, end);
                        if (t.length() > 1 && !t.matches("\\d+")) {
                            System.out.println("  " + t);
                        }
                        idx = end + 2;
                    } else break;
                }
            }
        }
        br.close();
    }
}
