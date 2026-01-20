package planner;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;


public class CalendarView extends VBox {

    private YearMonth currentYearMonth;
    private final GridPane calendarGrid;
    private final Label monthYearLabel;
    private final Label todayLabel;
    private final Map<LocalDate, Task> taskMap = new HashMap<>();

    enum TaskPriority { LOW, MEDIUM, HIGH }

    private static class Task {
        String name;
        TaskPriority priority;

        Task(String name, TaskPriority priority) {
            this.name = name;
            this.priority = priority;
        }
    }

    public CalendarView() {
        currentYearMonth = YearMonth.now();

        Button prevButton = new Button("<");
        Button nextButton = new Button(">");
        monthYearLabel = new Label();
        monthYearLabel.setFont(Font.font(20));

        HBox header = new HBox(10, prevButton, monthYearLabel, nextButton);
        header.setAlignment(Pos.CENTER);

        calendarGrid = new GridPane();
        calendarGrid.setGridLinesVisible(true);
        calendarGrid.setHgap(10);
        calendarGrid.setVgap(10);
        calendarGrid.setAlignment(Pos.CENTER);

        todayLabel = new Label("Today: " + LocalDate.now());
        todayLabel.setFont(Font.font(14));

        // Buttons -> most important features
        Button addTaskBtn = new Button("Add Task");
        Button removeTaskBtn = new Button("Remove Task");
        Button viewTaskBtn = new Button("View Task");
        Button changePriorityBtn = new Button("Change Priority Lvl");

        HBox actions = new HBox(10, addTaskBtn, removeTaskBtn, viewTaskBtn, changePriorityBtn);
        actions.setAlignment(Pos.CENTER);

        //  logic for buttons
        addTaskBtn.setOnAction(e -> openTaskDialog("Add"));
        removeTaskBtn.setOnAction(e -> openTaskDialog("Remove"));
        viewTaskBtn.setOnAction(e -> openTaskDialog("View"));
        changePriorityBtn.setOnAction(e -> openTaskDialog("Change"));

        prevButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            updateCalendar();
        });

        nextButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            updateCalendar();
        });

        getChildren().addAll(header, calendarGrid, todayLabel, actions);
        setSpacing(18);
        setAlignment(Pos.CENTER);
        //beige background and pink for tabs and ui messages
        setStyle("-fx-background-color: #f5f5dc;");
        addTaskBtn.setStyle("-fx-background-color: #FFC0CB;");
        removeTaskBtn.setStyle("-fx-background-color: #FFC0CB");
        viewTaskBtn.setStyle("-fx-background-color: #FFC0CB;");
        changePriorityBtn.setStyle("-fx-background-color: #FFC0CB;");
        updateCalendar();
    }

    //makes the calendar in a particular format in which user needs to follow
    private void updateCalendar() {
        calendarGrid.getChildren().clear();
        monthYearLabel.setText(currentYearMonth.getMonth() + " " + currentYearMonth.getYear());

        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();
        int daysInMonth = currentYearMonth.lengthOfMonth();

        //days of the week at the top of the calendar
        String[] headers = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label lbl = new Label(headers[i]);
            lbl.setFont(Font.font(14));
            calendarGrid.add(lbl, i, 0);
        }

        int day = 1;
        for (int row = 1; day <= daysInMonth; row++) {
            for (int col = 0; col < 7; col++) {
                if (row == 1 && col < (dayOfWeek % 7)) continue;
                if (day > daysInMonth) break;

                LocalDate date = currentYearMonth.atDay(day);
                VBox dayCell = new VBox();
                dayCell.setAlignment(Pos.TOP_CENTER);
                dayCell.setPrefSize(60, 60);

                Label dayNum = new Label(String.valueOf(day));
                dayCell.getChildren().add(dayNum);

                if (taskMap.containsKey(date)) {
                    Task task = taskMap.get(date);
                    Label star = new Label("★");
                    switch (task.priority) {
                        case HIGH: star.setTextFill(Color.RED); break;
                        case MEDIUM: star.setTextFill(Color.GOLDENROD); break;
                        case LOW: star.setTextFill(Color.GREEN); break;
                    }
                    star.setStyle("-fx-font-size: 24px;");
                    dayCell.getChildren().add(star);

                    Label taskLabel = new Label(task.name);
                    taskLabel.setFont(Font.font(10));
                    dayCell.getChildren().add(taskLabel);
                }

                calendarGrid.add(dayCell, col, row);
                day++;
            }
        }
    }

    private void openTaskDialog(String action) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(action + " Task");
        dialog.setHeaderText(action + " task for which day? (ex., 2025-04-22)");
        styleDialog(dialog);

        dialog.showAndWait().ifPresent(dateStr -> {
            try {
                LocalDate date = LocalDate.parse(dateStr);

                switch (action) {
                    case "Add":
                        TextInputDialog nameDialog = new TextInputDialog();
                        nameDialog.setTitle("Task Name");
                        nameDialog.setHeaderText("Task name for " + date);
                        styleDialog(nameDialog);

                        nameDialog.showAndWait().ifPresent(taskName -> {
                            ChoiceDialog<TaskPriority> choice = new ChoiceDialog<>(TaskPriority.LOW, TaskPriority.values());
                            choice.setTitle("Set Priority Lvl");
                            choice.setHeaderText("Choose priority lvl for task: " + taskName);
                            styleDialog(choice);

                            choice.showAndWait().ifPresent(priority -> {
                                taskMap.put(date, new Task(taskName, priority));
                                updateCalendar();
                            });
                        });
                        break;

                    case "Remove":
                        if (taskMap.containsKey(date)) {
                            taskMap.remove(date);
                            updateCalendar();
                        }
                        break;

                    case "Change":
                        if (!taskMap.containsKey(date)) return;
                        ChoiceDialog<TaskPriority> edit = new ChoiceDialog<>(taskMap.get(date).priority, TaskPriority.values());
                        edit.setTitle("Change Priority Lvl");
                        edit.setHeaderText("Change priority level for " + taskMap.get(date).name + " on " + date);
                        styleDialog(edit);

                        edit.showAndWait().ifPresent(newPriority -> {
                            taskMap.get(date).priority = newPriority;
                            updateCalendar();
                        });
                        break;

                    case "View":
                        Alert info = new Alert(Alert.AlertType.INFORMATION);
                        info.setTitle("View Task");
                        styleDialog(info);

                        if (taskMap.containsKey(date)) {
                            Task t = taskMap.get(date);
                            info.setHeaderText("Task: " + t.name + "\nPriority: " + t.priority);
                        } else {
                            info.setHeaderText("Task not found.");
                        }
                        info.show();
                        break;
                }
            } catch (Exception e) {
                Alert error = new Alert(Alert.AlertType.ERROR, "Invalid date format. EX: 2025-04-22");
                styleDialog(error);
                error.show();
            }
        });
    }

    private void styleDialog(Dialog<?> dialog) {
        DialogPane pane = dialog.getDialogPane();
        pane.setStyle("-fx-background-color: #FFC0CB; -fx-font-size: 14px;");
        if (pane.lookup(".header-panel") != null)
            pane.lookup(".header-panel").setStyle("-fx-background-color: #FFC0CB;");
        if (pane.lookup(".content.label") != null)
            pane.lookup(".content.label").setStyle("-fx-background-color: #FFC0CB;");
    }
}
