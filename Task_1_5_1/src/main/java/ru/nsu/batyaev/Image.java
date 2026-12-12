package ru.nsu.batyaev;

public class Image extends Link {

    public Image(String altText, String url, String title) {
        super(altText, url, title);
    }

    public Image(String altText, String url) {
        super(altText, url, null);
    }

    @Override
    public String serialize() {
        return "!" + super.serialize();
    }

    public static class Builder {
        private String altText = "";
        private String url;
        private String title;

        public Builder withAltText(String altText) {
            this.altText = altText;
            return this;
        }

        public Builder withUrl(String url) {
            this.url = url;
            return this;
        }

        public Builder withTitle(String title) {
            this.title = title;
            return this;
        }

        public Image build() {
            return new Image(altText, url, title);
        }
    }
}
