module planner {
    requires transitive javafx.controls;
    requires javafx.fxml;

    opens planner to javafx.fxml;
    exports planner;
}
