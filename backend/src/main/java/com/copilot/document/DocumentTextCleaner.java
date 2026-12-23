package com.copilot.document;

import org.springframework.stereotype.Service;

@Service
public class DocumentTextCleaner {

    public String clean(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        return text
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replaceAll("[\\t ]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}