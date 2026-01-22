package com.edura.service;



import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ResumeBuilderService {

    private final ChatClient chatClient;

    public ResumeBuilderService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String buildResume(String name, String education, String experience, String skills) {
        String prompt = """
                Build a professional resume in structured format.

                Name: %s
                Education: %s
                Experience: %s
                Skills: %s

                Output should include:
                - Summary
                - Education
                - Experience
                - Skills
                """.formatted(name, education, experience, skills);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
