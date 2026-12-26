package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CodeBlock extends Element {

    private final String language;
    private final String code;

    public CodeBlock(String language, String code) {
        this.language = language == null ? "" : language;
        this.code = code == null ? "" : code;
    }

    @Override
    public String serialize() {
        return "```" + language + "\n" + code + "\n```";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CodeBlock codeBlock = (CodeBlock) o;
        return Objects.equals(language, codeBlock.language)
                && Objects.equals(code, codeBlock.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(language, code);
    }

    public static class Builder {
        private String language = "";
        private final List<String> lines = new ArrayList<>();

        public Builder withLanguage(String language) {
            this.language = language;
            return this;
        }

        public Builder addLine(String line) {
            lines.add(line);
            return this;
        }

        public Builder withCode(String code) {
            lines.clear();
            if (code != null) {
                lines.add(code);
            }
            return this;
        }

        public CodeBlock build() {
            return new CodeBlock(language, String.join("\n", lines));
        }
    }
}
