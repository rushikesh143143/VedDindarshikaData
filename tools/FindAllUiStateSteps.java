import java.io.BufferedReader;
import java.io.FileReader;

public class FindAllUiStateSteps {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\chede appliances\\.gemini\\antigravity-acp\\brain\\0b74e90e-939c-4495-a541-f144e6b3c37f\\.system_generated\\logs\\transcript.jsonl";
        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.contains("UiState XML")) {
                int sIdx = line.indexOf("\"step_index\":");
                String stepNum = (sIdx != -1) ? line.substring(sIdx + 13, line.indexOf(",", sIdx)) : "unknown";
                // find some keywords
                String kw = "";
                if (line.contains("राशीभविष्य")) kw += "[राशीभविष्य] ";
                if (line.contains("विवाह")) kw += "[विवाह] ";
                if (line.contains("चतुर्थी")) kw += "[चतुर्थी] ";
                if (line.contains("एकादशी")) kw += "[एकादशी] ";
                if (line.contains("सुट्ट्या")) kw += "[सुट्ट्या] ";
                if (line.contains("सोने")) kw += "[सोने] ";
                if (line.contains("आरती")) kw += "[आरती] ";
                if (line.contains("अमावास्या") || line.contains("अमावस्या")) kw += "[अमावास्या] ";
                if (line.contains("पौर्णिमा")) kw += "[पौर्णिमा] ";
                if (line.contains("सूर्योदय")) kw += "[सूर्योदय] ";
                if (line.contains("राहुकाळ")) kw += "[राहुकाळ] ";
                if (line.contains("पंचांग")) kw += "[पंचांग] ";
                System.out.println("Step " + stepNum + ": " + kw);
            }
        }
        br.close();
    }
}
