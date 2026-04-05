import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UserGUI extends JFrame {

    private JTable searchTable;
    private DefaultTableModel searchModel;

    private String username; 

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private DefaultTableModel booksModel;

    private DefaultTableModel borrowedModel;

    public UserGUI(String username) {
        this.username = username;
        setTitle("Library Management System - User Panel");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 242, 245));
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        booksModel = new DefaultTableModel(
        new String[]{"Book ID","Title","Author","Price","Quantity"},0);

        searchModel = new DefaultTableModel(
        new String[]{"Book ID","Title","Author","Price","Quantity"},0);

        borrowedModel = new DefaultTableModel();

        mainPanel.add(createMenuPanel(), "menu");
        mainPanel.add(createSearchPanel(), "search");
        mainPanel.add(createBorrowPanel(), "borrow");
        mainPanel.add(createReturnPanel(), "return");
        mainPanel.add(createViewAllPanel(), "viewAll");
        mainPanel.add(createMyBorrowedPanel(), "myBorrowed");

        add(mainPanel);
        cardLayout.show(mainPanel, "menu");
        setVisible(true);
    }

    // ===== HEADER =====
    private JPanel createHeaderBar(String titleText) {

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(new Color(63, 81, 181));
    header.setPreferredSize(new Dimension(0, 80));

    JLabel title = new JLabel(titleText, JLabel.CENTER);
    title.setForeground(Color.WHITE);
    title.setFont(new Font("Segoe UI", Font.BOLD, 26));

    JButton logoutBtn = new JButton("Logout");
    logoutBtn.setBackground(new Color(220, 53, 69));
    logoutBtn.setForeground(Color.WHITE);
    logoutBtn.setFocusPainted(false);
    logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));

    logoutBtn.addActionListener(e -> {
        new LoginGUI();
        dispose();
    });

    JPanel rightPanel = new JPanel();
    rightPanel.setOpaque(false);
    rightPanel.add(logoutBtn);

    header.add(title, BorderLayout.CENTER);
    header.add(rightPanel, BorderLayout.EAST);

    return header;
}

    private JButton createMainButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setBackground(new Color(63, 81, 181));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createActionButton(String text) {

    JButton btn = new JButton(text);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    btn.setBackground(new Color(63, 81, 181));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

    btn.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(48, 63, 159));
        }
        public void mouseExited(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(63, 81, 181));
        }
    });

    return btn;
}

    // ===== MENU PANEL =====
    private JPanel createMenuPanel() {

    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(240, 242, 245));

    // 🔥 Top Section (Header + Welcome)
    JPanel topPanel = new JPanel();
    topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
    topPanel.setBackground(new Color(240, 242, 245));

    topPanel.add(createHeaderBar("Welcome, " + username + "!"));

    JLabel welcomeLabel = new JLabel("Library Management System - User Panel");
    welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    welcomeLabel.setForeground(new Color(0, 120, 215));
    welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));

    topPanel.add(welcomeLabel);

    panel.add(topPanel, BorderLayout.NORTH);

    // 🔥 Center Buttons
    JPanel center = new JPanel(new GridLayout(6, 1, 20, 20));
    center.setBorder(BorderFactory.createEmptyBorder(60, 280, 60, 280));
    center.setBackground(new Color(240, 242, 245));

    JButton search = createMainButton("Search Books");
    JButton view = createMainButton("View All Books");
    JButton borrow = createMainButton("Borrow Book");
    JButton returnBook = createMainButton("Return Book");
    JButton myBorrowed = createMainButton("My Borrowed Books");
    JButton back = createMainButton("Back");

    center.add(search);
    center.add(view);
    center.add(borrow);
    center.add(returnBook);
    center.add(myBorrowed);
    center.add(back);

    panel.add(center, BorderLayout.CENTER);

    // 🔥 Button Actions
    search.addActionListener(e -> cardLayout.show(mainPanel, "search"));
    view.addActionListener(e -> { loadBooks(); cardLayout.show(mainPanel, "viewAll"); });
    borrow.addActionListener(e -> { loadBooks(); cardLayout.show(mainPanel, "borrow"); });
    returnBook.addActionListener(e -> { loadMyBorrowedBooks(); cardLayout.show(mainPanel, "return"); });
    myBorrowed.addActionListener(e -> { loadMyBorrowedBooks(); cardLayout.show(mainPanel, "myBorrowed"); });
    back.addActionListener(e -> { new LoginGUI(); dispose(); });

    return panel;
}

    // ===== SEARCH PANEL =====
    private JPanel createSearchPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(createHeaderBar("Search Books"), BorderLayout.NORTH);

    JPanel content = new JPanel(new BorderLayout());
    content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

    JPanel form = createFormCard("Search Book");
    JTextField searchField = new JTextField(20);
    addFormRow(form,"Enter ID / Title / Author:",searchField);

    JButton searchBtn = createActionButton("Search");
    JButton backBtn = createActionButton("Back");

    JPanel row = new JPanel();
    row.add(searchBtn); row.add(backBtn);
    form.add(row);

    content.add(form, BorderLayout.WEST);
    content.add(new JScrollPane(createStyledTable(searchModel)), BorderLayout.CENTER);

    panel.add(content, BorderLayout.CENTER);

    // Common search logic
    Runnable doSearch = () -> {
    LibraryDB.searchBooksToTable(searchField.getText(), searchModel);
};

    searchField.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) { doSearch.run(); }
        @Override
        public void removeUpdate(DocumentEvent e) { doSearch.run(); }
        @Override
        public void changedUpdate(DocumentEvent e) { doSearch.run(); }
    });

    searchBtn.addActionListener(e -> {
    doSearch.run();
});
    searchField.addActionListener(e -> doSearch.run()); // Enter key triggers search
    backBtn.addActionListener(e -> cardLayout.show(mainPanel,"menu"));

    return panel;
}

    // ===== BORROW PANEL =====
    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Borrow Book"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel form = createFormCard("Borrow Book");
        JTextField id = new JTextField();
        addFormRow(form,"Book ID:",id);

        JButton borrowBtn = createActionButton("Borrow");
        JButton backBtn = createActionButton("Back");

        JPanel row = new JPanel();
        row.add(borrowBtn); row.add(backBtn);
        form.add(row);

        content.add(form,BorderLayout.WEST);
        content.add(new JScrollPane(createStyledTable(booksModel)),BorderLayout.CENTER);
        panel.add(content,BorderLayout.CENTER);

        borrowBtn.addActionListener(e->{
    try{
        String msg = LibraryDB.borrowBook(Integer.parseInt(id.getText()), username);
        JOptionPane.showMessageDialog(this, msg);
        loadBooks();
        loadMyBorrowedBooks(); // refresh user table
    }catch(Exception ex){
        JOptionPane.showMessageDialog(this,"Invalid ID!");
    }
});

        backBtn.addActionListener(e->cardLayout.show(mainPanel,"menu"));

        return panel;
    }

    // ===== RETURN PANEL =====
    private JPanel createReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Return Book"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel form = createFormCard("Return Book");
        JTextField id = new JTextField();
        addFormRow(form,"Book ID:",id);

        JButton returnBtn = createActionButton("Return");
        JButton backBtn = createActionButton("Back");

        JPanel row = new JPanel();
        row.add(returnBtn); row.add(backBtn);
        form.add(row);

        content.add(form,BorderLayout.WEST);
        content.add(new JScrollPane(createStyledTable(borrowedModel)),BorderLayout.CENTER);
        panel.add(content,BorderLayout.CENTER);

        returnBtn.addActionListener(e->{
    try{
        String msg = LibraryDB.returnBook(Integer.parseInt(id.getText()), username);
        JOptionPane.showMessageDialog(this,msg);
        loadBooks();
        loadMyBorrowedBooks(); // refresh user table
    }catch(Exception ex){
        JOptionPane.showMessageDialog(this,"Invalid ID!");
    }
});

        backBtn.addActionListener(e->cardLayout.show(mainPanel,"menu"));

        return panel;
    }

    // ===== VIEW ALL =====
    private JPanel createViewAllPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("All Books"),BorderLayout.NORTH);
        panel.add(new JScrollPane(createStyledTable(booksModel)),BorderLayout.CENTER);

        JButton back = createMainButton("Back");
        JPanel bottom = new JPanel();
        bottom.add(back);
        panel.add(bottom,BorderLayout.SOUTH);

        back.addActionListener(e->cardLayout.show(mainPanel,"menu"));

        return panel;
    }

    // ===== MY BORROWED =====
    private JPanel createMyBorrowedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("My Borrowed Books"),BorderLayout.NORTH);
        panel.add(new JScrollPane(createStyledTable(borrowedModel)),BorderLayout.CENTER);

        JButton back = createMainButton("Back");
        JPanel bottom = new JPanel();
        bottom.add(back);
        panel.add(bottom,BorderLayout.SOUTH);

        back.addActionListener(e->cardLayout.show(mainPanel,"menu"));

        return panel;
    }

    // ===== COMMON METHODS =====
    private JPanel createFormCard(String title) {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
    ));
    card.setPreferredSize(new Dimension(340, 420));

    JLabel heading = new JLabel(title);
    heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
    heading.setAlignmentX(Component.CENTER_ALIGNMENT);
    heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

    card.add(heading);

    return card;
}

    private void addFormRow(JPanel card, String label, JComponent field) {

    JPanel row = new JPanel(new BorderLayout(10, 5));
    row.setBackground(Color.WHITE);
    row.setMaximumSize(new Dimension(300, 50));

    JLabel lbl = new JLabel(label);
    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    lbl.setPreferredSize(new Dimension(100, 30));

    field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    field.setPreferredSize(new Dimension(180, 30));

    row.add(lbl, BorderLayout.WEST);
    row.add(field, BorderLayout.CENTER);

    card.add(row);
    card.add(Box.createVerticalStrut(15));
}

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private void loadBooks(){
        booksModel.setRowCount(0);
        booksModel.setColumnIdentifiers(new String[]{
                "Book ID","Title","Author","Price","Quantity"
        });
        LibraryDB.fillBooksTable(booksModel);
    }

    private void loadMyBorrowedBooks(){
    borrowedModel.setRowCount(0);
    borrowedModel.setColumnIdentifiers(new String[]{
            "S.No", "Book ID", "Book Name", "Borrow Date", "Status"
    });
    LibraryDB.fillUserBorrowedWithStatus(username, borrowedModel);
}
}