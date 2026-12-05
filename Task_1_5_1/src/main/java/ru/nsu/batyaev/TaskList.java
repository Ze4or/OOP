package ru.nsu.batyaev;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TaskList extends Element {

    private final List<TaskItem> tasks;

    public TaskList(List<TaskItem> tasks) {
        this.tasks = List.copyOf(tasks);
    }

    @Override
    public String serialize() {
        return tasks.stream()
                .map(TaskItem::serialize)
                .collect(Collectors.joining("\n"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskList taskList = (TaskList) o;
        return Objects.equals(tasks, taskList.tasks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tasks);
    }

    public static class TaskItem extends Element {
        private final Element description;
        private final boolean completed;

        public TaskItem(Object description, boolean completed) {
            this.description = toElement(description);
            this.completed = completed;
        }

        @Override
        public String serialize() {
            return "- [" + (completed ? "x" : " ") + "] " + description.serialize();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TaskItem taskItem = (TaskItem) o;
            return completed == taskItem.completed
                    && Objects.equals(description, taskItem.description);
        }

        @Override
        public int hashCode() {
            return Objects.hash(description, completed);
        }
    }

    public static class Builder {
        private final List<TaskItem> tasks = new ArrayList<>();

        public Builder addTask(Object description, boolean completed) {
            tasks.add(new TaskItem(description, completed));
            return this;
        }

        public Builder addTodo(Object description) {
            return addTask(description, false);
        }

        public Builder addDone(Object description) {
            return addTask(description, true);
        }

        public TaskList build() {
            return new TaskList(tasks);
        }
    }
}
