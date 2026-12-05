import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application
{
    private Service service;
    private Stage stage;
    private BorderPane root;
    private VBox sidebar;
    private VBox semesterNavigation;
    private Semester selectedSemester;
    private Course selectedCourse;
    private TextField courseSearchField;
    private ToggleGroup courseFilterGroup;
    private FlowPane courseGrid;
    private Label courseCountLabel;

    @Override
    public void start(Stage primaryStage)
    {
        stage = primaryStage;
        try
        {
            service = new Service();
        }
        catch (SQLException exception)
        {
            showError("Could not open the grade portal database.", exception);
            return;
        }

        root = new BorderPane();
        root.getStyleClass().add("app-shell");
        sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(256);
        root.setLeft(sidebar);

        Scene scene = new Scene(root, 1280, 820);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("Grade Portal");
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.setScene(scene);

        if (!service.getSemesters().isEmpty())
        {
            selectedSemester = service.getSemesters().get(0);
        }
        showDashboard();
        stage.show();
    }

    private void refreshSidebar()
    {
        sidebar.getChildren().clear();

        HBox brand = new HBox(12);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("brand");
        Label brandMark = new Label("G");
        brandMark.getStyleClass().add("brand-mark");
        VBox brandText = new VBox(1, label("GRADE", "brand-title"), label("STUDENT PORTAL", "brand-caption"));
        brand.getChildren().addAll(brandMark, brandText);

        Button overviewButton = new Button("Overview");
        overviewButton.getStyleClass().add("nav-item");

        overviewButton.setMaxWidth(Double.MAX_VALUE);
        overviewButton.setOnAction(event -> showDashboard());

        Label semesterHeading = label("YOUR SEMESTERS", "sidebar-heading");
        semesterNavigation = new VBox(5);
        for (Semester semester : service.getSemesters())
        {
            HBox row = new HBox(4);
            row.setAlignment(Pos.CENTER_LEFT);
            Button semesterButton = new Button(semester.getName());
            semesterButton.getStyleClass().add("nav-item");
            if (selectedSemester != null && selectedSemester.getID() == semester.getID())
            {
                semesterButton.getStyleClass().add("nav-item-active");
            }
            semesterButton.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(semesterButton, Priority.ALWAYS);
            semesterButton.setOnAction(event ->
            {
                selectedSemester = semester;
                selectedCourse = null;
                showDashboard();
            });

            MenuButton options = new MenuButton("...");
            options.getStyleClass().add("nav-options");
            MenuItem rename = new MenuItem("Rename");
            rename.setOnAction(event -> renameSemester(semester));
            MenuItem delete = new MenuItem("Delete");
            delete.setOnAction(event -> deleteSemester(semester));
            options.getItems().addAll(rename, delete);
            row.getChildren().addAll(semesterButton, options);
            semesterNavigation.getChildren().add(row);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button addSemesterButton = new Button("+  Add semester");
        addSemesterButton.getStyleClass().add("sidebar-add");
        addSemesterButton.setMaxWidth(Double.MAX_VALUE);
        addSemesterButton.setOnAction(event -> createSemester());

        Label footer = label("Grades, organized.", "sidebar-footer");
        sidebar.getChildren().addAll(
                brand,
                new Separator(),
                overviewButton,
                semesterHeading,
                semesterNavigation,
                spacer,
                addSemesterButton,
                footer);
    }

    private void showDashboard()
    {
        selectedCourse = null;
        refreshSidebar();

        VBox page = new VBox(24);
        page.setPadding(new Insets(34, 42, 44, 42));
        page.getStyleClass().add("page");

        String semesterName = selectedSemester == null ? "Start with a semester" : selectedSemester.getName();
        HBox heading = pageHeading(
                "Your gradebook",
                selectedSemester == null
                        ? "Create a semester to start organizing your courses and grades."
                        : semesterName + "  /  Track your courses and academic progress.");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (selectedSemester != null)
        {
            Button addCourseButton = new Button("+  Add course");
            addCourseButton.getStyleClass().add("button-primary");
            addCourseButton.setOnAction(event -> createCourse());
            actions.getChildren().add(addCourseButton);
        }
        heading.getChildren().add(actions);
        page.getChildren().add(heading);

        if (selectedSemester == null)
        {
            page.getChildren().add(emptyState(
                    "Your first semester starts here",
                    "Create a semester, then add courses, grade categories, and assignments.",
                    "Create semester",
                    this::createSemester));
            showPage(scrollable(page));
            return;
        }

        page.getChildren().add(semesterHero());
        page.getChildren().add(summaryCards());
        page.getChildren().add(courseBrowser());
        showPage(scrollable(page));
    }

    private HBox semesterHero()
    {
        HBox hero = new HBox(28);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.getStyleClass().add("semester-hero");

        VBox copy = new VBox(10);
        copy.getChildren().addAll(
                label("SEMESTER SNAPSHOT", "hero-eyebrow"),
                label(selectedSemester.getName(), "hero-semester"),
                label("Academic performance", "hero-title"),
                label("Your semester, courses, and progress all in one place.", "hero-description"));
        HBox.setHgrow(copy, Priority.ALWAYS);

        HBox gpaPanel = new HBox(16);
        gpaPanel.setAlignment(Pos.CENTER_LEFT);
        gpaPanel.getStyleClass().add("hero-gpa-panel");
        VBox gpaText = new VBox(5,
                label("CURRENT GPA", "hero-gpa-label"),
                label("Out of 4.0", "hero-gpa-detail"));
        gpaPanel.getChildren().addAll(gpaRing(), gpaText);
        hero.getChildren().addAll(copy, gpaPanel);
        return hero;
    }

    private StackPane gpaRing()
    {
        boolean hasGrades = selectedSemester.getCourses().stream().anyMatch(Course::hasGrade);
        double gpa = 0;
        if (hasGrades)
        {
            try
            {
                gpa = selectedSemester.calculateGPA();
            }
            catch (IllegalStateException exception)
            {
                hasGrades = false;
            }
        }

        Circle track = new Circle(43);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web("#38383e"));
        track.setStrokeWidth(8);

        Arc progress = new Arc(0, 0, 43, 43, 90, -360 * Math.max(0, Math.min(gpa / 4.0, 1)));
        progress.setType(ArcType.OPEN);
        progress.setFill(Color.TRANSPARENT);
        progress.setStroke(Color.web("#e33b49"));
        progress.setStrokeWidth(8);
        progress.setStrokeLineCap(StrokeLineCap.ROUND);
        progress.setMouseTransparent(true);

        Label value = label(hasGrades ? String.format(Locale.US, "%.2f", gpa) : "--", "gpa-ring-value");
        Label scale = label("GPA", "gpa-ring-caption");
        VBox center = new VBox(0, value, scale);
        center.setAlignment(Pos.CENTER);
        StackPane ring = new StackPane(track, progress, center);
        ring.setMinSize(104, 104);
        ring.setPrefSize(104, 104);
        ring.setMaxSize(104, 104);
        return ring;
    }

    private HBox summaryCards()
    {
        HBox cards = new HBox(14);
        cards.getChildren().addAll(
                metricCard("CUMULATIVE GPA", cumulativeGpaText(), "Across all semesters", "metric-accent"),
                metricCard("COURSES", String.valueOf(selectedSemester.getCourses().size()), "In this semester", "metric-blue"),
                metricCard("GRADED CREDITS", formatCredits(selectedSemester.getTotalGradedCredits()), "Credits with grades", "metric-green"),
                metricCard("ASSESSMENTS", String.valueOf(assignmentCount(selectedSemester)), "Across all courses", "metric-violet"));
        return cards;
    }

    private String cumulativeGpaText()
    {
        try { return String.format(Locale.US, "%.2f", service.calcCumulativeGPA()); }
        catch (IllegalStateException e) { return "--"; }
    }

    private int assignmentCount(Semester semester)
    {
        return semester.getCourses().stream()
                .flatMap(course -> course.getGradingCategories().stream())
                .mapToInt(category -> category.getAssignments().size())
                .sum();
    }

    private VBox courseBrowser()
    {
        VBox browser = new VBox(16);
        HBox heading = new HBox(12);
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox headingText = new VBox(4,
                label("Explore your courses", "section-title"),
                label("Open a course to manage categories, assignments, or test a future score.", "muted-text"));
        HBox.setHgrow(headingText, Priority.ALWAYS);
        courseCountLabel = label("", "course-count");
        heading.getChildren().addAll(headingText, courseCountLabel);

        courseSearchField = new TextField();
        courseSearchField.setPromptText("Search courses");
        courseSearchField.getStyleClass().add("course-search");
        courseSearchField.setPrefWidth(270);
        courseSearchField.textProperty().addListener((observable, oldValue, newValue) -> refreshCourseGrid());

        courseFilterGroup = new ToggleGroup();
        HBox filters = new HBox(7);
        filters.getStyleClass().add("filter-bar");
        filters.getChildren().addAll(
                filterButton("All courses", courseFilterGroup, true),
                filterButton("Graded", courseFilterGroup, false),
                filterButton("Not graded", courseFilterGroup, false));
        courseFilterGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> refreshCourseGrid());

        HBox toolbar = new HBox(14, courseSearchField, filters);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(courseSearchField, Priority.ALWAYS);

        courseGrid = new FlowPane();
        courseGrid.setHgap(16);
        courseGrid.setVgap(16);
        courseGrid.setPrefWrapLength(860);
        courseGrid.setMaxWidth(Double.MAX_VALUE);
        browser.getChildren().addAll(heading, toolbar, courseGrid);
        refreshCourseGrid();
        return browser;
    }

    private ToggleButton filterButton(String text, ToggleGroup group, boolean selected)
    {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.setSelected(selected);
        button.getStyleClass().add("filter-chip");
        return button;
    }

    private void refreshCourseGrid()
    {
        if (courseGrid == null || selectedSemester == null)
        {
            return;
        }

        courseGrid.getChildren().clear();
        String query = courseSearchField.getText().trim().toLowerCase(Locale.ROOT);
        ToggleButton selectedFilter = (ToggleButton) courseFilterGroup.getSelectedToggle();
        String filter = selectedFilter == null ? "All courses" : selectedFilter.getText();
        var matches = selectedSemester.getCourses().stream()
                .filter(course -> course.getName().toLowerCase(Locale.ROOT).contains(query))
                .filter(course -> "All courses".equals(filter)
                        || ("Graded".equals(filter) && course.hasGrade())
                        || ("Not graded".equals(filter) && !course.hasGrade()))
                .toList();

        int total = selectedSemester.getCourses().size();
        courseCountLabel.setText(matches.size() + " of " + total);
        if (matches.isEmpty())
        {
            if (total == 0)
            {
                courseGrid.getChildren().add(emptyState(
                        "Your course space is ready",
                        "Add your first course, then build out its grading categories.",
                        "Add your first course",
                        this::createCourse));
            }
            else
            {
                courseGrid.getChildren().add(emptyState(
                        "No courses match",
                        "Try another search or clear the current filters.",
                        "Clear filters",
                        () ->
                        {
                            courseSearchField.clear();
                            courseFilterGroup.selectToggle(courseFilterGroup.getToggles().get(0));
                        }));
            }
            return;
        }

        for (Course course : matches)
        {
            courseGrid.getChildren().add(courseCard(course));
        }
    }

    private Button courseCard(Course course)
    {
        VBox content = new VBox(14);
        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        Label monogram = label(course.getName().substring(0, 1).toUpperCase(Locale.ROOT), "course-monogram");
        Label courseName = label(course.getName(), "course-title");
        courseName.setTextOverrun(OverrunStyle.ELLIPSIS);
        courseName.setMaxWidth(Double.MAX_VALUE);
        VBox nameBlock = new VBox(4,
                courseName,
                label(formatCredits(course.getCredit()) + " credits", "muted-text"));
        HBox.setHgrow(nameBlock, Priority.ALWAYS);
        Label courseGrade = label(course.hasGrade() ? grade(course.calculateGrade()) : "Not graded", "course-grade");
        VBox gradeBlock = new VBox(3, label("CURRENT", "course-grade-caption"), courseGrade);
        gradeBlock.setAlignment(Pos.CENTER_RIGHT);
        top.getChildren().addAll(monogram, nameBlock, gradeBlock);

        ProgressBar progress = new ProgressBar(course.hasGrade() ? Math.min(1, course.calculateGrade() / 100) : 0);
        progress.getStyleClass().add("grade-progress");
        progress.setMaxWidth(Double.MAX_VALUE);
        int assignments = course.getGradingCategories().stream()
                .mapToInt(category -> category.getAssignments().size())
                .sum();
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        Label details = label(
                course.getGradingCategories().size() + " categories  ·  " + assignments + " assessments",
                "muted-text");
        Label open = label("Open course  →", "course-link");
        HBox.setHgrow(details, Priority.ALWAYS);
        footer.getChildren().addAll(details, open);
        content.getChildren().addAll(top, progress, footer);

        Button card = new Button();
        card.setGraphic(content);
        card.getStyleClass().add("course-card");
        card.setPrefWidth(430);
        card.setMinWidth(400);
        card.setPrefHeight(160);
        card.setAccessibleText("Open " + course.getName() + " gradebook");
        card.setOnAction(event ->
        {
            selectedCourse = course;
            showCourseDetails();
        });
        return card;
    }

    private void showCourseDetails()
    {
        if (selectedCourse == null || selectedSemester == null)
        {
            showDashboard();
            return;
        }

        refreshSidebar();
        VBox page = new VBox(22);
        page.setPadding(new Insets(36, 44, 44, 44));
        page.getStyleClass().add("page");

        HBox heading = pageHeading(selectedCourse.getName(), selectedSemester.getName() + "  /  Course gradebook");
        HBox actions = new HBox(9);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button back = new Button("←  Courses");
        back.getStyleClass().add("button-muted");
        back.setOnAction(event -> showDashboard());
        Button edit = new Button("Edit course");
        edit.getStyleClass().add("button-muted");
        edit.setOnAction(event -> editCourse());
        Button delete = new Button("Delete");
        delete.getStyleClass().add("button-danger-quiet");
        delete.setOnAction(event -> deleteCourse());
        actions.getChildren().addAll(back, edit, delete);
        heading.getChildren().add(actions);

        HBox courseMetrics = new HBox(14,
                metricCard("CURRENT GRADE", selectedCourse.hasGrade() ? grade(selectedCourse.calculateGrade()) : "--", "Weighted category average", "metric-accent"),
                metricCard("GRADE POINTS", selectedCourse.hasGrade() ? String.format(Locale.US, "%.2f", selectedCourse.getGPA()) : "--", "4.0 scale", ""),
                metricCard("CREDITS", formatCredits(selectedCourse.getCredit()), "Course value", ""));

        page.getChildren().addAll(heading, courseMetrics);
        HBox body = new HBox(18);
        VBox categoryColumn = new VBox(13);
        HBox categoryHeading = sectionHeading("Grade categories", selectedCourse.getGradingCategories().size() + " categories");
        Button addCategory = new Button("+  Add category");
        addCategory.getStyleClass().add("button-primary");
        addCategory.setOnAction(event -> createCategory());
        categoryHeading.getChildren().add(addCategory);
        categoryColumn.getChildren().add(categoryHeading);

        if (selectedCourse.getGradingCategories().isEmpty())
        {
            categoryColumn.getChildren().add(emptyState(
                    "No categories yet",
                    "Add categories such as exams, homework, or projects and set their weights.",
                    "Add a category",
                    this::createCategory));
        }
        else
        {
            for (GradingCategory category : selectedCourse.getGradingCategories())
            {
                categoryColumn.getChildren().add(categoryCard(category));
            }
        }

        VBox calculator = gradeCalculator();
        calculator.setPrefWidth(300);
        calculator.setMinWidth(260);
        HBox.setHgrow(categoryColumn, Priority.ALWAYS);
        body.getChildren().addAll(categoryColumn, calculator);
        page.getChildren().add(body);
        showPage(scrollable(page));
    }

    private VBox categoryCard(GradingCategory category)
    {
        VBox card = new VBox(12);
        card.getStyleClass().add("panel");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox title = new VBox(4,
                label(category.getName(), "category-title"),
                label(String.format(Locale.US, "%.1f%% of course grade", category.getWeight()), "muted-text"));
        HBox.setHgrow(title, Priority.ALWAYS);

        String average = category.hasAssignments() ? grade(category.calculateAverage()) : "--";
        Label averageLabel = label(average, "category-average");
        MenuButton options = new MenuButton("...");
        options.getStyleClass().add("nav-options");
        MenuItem edit = new MenuItem("Edit category");
        edit.setOnAction(event -> editCategory(category));
        MenuItem delete = new MenuItem("Delete category");
        delete.setOnAction(event -> deleteCategory(category));
        options.getItems().addAll(edit, delete);
        header.getChildren().addAll(title, averageLabel, options);
        card.getChildren().add(header);

        if (category.hasAssignments())
        {
            ProgressBar progress = new ProgressBar(Math.min(1, category.calculateAverage() / 100));
            progress.getStyleClass().add("grade-progress");
            progress.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().add(progress);
        }

        for (Assignment assignment : category.getAssignments())
        {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            VBox assignmentInfo = new VBox(3,
                    label(assignment.getName(), "assignment-title"),
                    label(String.format(Locale.US, "%.1f / %.1f points",
                            assignment.getPointsEarned(), assignment.getPointsPossible()), "muted-text"));
            HBox.setHgrow(assignmentInfo, Priority.ALWAYS);
            Label assignmentGrade = label(grade(assignment.getGrade()), "assignment-grade");
            MenuButton assignmentOptions = new MenuButton("...");
            assignmentOptions.getStyleClass().add("nav-options");
            MenuItem editAssignment = new MenuItem("Edit assignment");
            editAssignment.setOnAction(event -> editAssignment(category, assignment));
            MenuItem deleteAssignment = new MenuItem("Delete assignment");
            deleteAssignment.setOnAction(event -> deleteAssignment(category, assignment));
            assignmentOptions.getItems().addAll(editAssignment, deleteAssignment);
            row.getChildren().addAll(assignmentInfo, assignmentGrade, assignmentOptions);
            row.getStyleClass().add("assignment-row");
            card.getChildren().add(row);
        }

        Button addAssignment = new Button("+  Add assignment");
        addAssignment.getStyleClass().add("button-text");
        addAssignment.setOnAction(event -> createAssignment(category));
        card.getChildren().add(addAssignment);
        return card;
    }

    private VBox gradeCalculator()
    {
        VBox card = new VBox(14);
        card.getStyleClass().add("panel");
        card.getChildren().addAll(
                label("Try a grade", "panel-title"),
                label("See how a future score could affect your course average.", "muted-text"));

        ComboBox<GradingCategory> categoryChoice = new ComboBox<>(
                FXCollections.observableArrayList(selectedCourse.getGradingCategories()));
        categoryChoice.setMaxWidth(Double.MAX_VALUE);
        categoryChoice.setPromptText("Choose a category");
        categoryChoice.setCellFactory(list -> new javafx.scene.control.ListCell<>()
        {
            @Override
            protected void updateItem(GradingCategory category, boolean empty)
            {
                super.updateItem(category, empty);
                setText(empty || category == null ? null : category.getName());
            }
        });
        categoryChoice.setButtonCell(new javafx.scene.control.ListCell<>()
        {
            @Override
            protected void updateItem(GradingCategory category, boolean empty)
            {
                super.updateItem(category, empty);
                setText(empty || category == null ? null : category.getName());
            }
        });

        ComboBox<String> mode = new ComboBox<>(FXCollections.observableArrayList("New assignment", "Replace existing"));
        mode.setValue("New assignment");
        mode.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Assignment> assignmentChoice = new ComboBox<>();
        assignmentChoice.setMaxWidth(Double.MAX_VALUE);
        assignmentChoice.setPromptText("Choose assignment");
        assignmentChoice.setConverter(new javafx.util.StringConverter<Assignment>() {
            public String toString(Assignment a) { return a == null ? "" : a.getName(); }
            public Assignment fromString(String value) { return null; }
        });
        assignmentChoice.visibleProperty().bind(mode.valueProperty().isEqualTo("Replace existing"));
        assignmentChoice.managedProperty().bind(assignmentChoice.visibleProperty());
        categoryChoice.valueProperty().addListener((obs, old, category) -> {
            assignmentChoice.getSelectionModel().clearSelection();
            assignmentChoice.getItems().clear();
            if (category != null) assignmentChoice.getItems().addAll(category.getAssignments());
        });
        TextField earned = new TextField();
        earned.setPromptText("Points earned");
        TextField possible = new TextField();
        possible.setPromptText("Points possible");
        Label result = label("--", "calculator-result");
        result.setWrapText(true);
        Label delta = label("No saved grades will change.", "muted-text");
        delta.setWrapText(true);
        assignmentChoice.valueProperty().addListener((obs, old, a) -> {
            if (a != null) { earned.setText(formatNumber(a.getPointsEarned())); possible.setText(formatNumber(a.getPointsPossible())); }
        });
        Button calculate = new Button("Calculate projection");
        calculate.getStyleClass().add("button-primary");
        calculate.setMaxWidth(Double.MAX_VALUE);
        calculate.setOnAction(event -> runAction(() ->
        {
            GradingCategory category = categoryChoice.getValue();
            if (category == null)
            {
                throw new IllegalArgumentException("Choose a category first.");
            }
            double pointsEarned = Double.parseDouble(earned.getText().trim());
            double pointsPossible = Double.parseDouble(possible.getText().trim());
            double projected;
            if ("Replace existing".equals(mode.getValue())) {
                Assignment assignment = assignmentChoice.getValue();
                if (assignment == null) throw new IllegalArgumentException("Choose an assignment first.");
                projected = service.hypotheticalGrade(selectedSemester.getID(), selectedCourse.getID(), category.getID(), assignment.getID(), pointsEarned, pointsPossible);
            } else {
                projected = service.hypotheticalGrade(selectedSemester.getID(), selectedCourse.getID(), category.getID(), pointsEarned, pointsPossible);
            }
            result.setText(grade(projected));
            delta.setText(selectedCourse.hasGrade() ? String.format(Locale.US, "%+.1f percentage points • not saved", projected - selectedCourse.calculateGrade()) : "Projection only • not saved");
        }));

        card.getChildren().addAll(mode, categoryChoice, assignmentChoice, earned, possible, calculate, label("PROJECTED GRADE", "metric-label"), result, delta);
        Runnable reset = () -> { result.setText("--"); delta.setText("No saved grades will change."); };
        mode.valueProperty().addListener((o,a,b) -> reset.run());
        categoryChoice.valueProperty().addListener((o,a,b) -> reset.run());
        assignmentChoice.valueProperty().addListener((o,a,b) -> reset.run());
        earned.textProperty().addListener((o,a,b) -> reset.run());
        possible.textProperty().addListener((o,a,b) -> reset.run());
        if (selectedCourse.getGradingCategories().isEmpty())
        {
            categoryChoice.setDisable(true);
            earned.setDisable(true);
            possible.setDisable(true);
            calculate.setDisable(true);
        }
        return card;
    }

    private HBox pageHeading(String title, String subtitle)
    {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox text = new VBox(
                6,
                label("GRADE PORTAL", "page-eyebrow"),
                label(title, "page-title"),
                label(subtitle, "page-subtitle"));
        HBox.setHgrow(text, Priority.ALWAYS);
        row.getChildren().add(text);
        return row;
    }

    private HBox sectionHeading(String title, String detail)
    {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label heading = label(title, "section-title");
        HBox.setHgrow(heading, Priority.ALWAYS);
        row.getChildren().addAll(heading, label(detail, "muted-text"));
        return row;
    }

    private VBox metricCard(String title, String value, String detail, String extraClass)
    {
        VBox card = new VBox(9);
        card.getStyleClass().add("metric-card");
        if (!extraClass.isBlank())
        {
            card.getStyleClass().add(extraClass);
        }
        card.getChildren().addAll(
                label(title, "metric-label"),
                label(value, "metric-value"),
                label(detail, "muted-text"));
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox emptyState(String title, String description, String actionText, Runnable action)
    {
        VBox state = new VBox(10);
        state.getStyleClass().add("empty-state");
        state.setAlignment(Pos.CENTER_LEFT);
        state.getChildren().addAll(
                label(title, "panel-title"),
                label(description, "muted-text"));
        Button button = new Button(actionText);
        button.getStyleClass().add("button-primary");
        button.setOnAction(event -> action.run());
        state.getChildren().add(button);
        return state;
    }

    private ScrollPane scrollable(Node content)
    {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("main-scroll");
        return scroll;
    }

    private void showPage(Node page)
    {
        root.setCenter(page);
        if (!stage.isShowing())
        {
            return;
        }

        page.setOpacity(0);
        page.setTranslateY(8);
        FadeTransition fade = new FadeTransition(Duration.millis(190), page);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(190), page);
        slide.setFromY(8);
        slide.setToY(0);
        new ParallelTransition(fade, slide).play();
    }

    private Label label(String text, String styleClass)
    {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        if (styleClass.equals("muted-text") || styleClass.equals("page-subtitle")) label.setWrapText(true);
        return label;
    }

    private void createSemester()
    {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create semester");
        dialog.setHeaderText("Add a semester to your gradebook");
        dialog.setContentText("Semester name:");
        styleDialog(dialog);
        dialog.showAndWait().ifPresent(name -> runAction(() ->
        {
            selectedSemester = service.createSemester(name);
            selectedCourse = null;
            showDashboard();
        }));
    }

    private void renameSemester(Semester semester)
    {
        TextInputDialog dialog = new TextInputDialog(semester.getName());
        dialog.setTitle("Rename semester");
        dialog.setHeaderText("Update your semester name");
        dialog.setContentText("Semester name:");
        styleDialog(dialog);
        dialog.showAndWait().ifPresent(name -> runAction(() ->
        {
            service.updateSemester(semester.getID(), name);
            showDashboard();
        }));
    }

    private void deleteSemester(Semester semester)
    {
        if (!confirm("Delete semester", "Delete \"" + semester.getName() + "\" and all of its courses?"))
        {
            return;
        }
        runAction(() ->
        {
            service.deleteSemester(semester.getID());
            if (selectedSemester != null && selectedSemester.getID() == semester.getID())
            {
                selectedSemester = service.getSemesters().stream().findFirst().orElse(null);
                selectedCourse = null;
            }
            showDashboard();
        });
    }

    private void createCourse()
    {
        TextField name = new TextField();
        name.setPromptText("e.g. Introduction to Biology");
        TextField credits = new TextField();
        credits.setPromptText("e.g. 3");
        GridPane fields = formGrid(new String[]{"Course name", "Credits"}, name, credits);
        showForm("Add course", fields).ifPresent(button -> runAction(() ->
        {
            service.createCourse(selectedSemester.getID(), name.getText().trim(), parseNumber(credits, "Credits"));
            showDashboard();
        }));
    }

    private void editCourse()
    {
        TextField name = new TextField(selectedCourse.getName());
        TextField credits = new TextField(formatNumber(selectedCourse.getCredit()));
        showForm("Edit course", formGrid(new String[]{"Course name", "Credits"}, name, credits))
                .ifPresent(button -> runAction(() ->
                {
                    service.updateCourse(
                            selectedSemester.getID(),
                            selectedCourse.getID(),
                            name.getText().trim(),
                            parseNumber(credits, "Credits"));
                    showCourseDetails();
                }));
    }

    private void deleteCourse()
    {
        if (!confirm("Delete course", "Delete \"" + selectedCourse.getName() + "\" and all of its grades?"))
        {
            return;
        }
        runAction(() ->
        {
            service.deleteCourse(selectedSemester.getID(), selectedCourse.getID());
            selectedCourse = null;
            showDashboard();
        });
    }

    private void createCategory()
    {
        TextField name = new TextField();
        name.setPromptText("e.g. Exams");
        TextField weight = new TextField();
        weight.setPromptText("e.g. 40");
        showForm("Add grade category", formGrid(new String[]{"Category name", "Weight (%)"}, name, weight))
                .ifPresent(button -> runAction(() ->
                {
                    service.createCategory(
                            selectedSemester.getID(),
                            selectedCourse.getID(),
                            name.getText().trim(),
                            parseNumber(weight, "Weight"));
                    showCourseDetails();
                }));
    }

    private void editCategory(GradingCategory category)
    {
        TextField name = new TextField(category.getName());
        TextField weight = new TextField(formatNumber(category.getWeight()));
        showForm("Edit grade category", formGrid(new String[]{"Category name", "Weight (%)"}, name, weight))
                .ifPresent(button -> runAction(() ->
                {
                    service.updateCategory(
                            selectedSemester.getID(),
                            selectedCourse.getID(),
                            category.getID(),
                            name.getText().trim(),
                            parseNumber(weight, "Weight"));
                    showCourseDetails();
                }));
    }

    private void deleteCategory(GradingCategory category)
    {
        if (!confirm("Delete category", "Delete \"" + category.getName() + "\" and all of its assignments?"))
        {
            return;
        }
        runAction(() ->
        {
            service.deleteCategory(selectedSemester.getID(), selectedCourse.getID(), category.getID());
            showCourseDetails();
        });
    }

    private void createAssignment(GradingCategory category)
    {
        TextField name = new TextField();
        name.setPromptText("e.g. Midterm exam");
        TextField earned = new TextField();
        earned.setPromptText("e.g. 84");
        TextField possible = new TextField();
        possible.setPromptText("e.g. 100");
        showForm("Add assignment", formGrid(
                new String[]{"Assignment name", "Points earned", "Points possible"},
                name, earned, possible))
                .ifPresent(button -> runAction(() ->
                {
                    service.createAssignment(
                            selectedSemester.getID(),
                            selectedCourse.getID(),
                            category.getID(),
                            name.getText().trim(),
                            parseNumber(earned, "Points earned"),
                            parseNumber(possible, "Points possible"));
                    showCourseDetails();
                }));
    }

    private void editAssignment(GradingCategory category, Assignment assignment)
    {
        TextField name = new TextField(assignment.getName());
        TextField earned = new TextField(formatNumber(assignment.getPointsEarned()));
        TextField possible = new TextField(formatNumber(assignment.getPointsPossible()));
        showForm("Edit assignment", formGrid(
                new String[]{"Assignment name", "Points earned", "Points possible"},
                name, earned, possible))
                .ifPresent(button -> runAction(() ->
                {
                    service.updateAssignment(
                            selectedSemester.getID(),
                            selectedCourse.getID(),
                            category.getID(),
                            assignment.getID(),
                            name.getText().trim(),
                            parseNumber(earned, "Points earned"),
                            parseNumber(possible, "Points possible"));
                    showCourseDetails();
                }));
    }

    private void deleteAssignment(GradingCategory category, Assignment assignment)
    {
        if (!confirm("Delete assignment", "Delete \"" + assignment.getName() + "\"?"))
        {
            return;
        }
        runAction(() ->
        {
            service.deleteAssignment(
                    selectedSemester.getID(),
                    selectedCourse.getID(),
                    category.getID(),
                    assignment.getID());
            showCourseDetails();
        });
    }

    private GridPane formGrid(String[] labels, TextField... fields)
    {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(8, 0, 4, 0));
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(112);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, inputColumn);
        if (labels.length != fields.length)
        {
            throw new IllegalArgumentException("Each form field needs a label.");
        }
        for (int i = 0; i < labels.length; i++)
        {
            grid.add(label(labels[i], "form-label"), 0, i);
            TextField field = fields[i];
            field.setPrefWidth(280);
            grid.add(field, 1, i);
        }
        return grid;
    }

    private Optional<ButtonType> showForm(String title, Node content)
    {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.getDialogPane().setContent(content);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        styleDialog(dialog);
        return dialog.showAndWait().filter(button -> button == save);
    }

    private void styleDialog(Dialog<?> dialog)
    {
        if (stage != null && stage.isShowing()) dialog.initOwner(stage);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
    }

    private double parseNumber(TextField field, String fieldName)
    {
        try
        {
            return Double.parseDouble(field.getText().trim());
        }
        catch (NumberFormatException exception)
        {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    private boolean confirm(String title, String message)
    {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.CANCEL, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);
        styleDialog(alert);
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private void runAction(SqlAction action)
    {
        try
        {
            action.run();
        }
        catch (SQLException | IllegalArgumentException | IllegalStateException exception)
        {
            showError(exception.getMessage(), exception);
        }
    }

    private void showError(String message, Exception exception)
    {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Grade Portal");
        alert.setHeaderText(message == null || message.isBlank() ? "Something went wrong" : message);
        alert.setContentText(exception.getClass().getSimpleName());
        styleDialog(alert);
        alert.showAndWait();
    }

    private String grade(double value)
    {
        return String.format(Locale.US, "%.1f%%", value);
    }

    private String formatCredits(double credits)
    {
        return String.format(Locale.US, "%.1f", credits);
    }

    private String formatNumber(double value)
    {
        return String.format(Locale.US, "%s", value);
    }

    private interface SqlAction
    {
        void run() throws SQLException;
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
