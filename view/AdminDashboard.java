package view;

// 1. NEW IMPORTS
import dao.BookingDAO;
import dao.RoomDAO; 
import dao.UserDAO;
import model.Booking; 
import model.BookingStatus;
import model.Room; 
import model.UserModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.RowFilter; 
import javax.swing.table.TableRowSorter; 
import java.sql.Date; 
import java.sql.Time; 
import java.text.SimpleDateFormat; 
import keeptoo.KGradientPanel; 
import org.netbeans.lib.awtextra.AbsoluteConstraints; 
import org.netbeans.lib.awtextra.AbsoluteLayout; 
import java.text.ParseException; 
import java.util.ArrayList; 
import javax.swing.JTable; // <-- Import was added

/**
 * REFACTORED AdminDashboard class.
 * **MODIFIED: Welcome message is now centered.**
 * **MODIFIED: "Remove" button refreshes all tables.**
 * **MODIFIED: "Edit" panel is now functional.**
 * **MODIFIED: "Sort" dropdown now filters the correct column.**
 */
public class AdminDashboard extends javax.swing.JFrame {

    // 2. CLASS VARIABLES
    private UserModel currentAdmin;
    private BookingDAO bookingDAO;
    private UserDAO userDAO;
    private RoomDAO roomDAO; 
    private List<Room> roomList; 
    
    // Sorters for your search bars
    private TableRowSorter<DefaultTableModel> publishedSorter;
    private TableRowSorter<DefaultTableModel> requestSorter;
    private TableRowSorter<DefaultTableModel> teamListSorter;

    private int selectedPendingBookingId = -1; // To store the ID of the selected row

    /**
     * 3. CONSTRUCTOR
     * This constructor now takes a UserModel object.
     */
    public AdminDashboard(UserModel admin) {
        initComponents();
        this.currentAdmin = admin;
        this.bookingDAO = new BookingDAO();
        this.userDAO = new UserDAO();
        this.roomDAO = new RoomDAO(); 

        // Set welcome message (Centered, just name)
        WelcomeMessage.setText(admin.getFullName()); 

        // Load all data from the database
        loadPendingRequests();
        loadApprovedBookings();
        loadUserList();
        populateRoomComboBox(); // Populate edit form dropdown

        // Add a click listener to the pending table (Request)
        Request.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Request.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = Request.getSelectedRow();
                if (selectedRow == -1) return;
                
                // Convert view row to model row in case of sorting
                int modelRow = Request.convertRowIndexToModel(selectedRow);

                // Get the booking ID from the first column (index 0)
                selectedPendingBookingId = (int) Request.getModel().getValueAt(modelRow, 0);
                
                // Enable your approve/reject buttons
                Approved.setEnabled(true);
                Disapproved.setEnabled(true);
                
                // Load data into Edit form
                loadSelectedBookingForEdit(selectedPendingBookingId);
            }
        });
        
        // Add Calendar popup to CDate field
        CDate.setEditable(false); // Make text field non-editable
        CDate.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Open the calendar dialog
                CalendarDialog dialog = new CalendarDialog(AdminDashboard.this, CDate);
                dialog.setVisible(true); // This will block until the dialog is closed
            }
        });
        
        // Make time fields editable
        CFrom.setEditable(true);
        CTo.setEditable(true);
    }
    
    /**
     * Loads a booking's data into the "Edit Information" panel.
     */
    private void loadSelectedBookingForEdit(int bookingId) {
        Booking booking = bookingDAO.getBookingById(bookingId); 
        if (booking == null) {
            clearEditForm();
            return;
        }

        // Set text fields
        CHost.setText(booking.getHostName());
        CEvent.setText(booking.getEventName());
        
        // Set Date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
        CDate.setText(dateFormat.format(booking.getBookingDate()));
        
        // Set Time
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        CFrom.setSelectedItem(timeFormat.format(booking.getStartTime()));
        CTo.setSelectedItem(timeFormat.format(booking.getEndTime()));

        // Set Venue dropdown
        String roomName = roomDAO.getRoomById(booking.getRoomId()).getRoomName(); 
        CVenue.setSelectedItem(roomName);
        
        // Enable the "Change" button
        Change.setEnabled(true);
    }
    
    /**
     * Clears the "Edit Information" panel.
     */
    private void clearEditForm() {
        CHost.setText("");
        CEvent.setText("");
        CVenue.setSelectedIndex(0);
        CDate.setText("MM/DD/YYYY");
        CFrom.setSelectedIndex(0);
        CTo.setSelectedIndex(0);
        
        selectedPendingBookingId = -1; // Clear selection
        
        // Disable buttons
        Approved.setEnabled(false);
        Disapproved.setEnabled(false);
        Change.setEnabled(false);
    }


    /**
     * 4. NEW DATA-LOADING METHODS
     */
    
    // Populate the CVenue (edit) dropdown
    private void populateRoomComboBox() {
        CVenue.removeAllItems(); // Clear existing items
        CVenue.addItem("-- --"); // Add the placeholder first
        
        roomList = roomDAO.getAllRooms();
        for (Room room : roomList) {
            CVenue.addItem(room.getRoomName());
        }
    }
    
    // Loads PENDING requests into 'Request' table
    private void loadPendingRequests() {
        DefaultTableModel model = bookingDAO.getBookingsTableModel(BookingStatus.Pending);
        Request.setModel(model);
        
        // Set up sorter for Search3
        requestSorter = new TableRowSorter<>(model);
        Request.setRowSorter(requestSorter);
        
        // Re-hide the ID column (index 0) after loading
        if (Request.getColumnCount() > 0) {
            Request.getColumnModel().getColumn(0).setMinWidth(0);
            Request.getColumnModel().getColumn(0).setMaxWidth(0);
            Request.getColumnModel().getColumn(0).setWidth(0);
        }

        clearEditForm(); // Also clears selection and disables buttons
    }

    // Loads APPROVED requests into 'Published' table
    private void loadApprovedBookings() {
        DefaultTableModel model = bookingDAO.getBookingsTableModel(BookingStatus.Approved);
        Published.setModel(model);
        
        // Set up sorter for Search1
        publishedSorter = new TableRowSorter<>(model);
        Published.setRowSorter(publishedSorter);

        // Re-hide the ID column
        if (Published.getColumnCount() > 0) {
            Published.getColumnModel().getColumn(0).setMinWidth(0);
            Published.getColumnModel().getColumn(0).setMaxWidth(0);
            Published.getColumnModel().getColumn(0).setWidth(0);
        }
    }

    // Loads Student/Faculty list into 'TeamList' table
    public void loadUserList() { // <-- Made PUBLIC
        DefaultTableModel model = userDAO.getUsersTableModel();
        TeamList.setModel(model);
        
        // Set up sorter for Search2
        teamListSorter = new TableRowSorter<>(model);
        TeamList.setRowSorter(teamListSorter);
        
        // Re-hide the ID column
        if (TeamList.getColumnCount() > 0) {
            TeamList.getColumnModel().getColumn(0).setMinWidth(0);
            TeamList.getColumnModel().getColumn(0).setMaxWidth(0);
            TeamList.getColumnModel().getColumn(0).setWidth(0);
        }
    }
    
    // Helper method for all search bars
    private void filterTable(JTable table, TableRowSorter<DefaultTableModel> sorter, String query) {
        if (sorter == null) return; // Safety check
        if (query.isEmpty() || query.equals("Search")) {
            sorter.setRowFilter(null);
        } else {
            // (?i) makes the filter case-insensitive
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }


    /**
     * 5. UPDATED ACTION LISTENERS
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        kGradientPanel1 = new keeptoo.KGradientPanel();
        Home = new javax.swing.JButton();
        Booking = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        Panel = new javax.swing.JPanel();
        Windows1 = new javax.swing.JPanel();
        Purple = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        WelcomeMessage = new javax.swing.JLabel();
        TablePanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        Published = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        Search1 = new javax.swing.JTextField();
        Team = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TeamList = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        Search2 = new javax.swing.JTextField();
        Add = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        Remove = new javax.swing.JButton();
        Sort = new javax.swing.JComboBox<>();
        kGradientPanel2 = new keeptoo.KGradientPanel();
        jLabel4 = new javax.swing.JLabel();
        Bookings = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        Request = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        Search3 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        CHost = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        CEvent = new javax.swing.JTextField();
        CDate = new javax.swing.JTextField();
        CVenue = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        CFrom = new javax.swing.JComboBox<>();
        CTo = new javax.swing.JComboBox<>();
        Change = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        Approved = new javax.swing.JButton();
        Disapproved = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent evt) {
                formWindowClosed(evt);
            }
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        kGradientPanel1.setkEndColor(new java.awt.Color(0, 0, 0));
        kGradientPanel1.setkGradientFocus(200);
        kGradientPanel1.setkStartColor(new java.awt.Color(51, 153, 255));

        Home.setBackground(new java.awt.Color(255, 222, 89));
        Home.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Home.setText("Home");
        Home.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                HomeActionPerformed(evt);
            }
        });

        Booking.setBackground(new java.awt.Color(255, 222, 89));
        Booking.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Booking.setText("Booking");
        Booking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BookingActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        // jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Logout(4).png"))); // NOI18N
        jLabel1.setText("Logout");
        jLabel1.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                jLabel1AncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(255, 222, 89));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setText("List of Users");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("_____________________");

        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("_____________________");

        javax.swing.GroupLayout kGradientPanel1Layout = new javax.swing.GroupLayout(kGradientPanel1);
        kGradientPanel1.setLayout(kGradientPanel1Layout);
        kGradientPanel1Layout.setHorizontalGroup(
            kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(Home, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                        .addComponent(Booking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel19))
                .addContainerGap(11, Short.MAX_VALUE))
        );
        kGradientPanel1Layout.setVerticalGroup(
            kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel1Layout.createSequentialGroup()
                .addGap(158, 158, 158)
                .addComponent(Home, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(8, 8, 8)
                .addComponent(Booking, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addGap(9, 9, 9)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 192, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        kGradientPanel1Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {Booking, Home});

        getContentPane().add(kGradientPanel1, java.awt.BorderLayout.LINE_START);

        Panel.setLayout(new java.awt.CardLayout());

        Purple.setBackground(new java.awt.Color(255, 255, 255));
        Purple.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("WELCOME,");
        Purple.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 20, 340, -1));

        // jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Welcome.gif"))); // NOI18N
        Purple.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 10, 330, 180));

        // jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Logo_L.png"))); // NOI18N
        Purple.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 180, 40));

        WelcomeMessage.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        WelcomeMessage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        WelcomeMessage.setText("Organizer");
        Purple.add(WelcomeMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 70, 340, 40));

        TablePanel.setBackground(new java.awt.Color(255, 255, 255));

        Published.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Host", "Event", "Venue", "Date", "From", "To"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(Published);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("On Going Events");

        // jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/search.png"))); // NOI18N

        Search1.setText("Search");
        Search1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Search1MouseClicked(evt);
            }
        });
        Search1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Search1KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout TablePanelLayout = new javax.swing.GroupLayout(TablePanel);
        TablePanel.setLayout(TablePanelLayout);
        TablePanelLayout.setHorizontalGroup(
            TablePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TablePanelLayout.createSequentialGroup()
                .addGroup(TablePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TablePanelLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search1, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(TablePanelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1)))
                .addContainerGap())
        );
        TablePanelLayout.setVerticalGroup(
            TablePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TablePanelLayout.createSequentialGroup()
                .addGroup(TablePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(TablePanelLayout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel5))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TablePanelLayout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(TablePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Search1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 275, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout Windows1Layout = new javax.swing.GroupLayout(Windows1);
        Windows1.setLayout(Windows1Layout);
        Windows1Layout.setHorizontalGroup(
            Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(TablePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Purple, javax.swing.GroupLayout.DEFAULT_SIZE, 788, Short.MAX_VALUE))
                .addContainerGap())
        );
        Windows1Layout.setVerticalGroup(
            Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Purple, javax.swing.GroupLayout.DEFAULT_SIZE, 196, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(TablePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        Panel.add(Windows1, "card2");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        TeamList.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Username", "Password", "Role"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(TeamList);

        // jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/search.png"))); // NOI18N

        Search2.setText("Search");
        Search2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Search2MouseClicked(evt);
            }
        });
        Search2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Search2ActionPerformed(evt);
            }
        });
        Search2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Search2KeyReleased(evt);
            }
        });

        Add.setBackground(new java.awt.Color(0, 204, 255));
        Add.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Add.setForeground(new java.awt.Color(255, 255, 255));
        Add.setText(" Add");
        Add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddActionPerformed(evt);
            }
        });

        // jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/plus3.gif"))); // NOI18N

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel20.setText("User Management");

        Remove.setBackground(new java.awt.Color(255, 102, 102));
        Remove.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Remove.setForeground(new java.awt.Color(255, 255, 255));
        Remove.setText("Remove");
        Remove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RemoveActionPerformed(evt);
            }
        });

        Sort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Student", "Faculty" }));
        Sort.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SortActionPerformed(evt);
            }
        });

        kGradientPanel2.setkEndColor(new java.awt.Color(0, 0, 0));
        kGradientPanel2.setkGradientFocus(1000);
        kGradientPanel2.setkStartColor(new java.awt.Color(51, 153, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("List of Users");

        javax.swing.GroupLayout kGradientPanel2Layout = new javax.swing.GroupLayout(kGradientPanel2);
        kGradientPanel2.setLayout(kGradientPanel2Layout);
        kGradientPanel2Layout.setHorizontalGroup(
            kGradientPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        kGradientPanel2Layout.setVerticalGroup(
            kGradientPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, kGradientPanel2Layout.createSequentialGroup()
                .addGap(0, 1, Short.MAX_VALUE)
                .addComponent(jLabel4))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 776, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(kGradientPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(Sort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel16)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Add)
                                .addGap(41, 41, 41)
                                .addComponent(Remove, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel20)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(Search2, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );

        jPanel1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {Add, Remove});

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Search2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(kGradientPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(Sort, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(Remove, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(Add, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 398, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel1Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {Add, Remove});

        javax.swing.GroupLayout TeamLayout = new javax.swing.GroupLayout(Team);
        Team.setLayout(TeamLayout);
        TeamLayout.setHorizontalGroup(
            TeamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TeamLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        TeamLayout.setVerticalGroup(
            TeamLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(TeamLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        Panel.add(Team, "card3");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        Request.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Host", "Event", "Venue", "Date", "From", "To"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(Request);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Book Request");

        Search3.setText("Search");
        Search3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Search3MouseClicked(evt);
            }
        });
        Search3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Search3KeyReleased(evt);
            }
        });

        // jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/search.png"))); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 776, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search3, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(Search3, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(3, 3, 3))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(11, 11, 11))
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel11.setText("Host :");

        CHost.setEnabled(false);

        jLabel12.setText("Event :");

        CEvent.setEnabled(false);
        CEvent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CEventActionPerformed(evt);
            }
        });

        jLabel13.setText("Venue :");

        CDate.setText("MM/DD/YYYY");
        CDate.setEnabled(false);

        CVenue.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- --" }));
        CVenue.setEnabled(false);

        jLabel14.setText("Date :");

        jLabel15.setText("Time : ");

        CFrom.setEditable(true); // <-- MODIFIED
        CFrom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- From --", "7:00 AM", "7:30 AM", "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM", "3:00 PM", "3:30 PM", "4:00 PM", "4:30 PM", "5:00 PM", "5:30 PM", "6:00 PM", "6:30 PM", "7:00 PM" }));
        CFrom.setEnabled(false);

        CTo.setEditable(true); // <-- MODIFIED
        CTo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- To --", "7:00 AM", "7:30 AM", "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM", "3:00 PM", "3:30 PM", "4:00 PM", "4:30 PM", "5:00 PM", "5:30 PM", "6:00 PM", "6:30 PM", "7:00 PM" }));
        CTo.setEnabled(false);

        Change.setBackground(new java.awt.Color(0, 204, 255));
        Change.setForeground(new java.awt.Color(255, 255, 255));
        Change.setText("Change");
        Change.setEnabled(false);
        Change.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChangeActionPerformed(evt);
            }
        });

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel18.setText("Edit Information");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11)
                            .addComponent(jLabel12))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(CHost, javax.swing.GroupLayout.DEFAULT_SIZE, 203, Short.MAX_VALUE)
                            .addComponent(CEvent))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(CDate))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel15)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(CFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(CTo, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(Change, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(CVenue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(127, Short.MAX_VALUE))
        );

        jPanel3Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {CEvent, CHost, CVenue});

        jPanel3Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {CFrom, CTo});

        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(CHost, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14)
                    .addComponent(CDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(CFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(CTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12)
                        .addComponent(CEvent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel15)))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel13)
                        .addComponent(CVenue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(Change))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel3Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {CDate, CEvent, CHost, CVenue, Change});

        jPanel3Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {CFrom, CTo});

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        Approved.setBackground(new java.awt.Color(102, 255, 102));
        Approved.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Approved.setText("Approved");
        Approved.setEnabled(false);
        Approved.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ApprovedActionPerformed(evt);
            }
        });

        Disapproved.setBackground(new java.awt.Color(255, 102, 102));
        Disapproved.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Disapproved.setText("Disapproved");
        Disapproved.setEnabled(false);
        Disapproved.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DisapprovedActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Disapproved, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Approved, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {Approved, Disapproved});

        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(Approved)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Disapproved, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(67, Short.MAX_VALUE))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {Approved, Disapproved});

        javax.swing.GroupLayout BookingsLayout = new javax.swing.GroupLayout(Bookings);
        Bookings.setLayout(BookingsLayout);
        BookingsLayout.setHorizontalGroup(
            BookingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BookingsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(BookingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(BookingsLayout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        BookingsLayout.setVerticalGroup(
            BookingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BookingsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 321, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BookingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        Panel.add(Bookings, "card4");

        getContentPane().add(Panel, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>                        

    // --- LOGOUT ---
    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {                                     
        int a = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            new Login().setVisible(true);
            this.dispose();
        }
    }                                    

    // --- PANEL SWITCHING ---
    private void HomeActionPerformed(java.awt.event.ActionEvent evt) {                                     
        Panel.removeAll();
        Panel.add(Windows1);
        Panel.repaint();
        Panel.revalidate();
    }                                    

    private void BookingActionPerformed(java.awt.event.ActionEvent evt) {                                        
        Panel.removeAll();
        Panel.add(Bookings);
        Panel.repaint();
        Panel.revalidate();
        
        // Also enable the edit fields when switching to this panel
        CHost.setEnabled(true);
        CEvent.setEnabled(true);
        CVenue.setEnabled(true);
        CDate.setEnabled(true);
        CFrom.setEnabled(true);
        CTo.setEnabled(true);
        // 'Change' button remains disabled until a row is clicked
    }                                       

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        Panel.removeAll();
        Panel.add(Team);
        Panel.repaint();
        Panel.revalidate();
    }                                        

    // --- "ADD" USER BUTTON ---
    private void AddActionPerformed(java.awt.event.ActionEvent evt) {                                    
        // Open the Register window, passing a reference to this dashboard
        Register registerWindow = new Register(this); // `this` is the AdminDashboard
        registerWindow.setVisible(true);
        // We no longer dispose() here, the Register window will handle it.
    }                                   

    // --- "REMOVE" USER BUTTON ---
    // ** MODIFIED: Added refresh for all tables. **
    private void RemoveActionPerformed(java.awt.event.ActionEvent evt) {                                       
        int selectedRow = TeamList.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Convert view row to model row in case of sorting
        int modelRow = TeamList.convertRowIndexToModel(selectedRow);

        // Get user ID from the hidden first column (index 0)
        int selectedUserId = (int) TeamList.getModel().getValueAt(modelRow, 0);
        String selectedUsername = (String) TeamList.getModel().getValueAt(modelRow, 2);

        int a = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove user '" + selectedUsername + "'?\nAll their bookings will be deleted.", "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (a == 0) { // User clicked YES
            boolean success = userDAO.deleteUser(selectedUserId);

            if (success) {
                JOptionPane.showMessageDialog(this, "User removed successfully. All associated bookings have been deleted.");
                
                // --- FIX: Refresh all tables ---
                loadUserList();         // Refresh the user list
                loadPendingRequests();  // Refresh the pending requests table
                loadApprovedBookings(); // Refresh the on-going events table
                // --- End Fix ---

            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                      

    // --- "APPROVE" BOOKING BUTTON ---
    private void ApprovedActionPerformed(java.awt.event.ActionEvent evt) {                                         
        if (selectedPendingBookingId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request to approve.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // NEW: Ask for optional comment
        String comment = JOptionPane.showInputDialog(this, 
                "Booking will be APPROVED.\nEnter an optional comment (or leave blank):", 
                "Approve Booking", 
                JOptionPane.PLAIN_MESSAGE);
        
        // If user clicks "Cancel", comment is null, but we still proceed.
        if (comment == null) {
            comment = ""; // Treat cancel as no comment
        }

        boolean success = bookingDAO.updateBookingStatus(selectedPendingBookingId, BookingStatus.Approved, comment.isEmpty() ? null : comment);
        
        if (success) {
            JOptionPane.showMessageDialog(this, "Booking Approved.", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadPendingRequests(); // Refresh pending table
            loadApprovedBookings(); // Refresh approved table
        } else {
            // This now fails if there's a conflict
            JOptionPane.showMessageDialog(this, "Failed to approve booking. This is likely due to a new scheduling conflict.", "Conflict or Error", JOptionPane.ERROR_MESSAGE);
            // Refresh lists anyway, as it might have been auto-rejected
            loadPendingRequests();
            loadApprovedBookings();
        }
    }                                        

    // --- "DISAPPROVE" BOOKING BUTTON ---
    private void DisapprovedActionPerformed(java.awt.event.ActionEvent evt) {                                            
        if (selectedPendingBookingId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request to disapprove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // NEW: Make comment mandatory
        String reason = "";
        while (reason.isEmpty()) {
            reason = JOptionPane.showInputDialog(this, 
                    "Please enter a mandatory reason for disapproval:", 
                    "Disapprove Booking", 
                    JOptionPane.WARNING_MESSAGE);

            if (reason == null) {
                return; // User cancelled
            }
            if (reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "A reason is required to disapprove.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        boolean success = bookingDAO.updateBookingStatus(selectedPendingBookingId, BookingStatus.Rejected, reason);
        if (success) {
            JOptionPane.showMessageDialog(this, "Booking Disapproved.", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadPendingRequests(); // Refresh pending table
        } else {
            JOptionPane.showMessageDialog(this, "Failed to disapprove booking.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }                                           

    // --- SEARCH BARS ---
    private void Search1MouseClicked(java.awt.event.MouseEvent evt) {                                     
        if (Search1.getText().equals("Search")) {
            Search1.setText("");
        }
    }                                    

    private void Search1KeyReleased(java.awt.event.KeyEvent evt) {                                    
        filterTable(Published, publishedSorter, Search1.getText());
    }                                   

    private void Search2MouseClicked(java.awt.event.MouseEvent evt) {                                     
         if (Search2.getText().equals("Search")) {
            Search2.setText("");
        }
    }                                    

    private void Search2KeyReleased(java.awt.event.KeyEvent evt) {                                    
        filterTable(TeamList, teamListSorter, Search2.getText());
    }                                   

    private void Search3MouseClicked(java.awt.event.MouseEvent evt) {                                     
         if (Search3.getText().equals("Search")) {
            Search3.setText("");
        }
    }                                    

    private void Search3KeyReleased(java.awt.event.KeyEvent evt) {                                    
        filterTable(Request, requestSorter, Search3.getText());
    }                                   

    // --- "SORT" DROPDOWN ---
    private void SortActionPerformed(java.awt.event.ActionEvent evt) {                                     
        String selection = (String) Sort.getSelectedItem();
        if (selection.equals("All")) {
            teamListSorter.setRowFilter(null);
        } else {
            // --- FIX: Changed filter column from 2 (Username) to 3 (Role) ---
            teamListSorter.setRowFilter(RowFilter.regexFilter("(?i)" + selection, 3));
        }
    }                                    

    // --- "CHANGE" BOOKING BUTTON (ADMIN EDIT) ---
    private void ChangeActionPerformed(java.awt.event.ActionEvent evt) {                                       
        if (selectedPendingBookingId == -1) {
            JOptionPane.showMessageDialog(this, "No booking is selected for update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // --- 1. Get values from edit form ---
            String host = CHost.getText();
            String event = CEvent.getText();
            String selectedRoomName = (String) CVenue.getSelectedItem();
            String dateStr = CDate.getText();
            String fromTimeStr = (String) CFrom.getSelectedItem();
            String toTimeStr = (String) CTo.getSelectedItem();

            // --- 2. Validation ---
             if (host.isEmpty() || event.isEmpty() || selectedRoomName.equals("-- --") || 
                dateStr.equals("MM/DD/YYYY") || fromTimeStr.equals("-- From --") || toTimeStr.equals("-- To --") ||
                fromTimeStr.isEmpty() || toTimeStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields correctly!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- 3. Get Room ID ---
            Room selectedRoom = roomDAO.getRoomByName(selectedRoomName);
            if (selectedRoom == null) {
                JOptionPane.showMessageDialog(this, "Please select a valid room.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // --- 4. Parse Date and Time ---
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
            timeFormat.setLenient(false); // Strict parsing
            SimpleDateFormat sqlTimeFormat = new SimpleDateFormat("HH:mm:ss");

            java.util.Date parsedDate = dateFormat.parse(dateStr);
            Date sqlDate = new Date(parsedDate.getTime());
            
            java.util.Date parsedStartTime = timeFormat.parse(fromTimeStr.toUpperCase());
            Time sqlStartTime = Time.valueOf(sqlTimeFormat.format(parsedStartTime));
            
            java.util.Date parsedEndTime = timeFormat.parse(toTimeStr.toUpperCase());
            Time sqlEndTime = Time.valueOf(sqlTimeFormat.format(parsedEndTime));

            if (sqlEndTime.before(sqlStartTime) || sqlEndTime.equals(sqlStartTime)) {
                JOptionPane.showMessageDialog(this, "'To' time must be after 'From' time.", "Time Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- 5. Past Date/Time Validation (Same as UserDashboard) ---
            java.util.Date currentDateTime = new java.util.Date();
            java.util.Calendar selectedCal = java.util.Calendar.getInstance();
            selectedCal.setTime(parsedDate);
            java.util.Calendar startTimeCal = java.util.Calendar.getInstance();
            startTimeCal.setTime(parsedStartTime);
            selectedCal.set(java.util.Calendar.HOUR_OF_DAY, startTimeCal.get(java.util.Calendar.HOUR_OF_DAY));
            selectedCal.set(java.util.Calendar.MINUTE, startTimeCal.get(java.util.Calendar.MINUTE));
            selectedCal.set(java.util.Calendar.SECOND, 0);
            java.util.Date selectedStartDateTime = selectedCal.getTime();

            if (selectedStartDateTime.before(currentDateTime)) {
                JOptionPane.showMessageDialog(this, "You cannot change a booking to a date or time that is in the past.", "Date/Time Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- 6. Create Updated Booking Object ---
            // Get the original booking to preserve user_id and status
            Booking originalBooking = bookingDAO.getBookingById(selectedPendingBookingId);
            
            Booking updatedBooking = new Booking(
                originalBooking.getUserId(),
                selectedRoom.getRoomId(),
                host,
                event,
                sqlDate,
                sqlStartTime,
                sqlEndTime
            );
            // IMPORTANT: Set the original booking ID and status
            updatedBooking.setBookingId(selectedPendingBookingId); // Set the ID for the UPDATE query
            updatedBooking.setStatus(originalBooking.getStatus());

            // --- 7. Submit to DAO ---
            boolean success = bookingDAO.updateBooking(updatedBooking);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadPendingRequests(); // Refreshes list and clears form
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update booking.\nThis is likely due to a scheduling conflict.", "Update Conflict", JOptionPane.ERROR_MESSAGE);
            }

        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date or time format.\nPlease use MM/dd/yyyy and hh:mm AM/PM (e.g., 8:15 AM).", "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }                                      

    // --- OTHER UNUSED/AUTO-GENERATED METHODS ---
    private void CEventActionPerformed(java.awt.event.ActionEvent evt) {                                       
        // Not needed
    }                                      

    private void formWindowClosed(java.awt.event.WindowEvent evt) {                                  
        // Not needed
    }                                 

    private void formWindowOpened(java.awt.event.WindowEvent evt) {                                  
        // Not needed
    }                                 

    private void jLabel1AncestorAdded(javax.swing.event.AncestorEvent evt) {                                      
        // Not needed
    }                                     

    private void Search2ActionPerformed(java.awt.event.ActionEvent evt) {                                        
        // Not needed, KeyReleased is used
    }                                       


    // Variables declaration - do not modify                     
    private javax.swing.JButton Add;
    private javax.swing.JButton Approved;
    private javax.swing.JButton Booking;
    private javax.swing.JPanel Bookings;
    private javax.swing.JTextField CDate;
    private javax.swing.JTextField CEvent;
    private javax.swing.JComboBox<String> CFrom;
    private javax.swing.JTextField CHost;
    private javax.swing.JComboBox<String> CTo;
    private javax.swing.JComboBox<String> CVenue;
    private javax.swing.JButton Change;
    private javax.swing.JButton Disapproved;
    private javax.swing.JButton Home;
    private javax.swing.JPanel Panel;
    private javax.swing.JTable Published;
    private javax.swing.JPanel Purple;
    private javax.swing.JButton Remove;
    private javax.swing.JTable Request;
    private javax.swing.JTextField Search1;
    private javax.swing.JTextField Search2;
    private javax.swing.JTextField Search3;
    private javax.swing.JComboBox<String> Sort;
    private javax.swing.JPanel TablePanel;
    private javax.swing.JPanel Team;
    private javax.swing.JTable TeamList;
    private javax.swing.JLabel WelcomeMessage;
    private javax.swing.JPanel Windows1;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private keeptoo.KGradientPanel kGradientPanel1;
    private keeptoo.KGradientPanel kGradientPanel2;
    // End of variables declaration                   
}