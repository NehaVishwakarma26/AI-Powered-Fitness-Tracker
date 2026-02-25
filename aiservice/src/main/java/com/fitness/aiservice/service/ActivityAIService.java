package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAIService {
    private final GeminiService geminiService;

    public Recommendation generateRecommendation(Activity activity) {
        String prompt =createPromptForActivity(activity);
        String aiResponse=geminiService.getAnswer(prompt);
        log.info("Response from AI:{}",aiResponse);
        return processAiResponse(activity,aiResponse);
    }

    private Recommendation processAiResponse(Activity activity,String aiResponse) {
        try{
            ObjectMapper mapper=new ObjectMapper();
            JsonNode rootNode=mapper.readTree(aiResponse);
            JsonNode textNode = rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            String jsonContent=textNode.asText()
                    .replaceAll("```json\\n","")
                    .replaceAll("\\n```","")
                    .trim();

            log.info("Parsed response from ai {}",jsonContent);

            JsonNode analysisJson=mapper.readTree(jsonContent);

            JsonNode analysisNode=analysisJson.path("analysis");
            StringBuilder fullAnalysis=new StringBuilder();
            addAnalysisSection(fullAnalysis,analysisNode,"overall","Overall:");
            addAnalysisSection(fullAnalysis,analysisNode,"intensity","Intensity:");
            addAnalysisSection(fullAnalysis,analysisNode,"caloriesBurned","Calories Burned:");
            addAnalysisSection(fullAnalysis,analysisNode,"duration","Duration:");

            List<String> improvements=extractImprovements(analysisJson.path("improvements"));
            List<String> suggestions=extractSuggestions(analysisJson.path("nextWorkoutSuggestions"));
            List<String> safety=extractSafetyGuidelines(analysisJson.path("safetyTips"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();
        } catch (Exception e) {

            e.printStackTrace();
            return CreateDefaultRecommendation(activity);
        }
    }

    private Recommendation CreateDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("Unable to generate detailed analysis")
                .improvements(Collections.singletonList("Continue with your current workout"))
                .suggestions(Collections.singletonList("Consider consulting a professional"))
                .safety(Arrays.asList(
                        "Always warm up before exrcise",
                        "Stay hydrated",
                        "Listen to your vody"
                ))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafetyGuidelines(JsonNode safetyNode) {
        List<String> safety=new ArrayList<>();
        if(safetyNode.isArray()) {
            safetyNode.forEach(item -> safety.add(item.asText()));

        }
        return  safety.isEmpty() ?
                Collections.singletonList("Folloe general safety guidelines"):safety;
    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions=new ArrayList<>();
        if(suggestionsNode.isArray()) {
            suggestionsNode.forEach(suggestion -> {
                String workout=suggestion.path("workout").asText();
                String description=suggestion.path("description").asText();
                suggestions.add(String.format("%s:%s",workout,description));
            });

        }
        return  suggestions.isEmpty() ?
                Collections.singletonList("No specific suggestions provided"):suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements=new ArrayList<>();
        if(improvementsNode.isArray()) {
            improvementsNode.forEach(improvement -> {
                String area=improvement.path("area").asText();
                String detail=improvement.path("recommendation").asText();
                improvements.add(String.format("%s:%s",area,detail));
            });

        }
        return  improvements.isEmpty() ?
                Collections.singletonList("No specific improvement provided"):improvements;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
        if(!analysisNode.path(key).isMissingNode()) {
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }

    private String createPromptForActivity(Activity activity) {

        return String.format("""
You are a professional fitness coach and sports analyst.

Analyze the following fitness activity and provide personalized insights and recommendations.

Return the response in **STRICT JSON FORMAT ONLY** as shown below.
Do NOT add explanations, markdown, or extra text.

EXPECTED JSON FORMAT:
{
  "analysis": {
    "overall": "Overall performance summary",
    "intensity": "Low / Moderate / High with reasoning",
    "caloriesBurned": "Analysis of calories burned",
    "duration": "Comment on workout duration"
  },
  "improvements": [
    {
      "area": "Area to improve",
      "recommendation": "Clear and actionable recommendation"
    }
  ],
  "nextWorkoutSuggestions": [
    {
      "workout": "Workout name",
      "description": "Why this workout is recommended"
    }
  ],
  "safetyTips": [
    "Safety tip 1",
    "Safety tip 2"
  ]
}

ACTIVITY DATA:
- Activity Type: %s
- Duration (minutes): %d
- Calories Burned: %d
- Start Time: %s
- Additional Metrics: %s

Focus on:
- Performance evaluation
- Improvement suggestions
- Next workout planning
- Safety guidance

Ensure the response follows the EXACT JSON structure above.
""",
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getStartTime(),
                activity.getAdditionalMetrics()
        );
    }


}
