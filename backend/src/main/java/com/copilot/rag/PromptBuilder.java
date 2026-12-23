
package com.copilot.rag;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildPrompt(
            String question,
            List<Document> retrievedChunks) {

        StringBuilder context = new StringBuilder();

        for (int i = 0; i < retrievedChunks.size(); i++) {
            context.append("Source ")
                   .append(i + 1)
                   .append(":\n")
                   .append(retrievedChunks.get(i).getText())
                   .append("\n\n");
        }

        return """
                You are a helpful DevOps Documentation Assistant.

                Answer the user's question using only the provided context.

                If the answer is not available in the context,
                clearly say that the documentation does not contain
                enough information.

                Do not invent commands or technical details.

                CONTEXT:
                %s

                USER QUESTION:
                %s

                ANSWER:
                """.formatted(context, question);
    }
}
