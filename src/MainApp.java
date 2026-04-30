import javax.swing.*;
import java.awt.event.*;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;

public class MainApp {
    public static void main(String[] args) {
         new LoginPage();
    }

    public class TestDB {
        public static void main(String[] args) throws Exception {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/cloud_kitchen",
                    "root",
                    "YukiYuki@2"
            );
            System.out.println("Connected!");
        }
    }

    public class DBConnection {
        public static Connection getConnection() {
            try {
                return DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/cloud_kitchen",
                        "root",
                        "YukiYuki@2" // change this
                );
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    public static class LoginPage extends JFrame {
        JTextField username;
        JPasswordField password;

        public LoginPage() {
            setTitle("Login");
            setSize(300, 200);
            setLayout(null);

            JLabel l1 = new JLabel("Username:"); //try-admin
            l1.setBounds(20, 30, 80, 25);
            add(l1);

            username = new JTextField();
            username.setBounds(100, 30, 150, 25);
            add(username);

            JLabel l2 = new JLabel("Password:"); //try-admin123
            l2.setBounds(20, 70, 80, 25);
            add(l2);

            password = new JPasswordField();
            password.setBounds(100, 70, 150, 25);
            add(password);

            JButton login = new JButton("Login");
            login.setBounds(100, 110, 100, 25);
            add(login);

            login.addActionListener(e -> loginUser());

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }

        void loginUser() {
            try {
                Connection con = DBConnection.getConnection();
                String query = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, username.getText());
                pst.setString(2, new String(password.getPassword()));

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    new Dashboard();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Login");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }


    public static class Dashboard extends JFrame {

        public Dashboard() {
            setTitle("Dashboard");
            setSize(400, 300);
            setLayout(null);

            JButton addItem = new JButton("Add Menu Item");
            addItem.setBounds(100, 50, 200, 30);
            add(addItem);

            JButton viewMenu = new JButton("View Menu");
            viewMenu.setBounds(100, 100, 200, 30);
            add(viewMenu);

            JButton order = new JButton("Place Order");
            order.setBounds(100, 150, 200, 30);
            add(order);

            addItem.addActionListener(e -> new AddMenu());
            viewMenu.addActionListener(e -> new ViewMenu());
            order.addActionListener(e -> new OrderPage());

            setVisible(true);
        }
    }



    public static class AddMenu extends JFrame {
        JTextField name, price;

        public AddMenu() {
            setTitle("Add Menu");
            setSize(300, 200);
            setLayout(null);

            name = new JTextField();
            price = new JTextField();

            add(new JLabel("Name:")).setBounds(20, 30, 80, 25);
            add(name).setBounds(100, 30, 150, 25);

            add(new JLabel("Price:")).setBounds(20, 70, 80, 25);
            add(price).setBounds(100, 70, 150, 25);

            JButton btn = new JButton("Add");
            btn.setBounds(100, 110, 100, 25);
            add(btn);

            btn.addActionListener(e -> addItem());

            setVisible(true);
        }

        void addItem() {
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO menu(name, price) VALUES (?, ?)"
                );
                pst.setString(1, name.getText());
                pst.setDouble(2, Double.parseDouble(price.getText()));
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Item Added");

                name.setText("");
                price.setText("");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public static class ViewMenu extends JFrame {
        JTextArea area;

        public ViewMenu() {
            setTitle("Menu");
            setSize(300, 300);

            area = new JTextArea();
            add(new JScrollPane(area));

            loadMenu();

            setVisible(true);
        }

        void loadMenu() {
            try {
                Connection con = DBConnection.getConnection();
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM menu");

                while (rs.next()) {
                    area.append(
                            rs.getInt("id") + " | " +
                                    rs.getString("name") + " | ₹" +
                                    rs.getDouble("price") + "\n"
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public static class OrderPage extends JFrame {
        JTextField item, qty;

        public OrderPage() {
            setTitle("Order");
            setSize(300, 200);
            setLayout(null);

            item = new JTextField();
            qty = new JTextField();

            add(new JLabel("Item:")).setBounds(20, 30, 80, 25);
            add(item).setBounds(100, 30, 150, 25);

            add(new JLabel("Quantity:")).setBounds(20, 70, 80, 25);
            add(qty).setBounds(100, 70, 150, 25);

            JButton orderBtn = new JButton("Order");
            orderBtn.setBounds(100, 110, 100, 25);
            add(orderBtn);

            orderBtn.addActionListener(e -> placeOrder());

            setVisible(true);
        }

        void placeOrder() {
            try {
                Connection con = DBConnection.getConnection();

                PreparedStatement pst1 = con.prepareStatement(
                        "SELECT price FROM menu WHERE name=?"
                );
                pst1.setString(1, item.getText());
                ResultSet rs = pst1.executeQuery();

                if (rs.next()) {
                    double price = rs.getDouble("price");
                    int quantity = Integer.parseInt(qty.getText());
                    double total = price * quantity;

                    PreparedStatement pst2 = con.prepareStatement(
                            "INSERT INTO orders(item_name, quantity, total) VALUES (?, ?, ?)"
                    );
                    pst2.setString(1, item.getText());
                    pst2.setInt(2, quantity);
                    pst2.setDouble(3, total);
                    pst2.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Order Placed");

                    item.setText("");
                    qty.setText("");

                } else {
                    JOptionPane.showMessageDialog(this, "Item not found");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


}


