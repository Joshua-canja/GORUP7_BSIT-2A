package view;

// 1. NEW IMPORTS
import dao.BookingDAO;
import dao.RoomDAO;
import model.Booking;
import model.BookingStatus;
import model.Room;
import model.UserModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import keeptoo.KGradientPanel; // Assuming you added these libraries
import org.netbeans.lib.awtextra.AbsoluteConstraints; // Assuming you added these libraries
import org.netbeans.lib.awtextra.AbsoluteLayout; // Assuming you added these libraries
import java.awt.event.MouseAdapter; // <-- NEW
import java.awt.event.MouseEvent; // <-- NEW
import java.text.ParseException; // <-- NEW
import java.util.ArrayList; // <-- NEW
import java.util.Arrays; // <-- NEW
import javax.swing.ListSelectionModel; // <-- IMPORT ADDED HERE

/**
 * REFACTORED User class.
 * **MODIFIED: Home button now refreshes the Approved Bookings list.**
 * **MODIFIED: Time dropdowns are now editable.**
 */
public class UserDashboard extends javax.swing.JFrame {

    // 2. CLASS VARIABLES
    private UserModel currentUser; 
    private BookingDAO bookingDAO;
    private RoomDAO roomDAO;
    private List<Room> roomList; 
    
    // Sorters for your search bars
    private TableRowSorter<DefaultTableModel> publishedSorter;
    private TableRowSorter<DefaultTableModel> pendingSorter;

    /**
     * 3. NEW CONSTRUCTOR
     * This constructor now takes a UserModel object.
     */
    public UserDashboard(UserModel user) {
        initComponents(); // This is your original design method
        this.currentUser = user;
        this.bookingDAO = new BookingDAO();
        this.roomDAO = new RoomDAO();

        // Set welcome message
        name.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        name.setText(user.getFullName());

        // Load data from database
        populateRoomComboBox();
        loadApprovedBookings();
        loadMyPendingBookings();
        loadMyNotificationBookings();

        // Set default panel to Home
        Panel.removeAll();
        Panel.add(Windows1);
        Panel.repaint();
        Panel.revalidate();
        
        // --- NEW: Add click listener to Notification table (jTable1) ---
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = jTable1.getSelectedRow();
                if (selectedRow == -1) return;

                // Convert view row to model row in case of sorting
                int modelRow = jTable1.convertRowIndexToModel(selectedRow);

                // Get the comment from the last column (index 7)
                String status = (String) jTable1.getModel().getValueAt(modelRow, 6);
                String comment = (String) jTable1.getModel().getValueAt(modelRow, 7);

                if (comment == null || comment.isEmpty()) {
                    if (status.equals("Pending")) {
                         JOptionPane.showMessageDialog(UserDashboard.this, "This booking is still pending and has no comments.", "Booking Pending", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                         JOptionPane.showMessageDialog(UserDashboard.this, "The admin did not leave a comment for this booking.", "No Comment", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    // Show the comment in a popup
                    JOptionPane.showMessageDialog(UserDashboard.this, "Admin Comment: \n" + comment, "Booking " + status, JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        // --- NEW: Add Calendar popup to Date field ---
        Date.setEditable(false); // Make text field non-editable
        Date.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Open the calendar dialog
                CalendarDialog dialog = new CalendarDialog(UserDashboard.this, Date);
                dialog.setVisible(true); // This will block until the dialog is closed
            }
        });
        
        // --- NEW: Make time dropdowns editable ---
        From.setEditable(true);
        To.setEditable(true);
    }
    
    /**
     * 4. NEW DATA-LOADING METHODS
     */
    
    // New method to fill your room dropdown (Venue)
    private void populateRoomComboBox() {
        Venue.removeAllItems(); // Clear existing items
        // Add the placeholder first
        Venue.addItem("-- --");
        
        roomList = roomDAO.getAllRooms();
        for (Room room : roomList) {
            Venue.addItem(room.getRoomName());
        }
    }

    // Loads "Published" events (for all users) into 'Published' table
    private void loadApprovedBookings() {
        DefaultTableModel model = bookingDAO.getBookingsTableModel(BookingStatus.Approved);
        Published.setModel(model);
        
        // Set up the sorter for the search bar
        publishedSorter = new TableRowSorter<>(model);
        Published.setRowSorter(publishedSorter);

        // Hide the ID column
        if (Published.getColumnCount() > 0) {
            Published.getColumnModel().getColumn(0).setMinWidth(0);
            Published.getColumnModel().getColumn(0).setMaxWidth(0);
            Published.getColumnModel().getColumn(0).setWidth(0);
        }
    }
    
    // Loads *this user's* PENDING bookings into 'Pending' table
    private void loadMyPendingBookings() {
        DefaultTableModel model = bookingDAO.getBookingsByUserAndStatus(currentUser.getUserId(), BookingStatus.Pending);
        Pending.setModel(model);
        
        // Set up the sorter for the search bar
        pendingSorter = new TableRowSorter<>(model);
        Pending.setRowSorter(pendingSorter);
        
        // Hide the ID column
        if (Pending.getColumnCount() > 0) {
            Pending.getColumnModel().getColumn(0).setMinWidth(0);
            Pending.getColumnModel().getColumn(0).setMaxWidth(0);
            Pending.getColumnModel().getColumn(0).setWidth(0);
        }
    }
    
    // Loads *all* this user's bookings (all statuses) into 'jTable1' (Notification table)
    private void loadMyNotificationBookings() {
        DefaultTableModel model = bookingDAO.getBookingsByUser(currentUser.getUserId());
        jTable1.setModel(model);
    }

    // Helper method for search bars
    private void filterTable(TableRowSorter<DefaultTableModel> sorter, String query) {
        if (query.isEmpty() || query.equals("Search")) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }
    
    // Helper method to clear the booking form
    private void clearFormFields() {
        Host.setText("");
        Event.setText("");
        Venue.setSelectedIndex(0); // Reset to "-- --"
        Date.setText("MM/DD/YYYY");
        From.setSelectedIndex(0); // Reset to "-- From --"
        To.setSelectedIndex(0); // Reset to "-- To --"
    }
    

    /**
     * 5. YOUR FULL initComponents() METHOD
     * IMAGE LOADING LINES ARE NOW COMMENTED OUT.
     * Time dropdowns (From, To) set to editable.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        kGradientPanel1 = new keeptoo.KGradientPanel();
        Home = new javax.swing.JButton();
        Message = new javax.swing.JButton();
        Notification = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        Panel = new javax.swing.JPanel();
        Windows1 = new javax.swing.JPanel();
        Orange = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        name = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        Published = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        Search1 = new javax.swing.JTextField();
        Windows2 = new javax.swing.JPanel();
        EventAdd = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        Pending = new javax.swing.JTable();
        Search2 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        Host = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        Event = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        Venue = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        Date = new javax.swing.JTextField();
        From = new javax.swing.JComboBox<>();
        To = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        Windows3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jCheckBox1 = new javax.swing.JCheckBox();
        jLabel2 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();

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

        Message.setBackground(new java.awt.Color(255, 222, 89));
        Message.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Message.setText("Reservation");
        Message.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MessageActionPerformed(evt);
            }
        });

        Notification.setBackground(new java.awt.Color(255, 222, 89));
        Notification.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Notification.setText("Notification");
        Notification.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NotificationActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        // jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Logout(4).png"))); // NOI18N <-- REMOVED
        jLabel7.setText("Logout");
        jLabel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel7MouseClicked(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("_______________________");

        jLabel14.setBackground(new java.awt.Color(255, 255, 255));
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("_______________________");

        javax.swing.GroupLayout kGradientPanel1Layout = new javax.swing.GroupLayout(kGradientPanel1);
        kGradientPanel1.setLayout(kGradientPanel1Layout);
        kGradientPanel1Layout.setHorizontalGroup(
            kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel1Layout.createSequentialGroup()
                .addGroup(kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, kGradientPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel1))
                    .addGroup(kGradientPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, kGradientPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jLabel14))
                            .addGroup(kGradientPanel1Layout.createSequentialGroup()
                                .addGroup(kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(Home, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(Message, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(Notification, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );

        kGradientPanel1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {Home, Message, Notification});

        kGradientPanel1Layout.setVerticalGroup(
            kGradientPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel1Layout.createSequentialGroup()
                .addGap(159, 159, 159)
                .addComponent(Home, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Message)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Notification)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 188, Short.MAX_VALUE)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        kGradientPanel1Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {Home, Message, Notification});

        getContentPane().add(kGradientPanel1, java.awt.BorderLayout.LINE_START);

        Panel.setLayout(new java.awt.CardLayout());

        Orange.setBackground(new java.awt.Color(255, 255, 255));
        Orange.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        // jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Welcome.gif"))); // NOI18N <-- REMOVED
        Orange.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 0, 350, 200));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("WELCOME,");
        Orange.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 20, 340, -1));

        name.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        name.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        name.setText("User");
        Orange.add(name, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 70, 340, -1));

        // jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Logo_L.png"))); // NOI18N <-- REMOVED
        Orange.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 150, 40));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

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

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("On Going Events");

        // jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/search.png"))); // NOI18N <-- REMOVED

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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 296, Short.MAX_VALUE)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search1, javax.swing.GroupLayout.PREFERRED_SIZE, 299, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5)
                    .addComponent(Search1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 297, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout Windows1Layout = new javax.swing.GroupLayout(Windows1);
        Windows1.setLayout(Windows1Layout);
        Windows1Layout.setHorizontalGroup(
            Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Orange, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        Windows1Layout.setVerticalGroup(
            Windows1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Orange, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        Panel.add(Windows1, "c1");

        EventAdd.setBackground(new java.awt.Color(255, 255, 255));

        Pending.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(Pending);

        Search2.setText("Search");
        Search2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Search2MouseClicked(evt);
            }
        });
        Search2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Search2KeyReleased(evt);
            }
        });

        // jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/search.png"))); // NOI18N <-- REMOVED

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setText("PENDING EVENTS");

        javax.swing.GroupLayout EventAddLayout = new javax.swing.GroupLayout(EventAdd);
        EventAdd.setLayout(EventAddLayout);
        EventAddLayout.setHorizontalGroup(
            EventAddLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EventAddLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(EventAddLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 778, Short.MAX_VALUE)
                    .addGroup(EventAddLayout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Search2, javax.swing.GroupLayout.PREFERRED_SIZE, 321, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        EventAddLayout.setVerticalGroup(
            EventAddLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, EventAddLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(EventAddLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                    .addComponent(Search2, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 295, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setForeground(new java.awt.Color(255, 255, 255));

        jLabel9.setText("Host : ");

        jLabel10.setText("Event :");

        jLabel11.setText("Venue :");

        Venue.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- --" }));

        jLabel12.setText("Date : ");

        Date.setText("MM/DD/YYYY");

        From.setEditable(true); // <-- MODIFIED
        From.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- From --", "7:00 AM", "7:30 AM", "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM", "3:00 PM", "3:30 PM", "4:00 PM", "4:30 PM", "5:00 PM", "5:30 PM", "6:00 PM", "6:30 PM", "7:00 PM" }));

        To.setEditable(true); // <-- MODIFIED
        To.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- To --", "7:00 AM", "7:30 AM", "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "2:00 PM", "2:30 PM", "3:00 PM", "3:30 PM", "4:00 PM", "4:30 PM", "5:00 PM", "5:30 PM", "6:00 PM", "6:30 PM", "7:00 PM" }));

        jLabel13.setText("Time :");

        jButton2.setBackground(new java.awt.Color(0, 204, 255));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Submit");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton5.setText("Clear");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel10)
                    .addComponent(jLabel9)
                    .addComponent(Host)
                    .addComponent(Event, javax.swing.GroupLayout.DEFAULT_SIZE, 229, Short.MAX_VALUE))
                .addGap(37, 37, 37)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Date, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Venue, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addGap(42, 42, 42)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(From, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(To, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(24, 24, 24))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {Date, Event, Host, Venue});

        jPanel4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {From, To});

        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel9)
                    .addComponent(jLabel13))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Venue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Host, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(From, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(To, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGap(17, 17, 17)
                            .addComponent(jLabel12))
                        .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING))
                    .addComponent(jButton5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Event, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Date, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {Date, Event, Host, Venue});

        javax.swing.GroupLayout Windows2Layout = new javax.swing.GroupLayout(Windows2);
        Windows2.setLayout(Windows2Layout);
        Windows2Layout.setHorizontalGroup(
            Windows2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(Windows2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(EventAdd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        Windows2Layout.setVerticalGroup(
            Windows2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Windows2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(EventAdd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        Panel.add(Windows2, "c2");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Host", "Event", "Venue", "Date", "From", "To", "Status"
            }
        ));
        jScrollPane3.setViewportView(jTable1);

        jButton1.setBackground(new java.awt.Color(51, 204, 255));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Mark as read");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jCheckBox1.setBackground(new java.awt.Color(255, 255, 255));
        jCheckBox1.setText("Select All");
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });

        // jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/7.png"))); // NOI18N <-- REMOVED

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel16.setText("NOTIFICATION");

        jLabel18.setBackground(new java.awt.Color(204, 204, 204));
        jLabel18.setForeground(new java.awt.Color(204, 204, 204));
        jLabel18.setText("_______________________________________________________________________________________________________________");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 778, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jCheckBox1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel18))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel18)
                        .addGap(13, 13, 13)
                        .addComponent(jCheckBox1)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 354, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout Windows3Layout = new javax.swing.GroupLayout(Windows3);
        Windows3.setLayout(Windows3Layout);
        Windows3Layout.setHorizontalGroup(
            Windows3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        Windows3Layout.setVerticalGroup(
            Windows3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Windows3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        Panel.add(Windows3, "card4");

        getContentPane().add(Panel, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>                        

    // --- MODIFIED ACTION LISTENERS ---
    
    private void HomeActionPerformed(java.awt.event.ActionEvent evt) {                                     
        // --- FIX: Refresh data when "Home" is clicked ---
        loadApprovedBookings(); 
        // --- End Fix ---
        
        Panel.removeAll();
        Panel.add(Windows1);
        Panel.repaint();
        Panel.revalidate();    
    }                                    

    private void jLabel7MouseClicked(java.awt.event.MouseEvent evt) {                                     
        // MODIFIED: Replaced old logout with new
        int a = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            new Login().setVisible(true);
            this.dispose();
        }
    }                                    

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // This is the "Clear" button.
        clearFormFields();
    }                                        

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        // --- THIS IS THE "SUBMIT" BUTTON ---
        // MODIFIED: Replaced all JSON logic with Database logic.
        
        try {
            // --- 1. Get values from form fields ---
            String host = Host.getText();
            String event = Event.getText();
            String selectedRoomName = (String) Venue.getSelectedItem();
            String dateStr = Date.getText(); // e.g., "MM/dd/yyyy"
            String fromTimeStr = (String) From.getSelectedItem(); // e.g., "7:00 AM" or "8:15 AM"
            String toTimeStr = (String) To.getSelectedItem();   // e.g., "7:30 AM" or "9:00 AM"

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
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a"); // e.g., "08:00 AM" or "8:15 AM"
            timeFormat.setLenient(false); // Strict parsing
            SimpleDateFormat sqlTimeFormat = new SimpleDateFormat("HH:mm:ss"); // 24-hour
            
            java.util.Date parsedDate = dateFormat.parse(dateStr);
            java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());
            
            java.util.Date parsedStartTime = timeFormat.parse(fromTimeStr.toUpperCase());
            Time sqlStartTime = Time.valueOf(sqlTimeFormat.format(parsedStartTime));
            
            java.util.Date parsedEndTime = timeFormat.parse(toTimeStr.toUpperCase());
            Time sqlEndTime = Time.valueOf(sqlTimeFormat.format(parsedEndTime));
            
            // Basic time validation
            if (sqlEndTime.before(sqlStartTime) || sqlEndTime.equals(sqlStartTime)) {
                JOptionPane.showMessageDialog(this, "'To' time must be after 'From' time.", "Time Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // --- 5. Past Date/Time Validation ---
            java.util.Date currentDateTime = new java.util.Date(); // Gets current date and time
            
            // Combine selected date and start time into one Date object
            java.util.Calendar selectedCal = java.util.Calendar.getInstance();
            selectedCal.setTime(parsedDate);
            java.util.Calendar startTimeCal = java.util.Calendar.getInstance();
            startTimeCal.setTime(parsedStartTime);
            
            selectedCal.set(java.util.Calendar.HOUR_OF_DAY, startTimeCal.get(java.util.Calendar.HOUR_OF_DAY));
            selectedCal.set(java.util.Calendar.MINUTE, startTimeCal.get(java.util.Calendar.MINUTE));
            selectedCal.set(java.util.Calendar.SECOND, 0);
            
            java.util.Date selectedStartDateTime = selectedCal.getTime();

            // Check if the selected start time is in the past
            if (selectedStartDateTime.before(currentDateTime)) {
                JOptionPane.showMessageDialog(this, "You cannot book a date or time that is in the past.", "Date/Time Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- 6. Create Booking Object ---
            Booking newBooking = new Booking(
                currentUser.getUserId(),
                selectedRoom.getRoomId(),
                host,
                event,
                sqlDate,
                sqlStartTime,
                sqlEndTime
            );

            // --- 7. Submit to DAO (This replaces your old conflict check) ---
            boolean success = bookingDAO.createBooking(newBooking);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking request submitted successfully! \nIt is now pending approval.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFormFields();
                // Refresh the "My Pending" and "Notification" tables
                loadMyPendingBookings();
                loadMyNotificationBookings();
            } else {
                // This can happen if there's a database error OR A CONFLICT
                JOptionPane.showMessageDialog(this, "Failed to submit booking.\nThis is likely due to a scheduling conflict.", "Booking Conflict", JOptionPane.ERROR_MESSAGE);
            }

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date or time format.\nPlease use MM/dd/yyyy and hh:mm AM/PM (e.g., 8:15 AM).", "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }                                        

    private void formWindowOpened(java.awt.event.WindowEvent evt) {                                  
        // MODIFIED: Removed old JSON logic
    }                                 

    private void formWindowClosed(java.awt.event.WindowEvent evt) {                                  
        // MODIFIED: Removed old JSON logic
    }                                 

    private void Search1KeyReleased(java.awt.event.KeyEvent evt) {                                    
        // MODIFIED: Wired up to new sorter
        filterTable(publishedSorter, Search1.getText());
    }                                   

    private void Search1MouseClicked(java.awt.event.MouseEvent evt) {                                     
        if (Search1.getText().equals("Search")) {
            Search1.setText("");
        }
    }                                    

    private void Search2KeyReleased(java.awt.event.KeyEvent evt) {                                    
        // MODIFIED: Wired up to new sorter
        filterTable(pendingSorter, Search2.getText());
    }                                   

    private void MessageActionPerformed(java.awt.event.ActionEvent evt) {                                        
        Panel.removeAll();
        Panel.add(Windows2);
        Panel.repaint();
        Panel.revalidate();
    }                                       

    private void NotificationActionPerformed(java.awt.event.ActionEvent evt) {                                             
        // --- NEW: Refresh notification list when tab is clicked ---
        loadMyNotificationBookings();
        // --- End New ---
        
        Panel.removeAll();
        Panel.add(Windows3);
        Panel.repaint();
        Panel.revalidate();
    }                                            

    // --- Search2 Mouse Click (from your components) ---
    private void Search2MouseClicked(java.awt.event.MouseEvent evt) {                                     
        if (Search2.getText().equals("Search")) {
            Search2.setText("");
        }
    }                                    

    // --- "Mark as read" button ---
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        ArrayList<Integer> rowsToRemove = new ArrayList<>();
        
        // Find selected rows (or all if "Select All" is checked)
        if (jCheckBox1.isSelected()) {
            for (int i = 0; i < model.getRowCount(); i++) {
                rowsToRemove.add(i);
            }
        } else {
            int[] selectedRows = jTable1.getSelectedRows();
            for (int row : selectedRows) {
                rowsToRemove.add(jTable1.convertRowIndexToModel(row));
            }
        }

        if (rowsToRemove.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select notifications to mark as read.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Remove rows from the model in reverse order to avoid index issues
        // We must sort the list in descending order first
        rowsToRemove.sort(java.util.Collections.reverseOrder());
        for (int row : rowsToRemove) {
            model.removeRow(row);
        }
        
        // Uncheck "Select All"
        jCheckBox1.setSelected(false);
        JOptionPane.showMessageDialog(this, "Notifications cleared from view.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }                                        

    // --- "Select All" checkbox ---
    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {                                           
        if (jCheckBox1.isSelected()) {
            jTable1.selectAll();
        } else {
            jTable1.clearSelection();
        }
    }                                          
    
    
    /**
     * 6. YOUR FULL VARIABLE DECLARATIONS
     * This is the block you provided.
     */
    // Variables declaration - do not modify                     
    private javax.swing.JTextField Date;
    private javax.swing.JTextField Event;
    private javax.swing.JPanel EventAdd;
    private javax.swing.JComboBox<String> From;
    private javax.swing.JButton Home;
    private javax.swing.JTextField Host;
    private javax.swing.JButton Message;
    private javax.swing.JButton Notification;
    private javax.swing.JPanel Orange;
    private javax.swing.JPanel Panel;
    private javax.swing.JTable Pending;
    private javax.swing.JTable Published;
    private javax.swing.JTextField Search1;
    private javax.swing.JTextField Search2;
    private javax.swing.JComboBox<String> To;
    private javax.swing.JComboBox<String> Venue;
    private javax.swing.JPanel Windows1;
    private javax.swing.JPanel Windows2;
    private javax.swing.JPanel Windows3;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton5;
    private javax.swing.JCheckBox jCheckBox1;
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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private keeptoo.KGradientPanel kGradientPanel1;
    private javax.swing.JLabel name;
    // End of variables declaration                   
}