package ru.nsu.batyaev;

public class Main {
    public static void main(String[] args) {
        Table.Builder tableBuilder = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

        for (int i = 1; i <= 5; i++) {
            final var value = (int) (Math.random() * 10);
            if (value > 5) {
                tableBuilder.addRow(i, new Text.Bold(String.valueOf(value)));
            } else {
                tableBuilder.addRow(i, (int) (Math.random() * 10));
            }
        }
        System.out.println(tableBuilder.build());
        System.out.println();

        MarkdownDocument doc = new MarkdownDocument.Builder()
                .add(new Heading.Builder().withLevel(1).withContent("Документация").build())
                .add(new Text.Builder()
                        .append("Поддерживается ")
                        .bold("жирный")
                        .append(", ")
                        .italic("курсив")
                        .append(", ")
                        .strikeThrough("зачеркнутый")
                        .append(" и ")
                        .inlineCode("код")
                        .append(".")
                        .build())
                .add(new Quote.Builder()
                        .addLine("Простой код легче поддерживать.")
                        .addLine(new Text.Italic("— Народная мудрость"))
                        .build())
                .add(new UnorderedList.Builder()
                        .addItem("Элемент A")
                        .addItem(new OrderedList.Builder()
                                .addItems("Подпункт 1", "Подпункт 2")
                                .build())
                        .addItem("Элемент B")
                        .build())
                .add(new TaskList.Builder()
                        .addDone("Спроектировать иерархию Element")
                        .addTodo("Написать модульные тесты")
                        .build())
                .add(new Link.Builder()
                        .withText("Репозиторий")
                        .withUrl("https://example.com")
                        .withTitle("Открыть сайт")
                        .build())
                .add(new Image.Builder()
                        .withAltText("Логотип")
                        .withUrl("https://example.com/logo.png")
                        .build())
                .add(new CodeBlock.Builder()
                        .withLanguage("java")
                        .addLine("System.out.println(\"Hello, Markdown!\");")
                        .build())
                .build();

        System.out.println(doc);

        Element b1 = new Text.Bold("8");
        Element b2 = new Text.Bold("8");
        Element plain = new Text("8");
        System.out.println("\nb1.equals(b2): " + b1.equals(b2));
        System.out.println("b1.equals(plain): " + b1.equals(plain));
    }
}
