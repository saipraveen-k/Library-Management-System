import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private DefaultTableModel booksModel;
    private DefaultTableModel usersModel;
    private JTextField addIdField;

    private JTable borrowedTable;
    private DefaultTableModel borrowedModel;

    public AdminGUI() {
        setTitle("Library Management System - Admin Panel");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 242, 245));
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        booksModel = new DefaultTableModel();
        usersModel = new DefaultTableModel();
        borrowedModel = new DefaultTableModel();
        borrowedTable = new JTable(borrowedModel);
        borrowedTable.setRowHeight(28);
        borrowedTable.setAutoCreateRowSorter(true);

        mainPanel.add(createMenuPanel(), "menu");
        mainPanel.add(createAddPanel(), "add");
        mainPanel.add(createDeletePanel(), "delete");
        mainPanel.add(createUpdatePanel(), "update");
        mainPanel.add(createViewAllPanel(), "viewAll");
        mainPanel.add(createBorrowedPanel(), "borrowed");
        mainPanel.add(createUsersPanel(), "users");

        add(mainPanel);
        cardLayout.show(mainPanel, "menu");
        setVisible(true);
    }

    private JPanel createHeaderBar(String titleText) {

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(new Color(30, 144, 255));
    header.setPreferredSize(new Dimension(0, 90));

    JLabel title = new JLabel(titleText, JLabel.CENTER);
    title.setForeground(Color.WHITE);
    title.setFont(new Font("Segoe UI", Font.BOLD, 28));

    JButton logoutBtn = new JButton("Logout");
    logoutBtn.setBackground(new Color(220, 53, 69));
    logoutBtn.setForeground(Color.WHITE);
    logoutBtn.setFocusPainted(false);
    logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    logoutBtn.setPreferredSize(new Dimension(100, 35));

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

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Library Management System - Admin Panel"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(7, 1, 20, 20));
        center.setBorder(BorderFactory.createEmptyBorder(60, 280, 60, 280));

        JButton add = createMainButton("Add New Book");
        JButton delete = createMainButton("Delete Book");
        JButton update = createMainButton("Update Book");
        JButton view = createMainButton("View All Books");
        JButton borrowed = createMainButton("Borrowed & Returned Status");
        JButton users = createMainButton("View Registered Users");
        JButton back = createMainButton("Back");

        center.add(add);
        center.add(delete);
        center.add(update);
        center.add(view);
        center.add(borrowed);
        center.add(users);
        center.add(back);

        panel.add(center, BorderLayout.CENTER);

        add.addActionListener(e -> { loadBooks(); refreshNextId(); cardLayout.show(mainPanel,"add"); });
        delete.addActionListener(e -> { loadBooks(); cardLayout.show(mainPanel,"delete"); });
        update.addActionListener(e -> { loadBooks(); cardLayout.show(mainPanel,"update"); });
        view.addActionListener(e -> { loadBooks(); cardLayout.show(mainPanel,"viewAll"); });
        borrowed.addActionListener(e -> { loadBorrowedBooks(); cardLayout.show(mainPanel,"borrowed"); });
        users.addActionListener(e -> { loadUsers(); cardLayout.show(mainPanel, "users"); });
        back.addActionListener(e -> { new LoginGUI(); dispose(); });

        return panel;
    }

    private JPanel createAddPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Add New Book"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel form = createFormCard("Add New Book");

        addIdField = new JTextField();
        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField price = new JTextField();
        JTextField qty = new JTextField();

        addFormRow(form,"Book ID:",addIdField);
        addFormRow(form,"Title:",title);
        addFormRow(form,"Author:",author);
        addFormRow(form,"Price:",price);
        addFormRow(form,"Quantity:",qty);

        JButton addBtn = createActionButton("Add Book");
        JButton backBtn = createActionButton("Back");

        JPanel row = new JPanel();
        row.add(addBtn); row.add(backBtn);
        form.add(row);

        content.add(form,BorderLayout.WEST);
        content.add(new JScrollPane(createStyledTable(booksModel)),BorderLayout.CENTER);

        panel.add(content,BorderLayout.CENTER);

        addBtn.addActionListener(e -> {
            try{
                boolean success = LibraryDB.addBook(
                        Integer.parseInt(addIdField.getText()),
                        title.getText(),
                        author.getText(),
                        Double.parseDouble(price.getText()),
                        Integer.parseInt(qty.getText())
                );
                JOptionPane.showMessageDialog(this, success?"Book Added!":"Failed!");
                if(success) {
                    loadBooks();
                    refreshNextId();
                }
            }catch(Exception ex){
                JOptionPane.showMessageDialog(this,"Invalid Input!");
            }
        });

        backBtn.addActionListener(e->cardLayout.show(mainPanel,"menu"));

        return panel;
    }

    private JPanel createDeletePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Delete Book"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel form = createFormCard("Delete Book");
        JTextField id = new JTextField();
        addFormRow(form,"Book ID:",id);

        JButton deleteBtn = createActionButton("Delete");
        JButton backBtn = createActionButton("Back");

        JPanel row = new JPanel();
        row.add(deleteBtn); row.add(backBtn);
        form.add(row);

        content.add(form,BorderLayout.WEST);
        content.add(new JScrollPane(createStyledTable(booksModel)),BorderLayout.CENTER);
        panel.add(content,BorderLayout.CENTER);

        deleteBtn.addActionListener(e->{
            try{
                boolean success = LibraryDB.deleteBook(Integer.parseInt(id.getText()));
                JOptionPane.showMessageDialog(this, success?"Deleted!":"Not Found!");
                if(success) {
                    loadBooks();
                    refreshNextId();
                }
            }catch(Exception ex){
                JOptionPane.showMessageDialog(this,"Invalid ID!");
            }
        });

        backBtn.addActionListener(e->cardLayout.show(mainPanel,"menu"));
        return panel;
    }

    private JPanel createUpdatePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Update Book"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel form = createFormCard("Update Book");

        JTextField id = new JTextField();
        JComboBox<String> field = new JComboBox<>(new String[]{"Title","Author","Price","Quantity"});
        JTextField value = new JTextField();

        addFormRow(form,"Book ID:",id);
        addFormRow(form,"Field:",field);
        addFormRow(form,"New Value:",value);

        JButton updateBtn = createActionButton("Update");
        JButton backBtn = createActionButton("Back");

        JPanel row = new JPanel();
        row.add(updateBtn); row.add(backBtn);
        form.add(row);

        content.add(form,BorderLayout.WEST);
        content.add(new JScrollPane(createStyledTable(booksModel)),BorderLayout.CENTER);
        panel.add(content,BorderLayout.CENTER);

        updateBtn.addActionListener(e->{
            boolean success = LibraryDB.updateBookSelectedField(
                    id.getText(),
                    (String)field.getSelectedItem(),
                    value.getText()
            );
            JOptionPane.showMessageDialog(this, success?"Updated!":"Failed!");
            if(success) loadBooks();
        });

        backBtn.addActionListener(e->cardLayout.show(mainPanel,"menu"));
        return panel;
    }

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

    private JPanel createBorrowedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Borrowed & Returned Status"),BorderLayout.NORTH);
        panel.add(new JScrollPane(borrowedTable),BorderLayout.CENTER);

        JButton back = createMainButton("Back");
        JPanel bottom = new JPanel();
        bottom.add(back);
        panel.add(bottom,BorderLayout.SOUTH);

        back.addActionListener(e->cardLayout.show(mainPanel,"menu"));
        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createHeaderBar("Registered Users"), BorderLayout.NORTH);
        panel.add(new JScrollPane(createStyledTable(usersModel)), BorderLayout.CENTER);

        JButton back = createMainButton("Back");
        JPanel bottom = new JPanel();
        bottom.add(back);
        panel.add(bottom, BorderLayout.SOUTH);

        back.addActionListener(e -> cardLayout.show(mainPanel, "menu"));
        return panel;
    }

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

    private void refreshNextId() {
        if (addIdField != null) {
            addIdField.setText(String.valueOf(LibraryDB.getNextBookId()));
        }
    }

    private void loadBooks(){
        booksModel.setRowCount(0);
        booksModel.setColumnIdentifiers(new String[]{
                "Book ID","Title","Author","Price","Quantity"
        });
        LibraryDB.fillBooksTable(booksModel);
    }

    private void loadBorrowedBooks(){
        borrowedModel.setRowCount(0);
        borrowedModel.setColumnIdentifiers(new String[]{
                "S.No", "Username", "Book ID", "Book Name", "Borrow Date", "Return Status"
        });
        LibraryDB.fillAllBorrowedWithStatus(borrowedModel);
    }

    private void loadUsers() {
        usersModel.setRowCount(0);
        usersModel.setColumnIdentifiers(new String[]{
                "S.No", "Username", "Email", "Role"
        });
        LibraryDB.fillUsersTable(usersModel);
    }
    
}
