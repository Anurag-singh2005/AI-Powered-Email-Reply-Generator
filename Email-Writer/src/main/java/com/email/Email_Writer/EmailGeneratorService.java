package com.email.Email_Writer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jdk.jfr.ContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class EmailGeneratorService {

    private final WebClient webClient;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public EmailGeneratorService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String generateEmailReply(EmailRequest emailRequest){

        //building a prompt
        String prompt=buildPrompt(emailRequest);

        //Crafting Request
        Map<String,Object> requstBody=Map.of("contents",new Object[]{Map.of("parts",new Object[]{
                Map.of("text",prompt)
                })
        });

        //Do request and get response
        String response=webClient.post()
                .uri(geminiApiUrl)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", geminiApiKey)

                .bodyValue(requstBody)
                .retrieve()
                .bodyToMono(String.class).
                block();

        //extract response and return
        return extractResponseContent(response);
    }




    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper=new ObjectMapper();
            JsonNode rootNode=mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        }
        catch (Exception e){
            return "error request :" +e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt=new StringBuilder();
        prompt.append("generate the professional email reply for the following email content. please don't generate subject line and generate in few words ");
        if(emailRequest.getTone() !=null && !emailRequest.getTone().isEmpty()){
            prompt.append("use a ").append(emailRequest.getTone()).append(" tone. ");
        }
        prompt.append("\n original email:\n").append(emailRequest.getEmailContent());
        return prompt.toString();
    }
}

// .uri(geminiApiUrl + geminiApiKey)
//                .header("Content-Type", "application/json")