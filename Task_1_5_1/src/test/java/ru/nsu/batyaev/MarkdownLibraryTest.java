package ru.nsu.batyaev;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownLibraryTest {

    @Nested
    @DisplayName("Text и форматирование")
    class TextTests {

        @Test
        void plainTextSerializesValueAndHandlesNull() {
            assertEquals("Hello", new Text("Hello").serialize());
            assertEquals("42", new Text(42).serialize());
            assertEquals("", new Text(null).serialize());
            assertEquals("Hello", new Text("Hello").toString());
        }

        @Test
        void textStylesSerializeCorrectly() {
            assertEquals("**bold**", new Text.Bold("bold").serialize());
            assertEquals("*italic*", new Text.Italic("italic").serialize());
            assertEquals("~~old~~", new Text.StrikeThrough("old").serialize());
            assertEquals("`code()`", new Text.InlineCode("code()").serialize());
        }

        @Test
        void nestedFormattingSerializesRecursively() {
            Element nested = new Text.Bold(new Text.Italic(new Text.StrikeThrough("combo")));
            assertEquals("***~~combo~~***", nested.serialize());
        }

        @Test
        void compositeBuilderCombinesFormattedParts() {
            Text.Composite composite = new Text.Builder()
                    .append("Use ")
                    .inlineCode("var")
                    .append(" for ")
                    .bold("local")
                    .append(" ")
                    .italic("variables")
                    .append(" ")
                    .strikeThrough("only")
                    .build();

            assertEquals("Use `var` for **local** *variables* ~~only~~", composite.serialize());
        }
    }

    @Nested
    @DisplayName("Heading")
    class HeadingTests {

        @Test
        void serializesLevelsFromOneToSix() {
            for (int level = 1; level <= 6; level++) {
                Heading heading = new Heading.Builder()
                        .withLevel(level)
                        .withContent("Title")
                        .build();
                assertEquals("#".repeat(level) + " Title", heading.serialize());
            }
        }

        @Test
        void supportsFormattedContent() {
            Heading heading = new Heading.Builder()
                    .withLevel(2)
                    .withContent(new Text.InlineCode("init()"))
                    .build();
            assertEquals("## `init()`", heading.serialize());
        }

        @Test
        void throwsOnInvalidLevel() {
            assertThrows(IllegalArgumentException.class, () -> new Heading(0, "Invalid"));
            assertThrows(IllegalArgumentException.class, () -> new Heading(7, "Invalid"));
            assertThrows(IllegalArgumentException.class, () ->
                    new Heading.Builder().withLevel(-1).withContent("Invalid").build());
        }
    }

    @Nested
    @DisplayName("Quote")
    class QuoteTests {

        @Test
        void serializesSingleAndMultiLineQuotes() {
            Quote quote = new Quote.Builder()
                    .addLine("First line")
                    .addLine(new Text.Italic("Second line"))
                    .build();

            assertEquals("> First line\n> *Second line*", quote.serialize());
        }

        @Test
        void handlesEmbeddedNewLinesAndEmptyLines() {
            Quote quote = new Quote.Builder()
                    .addLine("Paragraph 1\n\nParagraph 2")
                    .build();

            assertEquals("> Paragraph 1\n>\n> Paragraph 2", quote.serialize());
        }

        @Test
        void emptyQuoteSerializesToEmptyString() {
            Quote empty = new Quote.Builder().build();
            assertEquals("", empty.serialize());
        }
    }

    @Nested
    @DisplayName("Link и Image")
    class LinkAndImageTests {

        @Test
        void linkSerializesWithAndWithoutTitle() {
            Link simple = new Link.Builder()
                    .withText("Docs")
                    .withUrl("https://example.com")
                    .build();
            assertEquals("[Docs](https://example.com)", simple.serialize());

            Link withTitle = new Link.Builder()
                    .withText(new Text.Bold("Docs"))
                    .withUrl("https://example.com")
                    .withTitle("Read more")
                    .build();
            assertEquals("[**Docs**](https://example.com \"Read more\")", withTitle.serialize());
        }

        @Test
        void linkIgnoresEmptyTitleAndRejectsNullUrl() {
            Link emptyTitle = new Link("Docs", "https://example.com", "");
            assertEquals("[Docs](https://example.com)", emptyTitle.serialize());

            assertThrows(NullPointerException.class, () ->
                    new Link.Builder().withText("Broken").build());
        }

        @Test
        void imageSerializesWithBangPrefix() {
            Image img = new Image.Builder()
                    .withAltText("Logo")
                    .withUrl("https://example.com/logo.png")
                    .withTitle("Site logo")
                    .build();

            assertEquals("![Logo](https://example.com/logo.png \"Site logo\")", img.serialize());
        }
    }

    @Nested
    @DisplayName("CodeBlock")
    class CodeBlockTests {

        @Test
        void serializesWithLanguageAndMultipleLines() {
            CodeBlock block = new CodeBlock.Builder()
                    .withLanguage("java")
                    .addLine("int x = 1;")
                    .addLine("System.out.println(x);")
                    .build();

            assertEquals("```java\nint x = 1;\nSystem.out.println(x);\n```", block.serialize());
        }

        @Test
        void withCodeReplacesPreviousLinesAndHandlesNulls() {
            CodeBlock block = new CodeBlock.Builder()
                    .withLanguage(null)
                    .addLine("old")
                    .withCode("new code")
                    .build();

            assertEquals("```\nnew code\n```", block.serialize());
        }
    }

    @Nested
    @DisplayName("Списки (UnorderedList и OrderedList)")
    class ListTests {

        @Test
        void unorderedListUsesCustomMarkersAndRejectsInvalidMarker() {
            UnorderedList list = new UnorderedList.Builder()
                    .withMarker('*')
                    .addItems("One", new Text.Bold("Two"))
                    .build();

            assertEquals("* One\n* **Two**", list.serialize());

            assertThrows(IllegalArgumentException.class, () ->
                    new UnorderedList.Builder().withMarker('#').addItem("Bad").build());
        }

        @Test
        void orderedListRespectsStartIndexAndNestedLists() {
            UnorderedList nested = new UnorderedList.Builder()
                    .addItems("Sub A", "Sub B")
                    .build();

            OrderedList list = new OrderedList.Builder()
                    .withStartIndex(3)
                    .addItem("First")
                    .addItem(nested)
                    .addItem("Second")
                    .build();

            String expected = String.join("\n",
                    "3. First",
                    "   - Sub A",
                    "   - Sub B",
                    "4. Second"
            );
            assertEquals(expected, list.serialize());
        }

        @Test
        void multiLineListItemPreservesIndentation() {
            UnorderedList list = new UnorderedList.Builder()
                    .addItem("Line 1\nLine 2")
                    .build();

            assertEquals("- Line 1\n  Line 2", list.serialize());
        }
    }

    @Nested
    @DisplayName("TaskList")
    class TaskListTests {

        @Test
        void serializesCompletedAndPendingTasks() {
            TaskList tasks = new TaskList.Builder()
                    .addDone("Implement Element")
                    .addTodo(new Text.InlineCode("writeTests()"))
                    .addTask("Review PR", true)
                    .build();

            String expected = String.join("\n",
                    "- [x] Implement Element",
                    "- [ ] `writeTests()`",
                    "- [x] Review PR"
            );
            assertEquals(expected, tasks.serialize());
        }
    }

    @Nested
    @DisplayName("Table")
    class TableTests {

        @Test
        void serializesTableWithRightAndLeftAlignment() {
            Table table = new Table.Builder()
                    .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                    .addRow("Index", "Random")
                    .addRow(1, new Text.Bold("8"))
                    .addRow(2, 2)
                    .build();

            String expected = String.join("\n",
                    "| Index | Random |",
                    "| -----:| ------ |",
                    "|     1 | **8**  |",
                    "|     2 | 2      |"
            );
            assertEquals(expected, table.serialize());
        }

        @Test
        void handlesCenterAlignmentMinWidthAndUnevenRows() {
            Table table = new Table.Builder()
                    .withAlignments(Table.ALIGN_CENTER, Table.ALIGN_LEFT)
                    .addRow("A", "B")
                    .addRow("X")
                    .build();

            String expected = String.join("\n",
                    "|  A  | B   |",
                    "|:---:| --- |",
                    "|  X  |     |"
            );
            assertEquals(expected, table.serialize());
        }

        @Test
        void enforcesRowLimitAndValidatesMinimumLimit() {
            Table table = new Table.Builder()
                    .withRowLimit(2)
                    .addRow("Col1", "Col2")
                    .addRow("r1c1", "r1c2")
                    .addRow("r2c1", "r2c2")
                    .build();

            String expected = String.join("\n",
                    "| Col1 | Col2 |",
                    "| ---- | ---- |",
                    "| r1c1 | r1c2 |"
            );
            assertEquals(expected, table.serialize());

            assertThrows(IllegalArgumentException.class, () ->
                    new Table.Builder().withRowLimit(0));
        }

        @Test
        void emptyTableSerializesToEmptyString() {
            assertEquals("", new Table.Builder().build().serialize());
        }

        @Test
        void standaloneRowSerializesCells() {
            Table.Row row = new Table.Row(List.of(new Text("A"), new Text.Bold("B")));
            assertEquals("| A | **B** |", row.serialize());
        }
    }

    @Nested
    @DisplayName("MarkdownDocument")
    class DocumentTests {

        @Test
        void joinsElementsWithBlankLine() {
            MarkdownDocument doc = new MarkdownDocument.Builder()
                    .add(new Heading(1, "Report"))
                    .add(new Text("Summary"))
                    .build();

            assertEquals("# Report\n\nSummary", doc.serialize());
        }

        @Test
        void rejectsNullElement() {
            assertThrows(NullPointerException.class, () ->
                    new MarkdownDocument.Builder().add(null));
        }
    }

    @Nested
    @DisplayName("Контракт equals() и hashCode()")
    class EqualsAndHashCodeTests {

        @Test
        void textSubclassesWithSameValueAreNotEqual() {
            Element plain = new Text("hello");
            Element bold1 = new Text.Bold("hello");
            Element bold2 = new Text.Bold("hello");
            Element italic = new Text.Italic("hello");
            Element strike = new Text.StrikeThrough("hello");
            Element code = new Text.InlineCode("hello");

            assertEquals(bold1, bold2);
            assertEquals(bold1.hashCode(), bold2.hashCode());

            assertNotEquals(plain, bold1);
            assertNotEquals(bold1, italic);
            assertNotEquals(italic, strike);
            assertNotEquals(strike, code);
            assertNotEquals(bold1, null);
            assertNotEquals(bold1, "**hello**");
        }

        @Test
        void imageAndLinkWithIdenticalFieldsAreNotEqual() {
            Link link = new Link("alt", "https://example.com/a.png", "title");
            Image image = new Image("alt", "https://example.com/a.png", "title");

            assertNotEquals(link, image);
            assertNotEquals(image, link);
        }

        @Test
        void structuralElementsCompareAllFields() {
            Heading h1 = new Heading(1, "A");
            Heading h1Copy = new Heading.Builder().withLevel(1).withContent("A").build();
            Heading h2 = new Heading(2, "A");
            assertEquals(h1, h1Copy);
            assertEquals(h1.hashCode(), h1Copy.hashCode());
            assertNotEquals(h1, h2);

            UnorderedList ul1 = new UnorderedList.Builder().withMarker('-').addItem("x").build();
            UnorderedList ul2 = new UnorderedList.Builder().withMarker('*').addItem("x").build();
            assertNotEquals(ul1, ul2);

            OrderedList ol1 = new OrderedList.Builder().withStartIndex(1).addItem("x").build();
            OrderedList ol2 = new OrderedList.Builder().withStartIndex(2).addItem("x").build();
            assertNotEquals(ol1, ol2);

            TaskList tl1 = new TaskList.Builder().addTodo("task").build();
            TaskList tl2 = new TaskList.Builder().addDone("task").build();
            assertNotEquals(tl1, tl2);

            Table t1 = new Table.Builder()
                    .withAlignments(Table.ALIGN_LEFT)
                    .addRow("H")
                    .addRow("V")
                    .build();
            Table t1Copy = new Table.Builder()
                    .withAlignments(Table.ALIGN_LEFT)
                    .addRow("H")
                    .addRow("V")
                    .build();
            Table t2 = new Table.Builder()
                    .withAlignments(Table.ALIGN_RIGHT)
                    .addRow("H")
                    .addRow("V")
                    .build();
            assertEquals(t1, t1Copy);
            assertEquals(t1.hashCode(), t1Copy.hashCode());
            assertNotEquals(t1, t2);
        }
    }
}
