import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Swing desktop GUI and main entry point for the Ride Booking System.
 */
public class RideBookingSystem {

    private final JFrame frame = new JFrame("Ride Booking System");

    private static final Color BG_APP = new Color(241, 245, 249);
    private static final Color BG_HEADER = new Color(15, 23, 42);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_LIGHT = new Color(203, 213, 225);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_GREEN = new Color(21, 128, 61);
    private static final Color ACCENT_AMBER = new Color(180, 83, 9);
    private static final Color ACCENT_SLATE = new Color(51, 65, 85);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_STAT_VAL = new Font("SansSerif", Font.BOLD, 20);

    private final BookingService service = new BookingService();

    // Stat labels
    private final JLabel statRidersValue = new JLabel("0");
    private final JLabel statDriversValue = new JLabel("0 / 0");
    private final JLabel statRidesValue = new JLabel("0 / 0");
    private final JLabel statRevenueValue = new JLabel("Rs.0.0");

    // Left action tabs & fields
    private final JTabbedPane actionTabs = new JTabbedPane();
    private final JTextField riderIdField = new JTextField("101");
    private final JTextField riderNameField = new JTextField();
    private final JTextField riderPhoneField = new JTextField();

    private final JTextField driverIdField = new JTextField("201");
    private final JTextField driverNameField = new JTextField();
    private final JComboBox<String> driverVehicleCombo =
        new JComboBox<>(new String[]{"Bike", "Auto", "Car"});

    private final JTextField bookRideIdField = new JTextField("301");
    private final JComboBox<RiderOption> bookRiderCombo = new JComboBox<>();
    private final JComboBox<DriverOption> bookDriverCombo = new JComboBox<>();
    private final JTextField bookDistanceField = new JTextField();
    private final JLabel farePreviewLabel = new JLabel("Estimated Fare: --");

    private final JTextField cancelRideIdField = new JTextField();

    // Action buttons (used for default button behavior per tab)
    private JButton registerRiderBtn;
    private JButton addDriverBtn;
    private JButton bookRideBtn;
    private JButton cancelRideBtn;

    // Right record tabs & tables
    private final JTabbedPane recordTabs = new JTabbedPane();
    private DefaultTableModel ridersModel;
    private DefaultTableModel driversModel;
    private DefaultTableModel ridesModel;
    private JTable ridersTable;
    private JTable driversTable;
    private JTable ridesTable;

    // Bottom status bar
    private final JLabel statusLabel = new JLabel("Ready. Register riders and add drivers to start booking rides.");

    public RideBookingSystem() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(940, 640));
        frame.setSize(1080, 720);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_APP);
        frame.setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        attachListeners();
        refreshAll();
        updateDefaultButton();
    }

    public void show() {
        frame.setVisible(true);
    }

    public JFrame getFrame() {
        return frame;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Ride Booking System");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Java Collections Framework  •  Rates: Bike Rs.10/km | Auto Rs.15/km | Car Rs.20/km");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(new Color(148, 163, 184));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton sampleBtn = createActionButton("Load Sample Data", ACCENT_SLATE);
        sampleBtn.addActionListener(e -> onLoadSampleData());

        JButton exitBtn = createActionButton("Exit", ACCENT_RED);
        exitBtn.addActionListener(e -> frame.dispose());

        actions.add(sampleBtn);
        actions.add(exitBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(BG_APP);
        body.setBorder(new EmptyBorder(16, 20, 12, 20));

        body.add(buildStatsStrip(), BorderLayout.NORTH);

        JPanel workspace = new JPanel(new BorderLayout(16, 0));
        workspace.setOpaque(false);

        JPanel leftCard = buildLeftActionPanel();
        leftCard.setPreferredSize(new Dimension(360, 0));

        JPanel rightCard = buildRightRecordsPanel();

        workspace.add(leftCard, BorderLayout.WEST);
        workspace.add(rightCard, BorderLayout.CENTER);

        body.add(workspace, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildStatsStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 14, 0));
        strip.setOpaque(false);

        strip.add(createStatCard("Total Riders", statRidersValue, ACCENT_BLUE));
        strip.add(createStatCard("Drivers (Available / Total)", statDriversValue, ACCENT_GREEN));
        strip.add(createStatCard("Rides (Booked / Total)", statRidesValue, ACCENT_AMBER));
        strip.add(createStatCard("Active Revenue", statRevenueValue, ACCENT_SLATE));
        return strip;
    }

    private JPanel createStatCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1),
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent)
            ),
            new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_STAT_VAL);
        valueLabel.setForeground(TEXT_PRIMARY);

        card.add(label, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLeftActionPanel() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JLabel header = new JLabel("Operations");
        header.setFont(FONT_SECTION);
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(new EmptyBorder(0, 2, 4, 2));

        actionTabs.setFont(FONT_BODY);
        actionTabs.addTab("Register Rider", buildRegisterRiderForm());
        actionTabs.addTab("Add Driver", buildAddDriverForm());
        actionTabs.addTab("Book Ride", buildBookRideForm());
        actionTabs.addTab("Cancel Ride", buildCancelRideForm());

        card.add(header, BorderLayout.NORTH);
        card.add(actionTabs, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRegisterRiderForm() {
        JPanel form = createFormContainer();
        GridBagConstraints gbc = baseFormConstraints();

        int row = 0;
        row = addFormRow(form, gbc, row, "Rider ID", riderIdField);
        row = addFormRow(form, gbc, row, "Rider Name", riderNameField);
        row = addFormRow(form, gbc, row, "Phone Number", riderPhoneField);

        registerRiderBtn = createActionButton("Register Rider", ACCENT_BLUE);
        registerRiderBtn.addActionListener(e -> onRegisterRider());
        addButtonRow(form, gbc, row, registerRiderBtn);

        return wrapFormTop(form);
    }

    private JPanel buildAddDriverForm() {
        JPanel form = createFormContainer();
        GridBagConstraints gbc = baseFormConstraints();

        int row = 0;
        row = addFormRow(form, gbc, row, "Driver ID", driverIdField);
        row = addFormRow(form, gbc, row, "Driver Name", driverNameField);
        row = addFormRow(form, gbc, row, "Vehicle Type", driverVehicleCombo);

        JLabel rateHint = new JLabel("Rates: Bike Rs.10/km, Auto Rs.15/km, Car Rs.20/km");
        rateHint.setFont(FONT_SUBTITLE);
        rateHint.setForeground(TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 8, 0);
        form.add(rateHint, gbc);

        addDriverBtn = createActionButton("Add Driver", ACCENT_BLUE);
        addDriverBtn.addActionListener(e -> onAddDriver());
        addButtonRow(form, gbc, row, addDriverBtn);

        return wrapFormTop(form);
    }

    private JPanel buildBookRideForm() {
        JPanel form = createFormContainer();
        GridBagConstraints gbc = baseFormConstraints();

        int row = 0;
        row = addFormRow(form, gbc, row, "Ride ID", bookRideIdField);
        row = addFormRow(form, gbc, row, "Select Rider", bookRiderCombo);
        row = addFormRow(form, gbc, row, "Select Driver", bookDriverCombo);
        row = addFormRow(form, gbc, row, "Distance (km)", bookDistanceField);

        farePreviewLabel.setFont(FONT_LABEL);
        farePreviewLabel.setForeground(ACCENT_GREEN);
        farePreviewLabel.setBorder(new EmptyBorder(6, 0, 6, 0));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 6, 0);
        form.add(farePreviewLabel, gbc);

        bookRideBtn = createActionButton("Book Ride", ACCENT_BLUE);
        bookRideBtn.addActionListener(e -> onBookRide());
        addButtonRow(form, gbc, row, bookRideBtn);

        return wrapFormTop(form);
    }

    private JPanel buildCancelRideForm() {
        JPanel form = createFormContainer();
        GridBagConstraints gbc = baseFormConstraints();

        int row = 0;
        row = addFormRow(form, gbc, row, "Ride ID to Cancel", cancelRideIdField);

        JLabel tip = new JLabel("Tip: Click any row in the Rides table to fill Ride ID.");
        tip.setFont(FONT_SUBTITLE);
        tip.setForeground(TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 8, 0);
        form.add(tip, gbc);

        cancelRideBtn = createActionButton("Cancel Ride", ACCENT_RED);
        cancelRideBtn.addActionListener(e -> onCancelRideFromField());
        addButtonRow(form, gbc, row, cancelRideBtn);

        return wrapFormTop(form);
    }

    private JPanel buildRightRecordsPanel() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Live Records");
        heading.setFont(FONT_SECTION);
        heading.setForeground(TEXT_PRIMARY);

        topBar.add(heading, BorderLayout.WEST);

        ridesModel = createReadOnlyModel(
            new String[]{"Ride ID", "Rider", "Driver", "Vehicle", "Distance (km)", "Fare (Rs.)", "Status"}
        );
        ridesTable = createStyledTable(ridesModel);
        ridesTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());

        driversModel = createReadOnlyModel(
            new String[]{"Driver ID", "Name", "Vehicle", "Rate / km", "Availability"}
        );
        driversTable = createStyledTable(driversModel);
        driversTable.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());

        ridersModel = createReadOnlyModel(
            new String[]{"Rider ID", "Name", "Phone"}
        );
        ridersTable = createStyledTable(ridersModel);

        JPanel ridesTabPanel = new JPanel(new BorderLayout(0, 10));
        ridesTabPanel.setBackground(BG_CARD);
        ridesTabPanel.setBorder(new EmptyBorder(10, 6, 6, 6));
        ridesTabPanel.add(new JScrollPane(ridesTable), BorderLayout.CENTER);

        JPanel ridesFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ridesFooter.setOpaque(false);
        JButton cancelSelectedBtn = createActionButton("Cancel Selected Ride", ACCENT_RED);
        cancelSelectedBtn.addActionListener(e -> onCancelSelectedRide());
        ridesFooter.add(cancelSelectedBtn);
        ridesTabPanel.add(ridesFooter, BorderLayout.SOUTH);

        JPanel driversTabPanel = wrapTablePanel(driversTable);
        JPanel ridersTabPanel = wrapTablePanel(ridersTable);

        recordTabs.setFont(FONT_BODY);
        recordTabs.addTab("Rides (0)", ridesTabPanel);
        recordTabs.addTab("Drivers (0)", driversTabPanel);
        recordTabs.addTab("Riders (0)", ridersTabPanel);

        card.add(topBar, BorderLayout.NORTH);
        card.add(recordTabs, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_CARD);
        bar.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
            new EmptyBorder(8, 20, 8, 20)
        ));

        statusLabel.setFont(FONT_BODY);
        statusLabel.setForeground(TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void attachListeners() {
        actionTabs.addChangeListener(e -> updateDefaultButton());

        bookDriverCombo.addActionListener(e -> updateFarePreview());
        bookDistanceField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateFarePreview(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateFarePreview(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateFarePreview(); }
        });

        ridesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = ridesTable.getSelectedRow();
                if (row >= 0) {
                    Object idValue = ridesModel.getValueAt(row, 0);
                    if (idValue != null) {
                        cancelRideIdField.setText(String.valueOf(idValue));
                    }
                }
            }
        });
    }

    private void updateDefaultButton() {
        JRootPane rootPane = frame.getRootPane();
        if (rootPane == null) return;
        int idx = actionTabs.getSelectedIndex();
        switch (idx) {
            case 0:
                rootPane.setDefaultButton(registerRiderBtn);
                break;
            case 1:
                rootPane.setDefaultButton(addDriverBtn);
                break;
            case 2:
                rootPane.setDefaultButton(bookRideBtn);
                break;
            case 3:
                rootPane.setDefaultButton(cancelRideBtn);
                break;
            default:
                rootPane.setDefaultButton(null);
        }
    }

    private void onRegisterRider() {
        try {
            int id = parseIntField(riderIdField, "Rider ID");
            BookingService.Rider rider = service.registerRider(
                id,
                riderNameField.getText(),
                riderPhoneField.getText()
            );
            riderIdField.setText(String.valueOf(nextAvailableRiderId()));
            riderNameField.setText("");
            riderPhoneField.setText("");
            refreshAll();
            recordTabs.setSelectedIndex(2);
            setStatus("Rider registered: #" + rider.id + " (" + rider.name + ")", ACCENT_GREEN);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onAddDriver() {
        try {
            int id = parseIntField(driverIdField, "Driver ID");
            String vehicle = (String) driverVehicleCombo.getSelectedItem();
            BookingService.Driver driver = service.addDriver(
                id,
                driverNameField.getText(),
                vehicle
            );
            driverIdField.setText(String.valueOf(nextAvailableDriverId()));
            driverNameField.setText("");
            refreshAll();
            recordTabs.setSelectedIndex(1);
            setStatus("Driver added: #" + driver.id + " (" + driver.name + ", " + driver.vehicleType + ")", ACCENT_GREEN);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onBookRide() {
        try {
            int rideId = parseIntField(bookRideIdField, "Ride ID");
            RiderOption riderOpt = (RiderOption) bookRiderCombo.getSelectedItem();
            DriverOption driverOpt = (DriverOption) bookDriverCombo.getSelectedItem();

            if (riderOpt == null) {
                throw new IllegalStateException("Please register at least one rider first.");
            }
            if (driverOpt == null) {
                throw new IllegalStateException("Please add at least one driver first.");
            }

            double distance = parseDoubleField(bookDistanceField, "Distance");
            BookingService.Ride ride = service.bookRide(
                rideId,
                riderOpt.rider.id,
                driverOpt.driver.id,
                distance
            );

            bookRideIdField.setText(String.valueOf(nextAvailableRideId()));
            bookDistanceField.setText("");
            refreshAll();
            recordTabs.setSelectedIndex(0);
            String msg = "Ride #" + ride.id + " booked successfully. Total Fare: Rs." + ride.fare;
            setStatus(msg, ACCENT_GREEN);
            JOptionPane.showMessageDialog(frame, msg, "Ride Booked", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onCancelRideFromField() {
        try {
            int rideId = parseIntField(cancelRideIdField, "Ride ID");
            performCancelRide(rideId);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onCancelSelectedRide() {
        int selectedRow = ridesTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a ride row from the Rides table first.");
            return;
        }
        int modelRow = ridesTable.convertRowIndexToModel(selectedRow);
        int rideId = (Integer) ridesModel.getValueAt(modelRow, 0);
        try {
            performCancelRide(rideId);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void performCancelRide(int rideId) {
        BookingService.Ride ride = service.cancelRide(rideId);
        refreshAll();
        recordTabs.setSelectedIndex(0);
        String msg = "Ride #" + ride.id + " cancelled. Driver #" + ride.driverId + " is now available.";
        setStatus(msg, ACCENT_AMBER);
        JOptionPane.showMessageDialog(frame, msg, "Ride Cancelled", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onLoadSampleData() {
        int added = service.loadSampleData();
        riderIdField.setText(String.valueOf(nextAvailableRiderId()));
        driverIdField.setText(String.valueOf(nextAvailableDriverId()));
        bookRideIdField.setText(String.valueOf(nextAvailableRideId()));
        refreshAll();
        if (added > 0) {
            setStatus("Loaded sample riders, drivers, and ride #301 (Car, 10 km, Rs.200.0).", ACCENT_GREEN);
        } else {
            setStatus("Sample records are already present.", TEXT_MUTED);
        }
    }

    private void refreshAll() {
        refreshTables();
        refreshCombos();
        refreshStats();
        updateFarePreview();
    }

    private void refreshTables() {
        ridesModel.setRowCount(0);
        List<BookingService.Ride> rideList = service.getRides();
        for (BookingService.Ride ride : rideList) {
            BookingService.Rider rider = service.getRider(ride.riderId);
            BookingService.Driver driver = service.getDriver(ride.driverId);
            String riderDisplay = rider != null ? rider.id + " - " + rider.name : String.valueOf(ride.riderId);
            String driverDisplay = driver != null ? driver.id + " - " + driver.name : String.valueOf(ride.driverId);
            String vehicle = driver != null ? driver.vehicleType : "-";
            ridesModel.addRow(new Object[]{
                ride.id,
                riderDisplay,
                driverDisplay,
                vehicle,
                ride.distance,
                ride.fare,
                ride.status
            });
        }

        driversModel.setRowCount(0);
        List<BookingService.Driver> driverList = service.getDrivers();
        for (BookingService.Driver driver : driverList) {
            double rate = BookingService.getRateForVehicle(driver.vehicleType);
            driversModel.addRow(new Object[]{
                driver.id,
                driver.name,
                driver.vehicleType,
                "Rs." + rate,
                driver.available ? "Available" : "Busy"
            });
        }

        ridersModel.setRowCount(0);
        List<BookingService.Rider> riderList = service.getRiders();
        for (BookingService.Rider rider : riderList) {
            ridersModel.addRow(new Object[]{
                rider.id,
                rider.name,
                rider.phone
            });
        }

        recordTabs.setTitleAt(0, "Rides (" + rideList.size() + ")");
        recordTabs.setTitleAt(1, "Drivers (" + driverList.size() + ")");
        recordTabs.setTitleAt(2, "Riders (" + riderList.size() + ")");
    }

    private void refreshCombos() {
        RiderOption selectedRider = (RiderOption) bookRiderCombo.getSelectedItem();
        Integer selectedRiderId = selectedRider != null ? selectedRider.rider.id : null;
        bookRiderCombo.removeAllItems();
        for (BookingService.Rider rider : service.getRiders()) {
            RiderOption option = new RiderOption(rider);
            bookRiderCombo.addItem(option);
            if (selectedRiderId != null && rider.id == selectedRiderId) {
                bookRiderCombo.setSelectedItem(option);
            }
        }

        DriverOption selectedDriver = (DriverOption) bookDriverCombo.getSelectedItem();
        Integer selectedDriverId = selectedDriver != null ? selectedDriver.driver.id : null;
        bookDriverCombo.removeAllItems();
        DriverOption firstAvailable = null;
        DriverOption restored = null;
        for (BookingService.Driver driver : service.getDrivers()) {
            DriverOption option = new DriverOption(driver);
            bookDriverCombo.addItem(option);
            if (firstAvailable == null && driver.available) {
                firstAvailable = option;
            }
            if (selectedDriverId != null && driver.id == selectedDriverId) {
                restored = option;
            }
        }
        if (restored != null) {
            bookDriverCombo.setSelectedItem(restored);
        } else if (firstAvailable != null) {
            bookDriverCombo.setSelectedItem(firstAvailable);
        }
    }

    private void refreshStats() {
        statRidersValue.setText(String.valueOf(service.getRiders().size()));
        statDriversValue.setText(
            service.getAvailableDriverCount() + " / " + service.getDrivers().size()
        );
        statRidesValue.setText(
            service.getActiveRideCount() + " / " + service.getRides().size()
        );
        statRevenueValue.setText("Rs." + service.getTotalBookedRevenue());
    }

    private void updateFarePreview() {
        DriverOption selected = (DriverOption) bookDriverCombo.getSelectedItem();
        if (selected == null) {
            farePreviewLabel.setText("Estimated Fare: Add a driver to calculate");
            farePreviewLabel.setForeground(TEXT_MUTED);
            return;
        }
        if (!selected.driver.available) {
            farePreviewLabel.setText("Selected driver is currently Busy");
            farePreviewLabel.setForeground(ACCENT_AMBER);
            return;
        }
        String rawDist = bookDistanceField.getText().trim();
        if (rawDist.isEmpty()) {
            double rate = BookingService.getRateForVehicle(selected.driver.vehicleType);
            farePreviewLabel.setText("Rate: Rs." + rate + "/km (" + selected.driver.vehicleType + ")");
            farePreviewLabel.setForeground(TEXT_MUTED);
            return;
        }
        try {
            double distance = Double.parseDouble(rawDist);
            if (distance <= 0 || Double.isNaN(distance) || Double.isInfinite(distance)) {
                farePreviewLabel.setText("Distance must be greater than 0");
                farePreviewLabel.setForeground(ACCENT_RED);
                return;
            }
            double rate = BookingService.getRateForVehicle(selected.driver.vehicleType);
            double fare = Math.round(distance * rate * 100.0) / 100.0;
            farePreviewLabel.setText(
                "Estimated Fare: Rs." + fare + " (" + selected.driver.vehicleType + " @ Rs." + rate + "/km)"
            );
            farePreviewLabel.setForeground(ACCENT_GREEN);
        } catch (NumberFormatException ex) {
            farePreviewLabel.setText("Enter a valid numeric distance");
            farePreviewLabel.setForeground(ACCENT_RED);
        }
    }

    private int nextAvailableRiderId() {
        int candidate = 101;
        while (service.getRider(candidate) != null) {
            candidate++;
        }
        return candidate;
    }

    private int nextAvailableDriverId() {
        int candidate = 201;
        while (service.getDriver(candidate) != null) {
            candidate++;
        }
        return candidate;
    }

    private int nextAvailableRideId() {
        int candidate = 301;
        while (service.getRide(candidate) != null) {
            candidate++;
        }
        return candidate;
    }

    private int parseIntField(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid whole number.");
        }
    }

    private double parseDoubleField(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private void showError(String message) {
        setStatus(message, ACCENT_RED);
        JOptionPane.showMessageDialog(frame, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    // --- UI helper builders ---

    private JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_LIGHT, 1),
            new EmptyBorder(14, 14, 14, 14)
        ));
        return card;
    }

    private JPanel createFormContainer() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_CARD);
        form.setBorder(new EmptyBorder(12, 8, 8, 8));
        return form;
    }

    private JPanel wrapFormTop(JPanel form) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_CARD);
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel wrapTablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_CARD);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private GridBagConstraints baseFormConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private int addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 3, 0);
        form.add(label, gbc);

        input.setFont(FONT_BODY);
        input.setPreferredSize(new Dimension(260, 32));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(input, gbc);
        return row;
    }

    private void addButtonRow(JPanel form, GridBagConstraints gbc, int row, JButton button) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 4, 0);
        form.add(button, gbc);
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new ReadOnlyTableModel(columns);
    }

    private static class ReadOnlyTableModel extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        ReadOnlyTableModel(String[] columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_PRIMARY);
        header.setReorderingAllowed(false);
        return table;
    }

    private JButton createActionButton(String text, Color baseColor) {
        return new StyledButton(text, baseColor);
    }

    private static class StyledButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color baseColor;
        private final Color hoverColor;
        private final Color pressColor;
        private boolean hovered = false;

        StyledButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = baseColor.darker();
            this.pressColor = hoverColor.darker();
            setForeground(Color.WHITE);
            setFont(FONT_LABEL);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel m = getModel();
            Color fill = m.isPressed() ? pressColor : (hovered ? hoverColor : baseColor);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

            Component comp = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            String text = value == null ? "" : value.toString();
            setFont(FONT_LABEL);
            setHorizontalAlignment(SwingConstants.CENTER);

            if (!isSelected) {
                if ("Booked".equals(text) || "Available".equals(text)) {
                    comp.setBackground(new Color(220, 252, 231));
                    comp.setForeground(ACCENT_GREEN);
                } else if ("Cancelled".equals(text)) {
                    comp.setBackground(new Color(254, 226, 226));
                    comp.setForeground(ACCENT_RED);
                } else if ("Busy".equals(text)) {
                    comp.setBackground(new Color(254, 243, 199));
                    comp.setForeground(ACCENT_AMBER);
                } else {
                    comp.setBackground(Color.WHITE);
                    comp.setForeground(TEXT_PRIMARY);
                }
            }
            return comp;
        }
    }

    private static class RiderOption {
        final BookingService.Rider rider;

        RiderOption(BookingService.Rider rider) {
            this.rider = rider;
        }

        @Override
        public String toString() {
            return rider.id + " - " + rider.name + " (" + rider.phone + ")";
        }
    }

    private static class DriverOption {
        final BookingService.Driver driver;

        DriverOption(BookingService.Driver driver) {
            this.driver = driver;
        }

        @Override
        public String toString() {
            return driver.id + " - " + driver.name + " [" + driver.vehicleType + "] - "
                + (driver.available ? "Available" : "Busy");
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default look and feel if system L&F is unavailable.
        }
        SwingUtilities.invokeLater(() -> {
            RideBookingSystem app = new RideBookingSystem();
            app.show();
        });
    }
}
