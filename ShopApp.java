import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ShopApp {
    static final Color DARK = new Color(31, 41, 55);
    static final Color GREEN = new Color(22, 163, 74);
    static final Color RED = new Color(220, 38, 38);
    static final Color GRAY = new Color(107, 114, 128);
    static final Color BG = new Color(243, 244, 246);

    final CartService cart = new CartService();
    final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Тауар", "Бағасы", "Саны", "Сомасы"}, 0) {
        public boolean isCellEditable(int row, int col) { return false; }
    };
    final JTable table = new JTable(model);
    final JTextField nameField = new JTextField();
    final JTextField priceField = new JTextField();
    final JTextField countField = new JTextField("1");
    final JPanel receipt = new JPanel();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShopApp().createWindow());
    }

    void createWindow() {
        JFrame frame = new JFrame("Интернет-дүкен");

        JLabel title = new JLabel("ИНТЕРНЕТ-ДҮКЕН  |  Себет");
        title.setOpaque(true);
        title.setBackground(DARK);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 4));
        form.setOpaque(false);
        form.add(new JLabel("Тауар атауы"));
        form.add(new JLabel("Бағасы (тг)"));
        form.add(new JLabel("Саны"));
        form.add(new JLabel(""));
        form.add(nameField);
        form.add(priceField);
        form.add(countField);
        JButton add = button("Қосу", GREEN);
        add.addActionListener(e -> addItem(frame));
        form.add(add);

        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 1; i < 4; i++) table.getColumnModel().getColumn(i).setCellRenderer(right);
        table.getColumnModel().getColumn(0).setPreferredWidth(160);

        JButton remove = button("Таңдалғанды өшіру", GRAY);
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) model.removeRow(row);
            updateReceipt();
        });
        JButton clear = button("Себетті тазалау", RED);
        clear.addActionListener(e -> {
            model.setRowCount(0);
            updateReceipt();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(remove);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(clear);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(form, BorderLayout.NORTH);
        left.add(new JScrollPane(table), BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);

        receipt.setLayout(new BoxLayout(receipt, BoxLayout.Y_AXIS));
        receipt.setBackground(Color.WHITE);
        receipt.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JScrollPane receiptScroll = new JScrollPane(receipt);
        receiptScroll.setPreferredSize(new Dimension(330, 420));

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        body.add(left, BorderLayout.CENTER);
        body.add(receiptScroll, BorderLayout.EAST);

        addRow("Құлаққап", 2500, 2);
        addRow("Телефон қабы", 1500, 1);
        updateReceipt();

        frame.add(title, BorderLayout.NORTH);
        frame.add(body, BorderLayout.CENTER);
        frame.setSize(900, 560);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setMargin(new Insets(7, 14, 7, 14));
        return b;
    }

    void addItem(JFrame frame) {
        try {
            String name = nameField.getText().trim();
            int price = Integer.parseInt(priceField.getText().trim());
            int count = Integer.parseInt(countField.getText().trim());
            if (name.isEmpty() || price <= 0 || count <= 0 || price > 1000000 || count > 100) {
                JOptionPane.showMessageDialog(frame,
                        "Атауын жазыңыз. Бағасы 1-1000000, саны 1-100 болсын.");
                return;
            }
            addRow(name, price, count);
            nameField.setText("");
            priceField.setText("");
            countField.setText("1");
            updateReceipt();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Бағасы мен санына бүтін сан жазыңыз.");
        }
    }

    void addRow(String name, int price, int count) {
        model.addRow(new Object[]{name, price, count, price * count});
    }

    void updateReceipt() {
        int sum = 0;
        receipt.removeAll();
        center("КАССАЛЫҚ ЧЕК", 18, Font.BOLD);
        center(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm")),
                12, Font.PLAIN);
        line();
        for (int i = 0; i < model.getRowCount(); i++) {
            String name = (String) model.getValueAt(i, 0);
            int price = (int) model.getValueAt(i, 1);
            int count = (int) model.getValueAt(i, 2);
            sum += price * count;
            row((i + 1) + ". " + name, "", DARK, 13, Font.BOLD);
            row("    " + count + " x " + money(price), money(price * count), GRAY, 13, Font.PLAIN);
        }
        if (sum == 0) center("Себет бос", 14, Font.PLAIN);

        int total = cart.calculateTotal(sum, 1);
        int delivery = cart.deliveryCost(total);
        line();
        row("Сома", money(sum), DARK, 14, Font.PLAIN);
        row("Жеңілдік " + CartService.DISCOUNT + "%", "- " + money(sum - total), RED, 14, Font.PLAIN);
        row("Жеңілдікпен", money(total), DARK, 14, Font.PLAIN);
        row("Жеткізу", delivery == 0 ? "тегін" : "+ " + money(delivery), DARK, 14, Font.PLAIN);
        line();
        row("ТӨЛЕУГЕ", money(total + delivery), GREEN, 20, Font.BOLD);
        line();
        if (total > 0 && total < 10000) {
            center("Тегін жеткізуге дейін " + money(10000 - total), 12, Font.PLAIN);
        }
        center("Сатып алғаныңызға рақмет!", 13, Font.ITALIC);
        receipt.revalidate();
        receipt.repaint();
    }

    static String money(int value) {
        return String.format("%,d тг", value).replace(',', ' ');
    }

    void row(String left, String right, Color color, int size, int style) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(left);
        JLabel r = new JLabel(right);
        Font font = new Font("SansSerif", style, size);
        l.setFont(font);
        r.setFont(font);
        l.setForeground(color);
        r.setForeground(color);
        p.add(l, BorderLayout.WEST);
        p.add(r, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, size + 12));
        receipt.add(p);
    }

    void center(String text, int size, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(DARK);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(l);
        receipt.add(Box.createVerticalStrut(4));
    }

    void line() {
        JLabel l = new JLabel("- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -");
        l.setForeground(GRAY);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(Box.createVerticalStrut(4));
        receipt.add(l);
        receipt.add(Box.createVerticalStrut(4));
    }
}