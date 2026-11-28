package uk.ac.uwe.cedarwoods.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import uk.ac.uwe.cedarwoods.model.Accommodation;
import uk.ac.uwe.cedarwoods.model.AccommodationService;
import uk.ac.uwe.cedarwoods.model.Area;
import uk.ac.uwe.cedarwoods.model.Booking;
import uk.ac.uwe.cedarwoods.model.BookingException;
import uk.ac.uwe.cedarwoods.model.CleaningStatus;
import uk.ac.uwe.cedarwoods.model.Guest;

/**
 * The single main window. It only handles display and user input; every
 * business rule lives in the model behind {@link AccommodationService}.
 * It registers as a SiteObserver so all views refresh after any change.
 */
public class MainView {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AccommodationService site;
    private final BorderPane root = new BorderPane();

    // area selection and statistics
    private final ComboBox<Area> areaBox = new ComboBox<>();
    private final Label areaDescription = new Label();
    private final TextField breakfastsField = readOnlyField();
    private final TextField cleaningField = readOnlyField();
    private final Map<Area, AreaCard> areaCards = new LinkedHashMap<>();

    // accommodation table
    private final TableView<Accommodation> table = new TableView<>();

    // room maintenance and accommodation info
    private final ChoiceBox<CleaningStatus> statusChoice =
            new ChoiceBox<>(FXCollections.observableArrayList(CleaningStatus.values()));
    private final TextField typeField = readOnlyField();
    private final TextField numberField = readOnlyField();
    private final TextField capacityField = readOnlyField();
    private final TextField priceField = readOnlyField();
    private final TextArea unitDescription = new TextArea();

    // reception
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField phoneField = new TextField();
    private final Spinner<Integer> guestsSpinner = new Spinner<>(1, 20, 1);
    private final DatePicker checkInDatePicker = new DatePicker(LocalDate.now());
    private final Spinner<Integer> nightsSpinner = new Spinner<>(1, 60, 1);
    private final CheckBox breakfastCheck = new CheckBox("Breakfast required");
    private final Label bookingSummary = new Label();
    private final Button checkInButton = new Button("Check In");
    private final Button checkOutButton = new Button("Check Out");

    private final Label statusBar = new Label("Select an area and an accommodation to begin.");

    /** True while the code (not the user) is changing controls, to avoid feedback loops. */
    private boolean updatingControls;

    public MainView(AccommodationService site) {
        this.site = site;
        buildLayout();
        wireEvents();
        site.addObserver((area, accommodation) -> refreshAll());

        areaBox.setItems(FXCollections.observableArrayList(site.getAreas()));
        if (!site.getAreas().isEmpty()) {
            areaBox.getSelectionModel().selectFirst();
        }
        refreshAll();
    }

    public Parent getRoot() {
        return root;
    }

    // ------------------------------------------------------------------ layout

    private void buildLayout() {
        root.getStyleClass().add("app-root");
        root.setTop(buildHeader());

        VBox centre = new VBox(14, buildAreaBar(), buildTable(), buildDetailPanels());
        centre.setPadding(new Insets(14, 20, 10, 20));
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(centre);

        statusBar.getStyleClass().add("status-bar");
        statusBar.setMaxWidth(Double.MAX_VALUE);
        root.setBottom(statusBar);
    }

    private Node buildHeader() {
        Label title = new Label("Cedar Woods");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Accommodation System");
        subtitle.getStyleClass().add("app-subtitle");
        VBox titles = new VBox(0, title, subtitle);
        titles.setAlignment(Pos.CENTER_LEFT);

        HBox cards = new HBox(10);
        cards.setAlignment(Pos.CENTER_RIGHT);
        for (Area area : site.getAreas()) {
            AreaCard card = new AreaCard(area);
            card.setOnMouseClicked(e -> areaBox.getSelectionModel().select(area));
            areaCards.put(area, card);
            cards.getChildren().add(card);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(20, titles, spacer, cards);
        header.getStyleClass().add("header");
        header.setPadding(new Insets(14, 20, 14, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private Node buildAreaBar() {
        Label areaLabel = new Label("Area");
        areaLabel.getStyleClass().add("section-title");
        areaBox.setPrefWidth(200);
        areaDescription.getStyleClass().add("area-description");
        areaDescription.setWrapText(true);

        breakfastsField.setPrefColumnCount(4);
        cleaningField.setPrefColumnCount(4);

        HBox top = new HBox(12, areaLabel, areaBox, areaDescription);
        top.setAlignment(Pos.CENTER_LEFT);
        HBox stats = new HBox(12,
                new Label("Number of Breakfasts"), breakfastsField,
                new Label("Number Require Cleaning"), cleaningField);
        stats.setAlignment(Pos.CENTER_LEFT);
        return new VBox(8, top, stats);
    }

    private Node buildTable() {
        TableColumn<Accommodation, Integer> numberCol = new TableColumn<>("No.");
        numberCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNumber()));

        TableColumn<Accommodation, String> typeCol = textColumn("Accomm. Type",
                a -> a.getType().getDisplayName());
        TableColumn<Accommodation, String> occupancyCol = textColumn("Occupancy",
                Accommodation::getOccupancyText);
        TableColumn<Accommodation, String> availabilityCol = textColumn("Availability",
                Accommodation::getAvailabilityText);
        TableColumn<Accommodation, String> statusCol = textColumn("Status",
                a -> a.getCleaningStatus().getDisplayName());
        TableColumn<Accommodation, String> guestsCol = textColumn("Guests",
                a -> a.isOccupied() ? String.valueOf(a.getNumberOfGuests()) : "");
        TableColumn<Accommodation, String> breakfastCol = textColumn("Breakfast",
                a -> a.isBreakfastRequired() ? "Yes" : "No");

        availabilityCol.setCellFactory(c -> new BadgeCell("Available", "badge-good", "badge-bad"));
        statusCol.setCellFactory(c -> new BadgeCell("Clean", "badge-good", null));

        table.getColumns().add(numberCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(occupancyCol);
        table.getColumns().add(availabilityCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(guestsCol);
        table.getColumns().add(breakfastCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No accommodation in this area"));
        table.setPrefHeight(230);
        return table;
    }

    private TableColumn<Accommodation, String> textColumn(String title,
                                                          java.util.function.Function<Accommodation, String> getter) {
        TableColumn<Accommodation, String> column = new TableColumn<>(title);
        column.setCellValueFactory(c -> new ReadOnlyStringWrapper(getter.apply(c.getValue())));
        return column;
    }

    private Node buildDetailPanels() {
        // left: room maintenance + accommodation info
        GridPane maintenance = form();
        statusChoice.setMaxWidth(Double.MAX_VALUE);
        maintenance.addRow(0, new Label("Cleaning Status"), statusChoice);

        GridPane info = form();
        info.addRow(0, new Label("Accomm. Type"), typeField);
        info.addRow(1, new Label("Accomm. Number"), numberField);
        info.addRow(2, new Label("Accommodates"), capacityField);
        info.addRow(3, new Label("Price Per Night"), priceField);
        unitDescription.setEditable(false);
        unitDescription.setWrapText(true);
        unitDescription.setPrefRowCount(3);
        unitDescription.setFocusTraversable(false);

        VBox left = new VBox(10,
                sectionTitle("Room Maintenance"), maintenance,
                sectionTitle("Accommodation Info"), info, unitDescription);
        left.getStyleClass().add("panel");

        // right: reception
        guestsSpinner.setEditable(true);
        nightsSpinner.setEditable(true);
        guestsSpinner.setMaxWidth(Double.MAX_VALUE);
        nightsSpinner.setMaxWidth(Double.MAX_VALUE);
        checkInDatePicker.setMaxWidth(Double.MAX_VALUE);
        checkInDatePicker.setConverter(dateConverter());
        firstNameField.setPromptText("e.g. Tim");
        lastNameField.setPromptText("e.g. Smith");
        phoneField.setPromptText("e.g. 07891 237123");

        GridPane reception = form();
        reception.addRow(0, new Label("First Name"), firstNameField);
        reception.addRow(1, new Label("Last Name"), lastNameField);
        reception.addRow(2, new Label("Telephone No."), phoneField);
        reception.addRow(3, new Label("Number Guests"), guestsSpinner);
        reception.addRow(4, new Label("Check In Date"), checkInDatePicker);
        reception.addRow(5, new Label("Number Nights"), nightsSpinner);
        reception.add(breakfastCheck, 1, 6);

        bookingSummary.getStyleClass().add("booking-summary");
        bookingSummary.setWrapText(true);

        checkInButton.getStyleClass().add("primary");
        checkOutButton.getStyleClass().add("secondary");
        checkInButton.setDefaultButton(true);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox buttons = new HBox(10, checkInButton, gap, checkOutButton);

        VBox right = new VBox(10, sectionTitle("Accommodation Reception"), reception, bookingSummary, buttons);
        right.getStyleClass().add("panel");

        HBox panels = new HBox(16, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setPrefWidth(480);
        right.setPrefWidth(480);
        return panels;
    }

    // ------------------------------------------------------------------ events

    private void wireEvents() {
        areaBox.valueProperty().addListener((obs, oldArea, newArea) -> showArea(newArea));
        table.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldUnit, newUnit) -> showAccommodation(newUnit));

        statusChoice.valueProperty().addListener((obs, oldStatus, newStatus) -> {
            if (!updatingControls && newStatus != null) {
                changeCleaningStatus(newStatus);
            }
        });
        checkInButton.setOnAction(e -> checkIn());
        checkOutButton.setOnAction(e -> checkOut());
    }

    /** Use case: Check In Guest. */
    private void checkIn() {
        Area area = areaBox.getValue();
        Accommodation unit = table.getSelectionModel().getSelectedItem();
        if (unit == null) {
            showError("Check-in", "Select an accommodation in the table first.");
            return;
        }
        try {
            Guest guest = new Guest(firstNameField.getText(), lastNameField.getText(), phoneField.getText());
            int guests = readSpinner(guestsSpinner, "Number of guests");
            int nights = readSpinner(nightsSpinner, "Number of nights");
            LocalDate date = readDate();
            Booking booking = site.checkIn(area, unit, guest, date, nights, guests, breakfastCheck.isSelected());
            setStatus(String.format("Checked in %s to %s for %d night(s). Total £%.2f.",
                    guest.getFullName(), unit, nights, booking.getTotalCost()));
        } catch (BookingException | IllegalArgumentException ex) {
            showError("Check-in not possible", ex.getMessage());
        }
    }

    /** Use case: Check Out Guest. */
    private void checkOut() {
        Area area = areaBox.getValue();
        Accommodation unit = table.getSelectionModel().getSelectedItem();
        if (unit == null) {
            showError("Check-out", "Select an accommodation in the table first.");
            return;
        }
        try {
            Booking finished = site.checkOut(area, unit);
            setStatus(finished.getGuest().getFullName() + " checked out of " + unit
                    + ". It is now Dirty and scheduled for cleaning.");
        } catch (BookingException | IllegalArgumentException ex) {
            showError("Check-out not possible", ex.getMessage());
        }
    }

    /** Use case: Update Cleaning Status. */
    private void changeCleaningStatus(CleaningStatus newStatus) {
        Area area = areaBox.getValue();
        Accommodation unit = table.getSelectionModel().getSelectedItem();
        if (unit == null) {
            return;
        }
        try {
            site.updateCleaningStatus(area, unit, newStatus);
            setStatus(unit + " is now " + newStatus.getDisplayName() + ".");
        } catch (BookingException | IllegalArgumentException ex) {
            // put the choice box back to the real status once this change event has finished
            javafx.application.Platform.runLater(() -> {
                showAccommodation(unit);
                showError("Status not changed", ex.getMessage());
            });
        }
    }

    // ------------------------------------------------------------------ refresh

    private void showArea(Area area) {
        if (area == null) {
            return;
        }
        areaDescription.setText(area.getDescription());
        table.setItems(FXCollections.observableArrayList(area.getAccommodations()));
        areaCards.forEach((a, card) -> card.setSelected(a == area));
        if (!table.getItems().isEmpty()) {
            table.getSelectionModel().selectFirst();
        }
        refreshStatistics();
    }

    private void refreshAll() {
        Accommodation selected = table.getSelectionModel().getSelectedItem();
        table.refresh();
        refreshStatistics();
        showAccommodation(selected);
    }

    private void refreshStatistics() {
        Area area = areaBox.getValue();
        if (area != null) {
            breakfastsField.setText(String.valueOf(area.getBreakfastsRequired()));
            cleaningField.setText(String.valueOf(area.getNumberRequiringCleaning()));
        }
        areaCards.values().forEach(AreaCard::refresh);
    }

    private void showAccommodation(Accommodation unit) {
        updatingControls = true;
        try {
            boolean selected = unit != null;
            statusChoice.setDisable(!selected);
            if (!selected) {
                statusChoice.setValue(null);
                for (TextField f : new TextField[]{typeField, numberField, capacityField, priceField}) {
                    f.clear();
                }
                unitDescription.clear();
                setReceptionEditable(false);
                checkInButton.setDisable(true);
                checkOutButton.setDisable(true);
                bookingSummary.setText("");
                return;
            }

            statusChoice.setValue(unit.getCleaningStatus());
            typeField.setText(unit.getType().getDisplayName());
            numberField.setText(String.valueOf(unit.getNumber()));
            capacityField.setText(String.valueOf(unit.getCapacity()));
            priceField.setText(String.format("£%.2f", unit.getPricePerNight()));
            unitDescription.setText(unit.getDescription());

            if (unit.isOccupied()) {
                Booking b = unit.getCurrentBooking();
                firstNameField.setText(b.getGuest().getFirstName());
                lastNameField.setText(b.getGuest().getLastName());
                phoneField.setText(b.getGuest().getTelephone());
                guestsSpinner.getValueFactory().setValue(b.getNumberOfGuests());
                checkInDatePicker.setValue(b.getCheckInDate());
                nightsSpinner.getValueFactory().setValue(b.getNumberOfNights());
                breakfastCheck.setSelected(b.isBreakfastRequired());
                setReceptionEditable(false);
                bookingSummary.setText(String.format("Checks out %s  ·  Total £%.2f",
                        DATE_FORMAT.format(b.getCheckOutDate()), b.getTotalCost()));
                checkInButton.setDisable(true);
                checkOutButton.setDisable(false);
            } else {
                clearReceptionForm();
                setReceptionEditable(true);
                bookingSummary.setText(unit.isAvailable()
                        ? "Ready for check-in (sleeps up to " + unit.getCapacity() + ")."
                        : "Not available: status is " + unit.getCleaningStatus().getDisplayName()
                          + ". Check-in will be refused until it is Clean.");
                // Check In stays enabled so the owner gets the brief's error message if it is not Clean.
                checkInButton.setDisable(false);
                checkOutButton.setDisable(true);
            }
        } finally {
            updatingControls = false;
        }
    }

    private void clearReceptionForm() {
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
        guestsSpinner.getValueFactory().setValue(1);
        checkInDatePicker.setValue(LocalDate.now());
        nightsSpinner.getValueFactory().setValue(1);
        breakfastCheck.setSelected(false);
    }

    private void setReceptionEditable(boolean editable) {
        firstNameField.setEditable(editable);
        lastNameField.setEditable(editable);
        phoneField.setEditable(editable);
        guestsSpinner.setDisable(!editable);
        checkInDatePicker.setDisable(!editable);
        nightsSpinner.setDisable(!editable);
        breakfastCheck.setDisable(!editable);
    }

    // ------------------------------------------------------------------ helpers

    /** Reads the text typed into an editable spinner, so the value is used even before focus leaves it. */
    private static int readSpinner(Spinner<Integer> spinner, String field) {
        String text = spinner.getEditor().getText().trim();
        try {
            int value = Integer.parseInt(text);
            spinner.getValueFactory().setValue(value);
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    private LocalDate readDate() {
        String text = checkInDatePicker.getEditor().getText();
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Check-in date is required.");
        }
        try {
            LocalDate date = checkInDatePicker.getConverter().fromString(text.trim());
            checkInDatePicker.setValue(date);
            return date;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Check-in date must be in the format dd/mm/yyyy.");
        }
    }

    private static StringConverter<LocalDate> dateConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : DATE_FORMAT.format(date);
            }

            @Override
            public LocalDate fromString(String text) {
                return text == null || text.isBlank() ? null : LocalDate.parse(text.trim(), DATE_FORMAT);
            }
        };
    }

    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Cedar Woods");
        alert.setHeaderText(header);
        alert.setContentText(message);
        if (root.getScene() != null) {
            alert.initOwner(root.getScene().getWindow());
        }
        alert.showAndWait();
        setStatus(header + ": " + message);
    }

    private void setStatus(String message) {
        statusBar.setText(message);
    }

    private static TextField readOnlyField() {
        TextField field = new TextField();
        field.setEditable(false);
        field.setFocusTraversable(false);
        field.getStyleClass().add("read-only");
        return field;
    }

    private static GridPane form() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        ColumnConstraints labels = new ColumnConstraints(120);
        ColumnConstraints inputs = new ColumnConstraints();
        inputs.setHgrow(Priority.ALWAYS);
        inputs.setFillWidth(true);
        grid.getColumnConstraints().addAll(labels, inputs);
        return grid;
    }

    private static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    /** Table cell that shows its text as a coloured badge. */
    private static final class BadgeCell extends TableCell<Accommodation, String> {
        private final String goodValue;
        private final String goodClass;
        private final String otherClass;

        BadgeCell(String goodValue, String goodClass, String otherClass) {
            this.goodValue = goodValue;
            this.goodClass = goodClass;
            this.otherClass = otherClass;
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            getStyleClass().removeAll("badge-good", "badge-bad", "badge-dirty", "badge-maintenance");
            if (empty || item == null) {
                setText(null);
                return;
            }
            setText(item);
            if (item.equals(goodValue)) {
                getStyleClass().add(goodClass);
            } else if (otherClass != null) {
                getStyleClass().add(otherClass);
            } else if (item.equals("Dirty")) {
                getStyleClass().add("badge-dirty");
            } else {
                getStyleClass().add("badge-maintenance");
            }
        }
    }

    /** Summary tile for one area in the header (overview of all four areas). */
    private static final class AreaCard extends VBox {
        private final Area area;
        private final Label available = new Label();
        private final Label breakfasts = new Label();
        private final Label cleaning = new Label();

        AreaCard(Area area) {
            super(2);
            this.area = area;
            Label name = new Label(area.getName());
            name.getStyleClass().add("card-title");
            Label type = new Label(area.getAccommodationType().getDisplayName());
            type.getStyleClass().add("card-type");
            getChildren().addAll(name, type, new Separator(), available, breakfasts, cleaning);
            getStyleClass().add("area-card");
            setPadding(new Insets(8, 12, 8, 12));
            setMinWidth(150);
            refresh();
        }

        void refresh() {
            available.setText(area.getNumberAvailable() + " of " + area.getAccommodations().size() + " available");
            breakfasts.setText(area.getBreakfastsRequired() + " breakfasts");
            cleaning.setText(area.getNumberRequiringCleaning() + " to clean"
                    + (area.getNumberInMaintenance() > 0 ? " · " + area.getNumberInMaintenance() + " maint." : ""));
        }

        void setSelected(boolean selected) {
            getStyleClass().remove("selected");
            if (selected) {
                getStyleClass().add("selected");
            }
        }
    }
}
