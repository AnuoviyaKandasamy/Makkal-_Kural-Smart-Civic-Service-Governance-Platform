package service;

import model.Complaint;
import java.util.HashMap;
import java.util.Map;

/**
 * Enterprise AI Service for Civic Intelligence.
 * In a real-world scenario, this would call OpenAI, Azure AI, or a local LLM.
 */
public class AiService {

    public Map<String, String> analyzeComplaint(String description) {
        Map<String, String> results = new HashMap<>();
        String desc = description.toLowerCase();

        // 1. Mock Sentiment Analysis
        if (desc.contains("urgent") || desc.contains("danger") || desc.contains("dying") || desc.contains("emergency")) {
            results.put("sentiment", "NEGATIVE_CRITICAL");
            results.put("priority", "URGENT");
        } else if (desc.contains("bad") || desc.contains("smell") || desc.contains("broken")) {
            results.put("sentiment", "NEGATIVE");
            results.put("priority", "HIGH");
        } else {
            results.put("sentiment", "NEUTRAL");
            results.put("priority", "MEDIUM");
        }

        // 2. Mock Categorization
        if (desc.contains("water") || desc.contains("pipe") || desc.contains("leak")) {
            results.put("category", "Water Supply");
        } else if (desc.contains("garbage") || desc.contains("waste") || desc.contains("trash") || desc.contains("clean")) {
            results.put("category", "Sanitation");
        } else if (desc.contains("road") || desc.contains("pothole") || desc.contains("street")) {
            results.put("category", "Roads");
        } else if (desc.contains("light") || desc.contains("dark") || desc.contains("electricity")) {
            results.put("category", "Electricity");
        } else {
            results.put("category", "General");
        }

        // 3. Mock Summarization
        results.put("summary", "Automated AI Summary: The citizen reported an issue regarding " + 
                    (results.get("category")) + " which appears to be " + 
                    (results.get("sentiment").toLowerCase().replace("_", " ")) + " in nature.");

        return results;
    }

    public void enrichComplaintWithAi(Complaint c) {
        Map<String, String> aiData = analyzeComplaint(c.getDescription());
        c.setAiCategory(aiData.get("category"));
        c.setAiPriority(aiData.get("priority"));
        c.setAiSentiment(aiData.get("sentiment"));
        c.setAiSummary(aiData.get("summary"));
        
        // Optionally override priority if AI detects high urgency
        if ("URGENT".equals(aiData.get("priority"))) {
            c.setPriority("URGENT");
        }
    }
}
