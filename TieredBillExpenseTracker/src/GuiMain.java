

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class GuiMain extends JFrame {
    private final TieredCalculator calculator = TieredCalculator.defaultElectricityCalculator();
    private final List<ExpenseRecord> records = new ArrayList<>();

    public GuiMain() {
        setTitle("分段電費與日常支出計算器");
        setSize(640, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("分段電費試算", createElectricityPanel());
        tabs.addTab("日常支出明細", createExpensePanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createElectricityPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel label = new JLabel("用電度數：");
        JTextField usageField = new JTextField(12);
        JButton calcButton = new JButton("開始試算");

        topPanel.add(label);
        topPanel.add(usageField);
        topPanel.add(calcButton);

        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);

        calcButton.addActionListener(e -> {
            String raw = usageField.getText().trim();
            try {
                double usage = Double.parseDouble(raw);
                if (Double.isNaN(usage) || Double.isInfinite(usage) || usage < 0) {
                    JOptionPane.showMessageDialog(this, "請輸入大於或等於 0 的有效數字。");
                    return;
                }
                TieredCalculator.CalculationResult res = calculator.calculate(usage);
                StringBuilder sb = new StringBuilder();
                for (String line : res.getBreakdown()) {
                    sb.append(line).append("\n");
                }
                sb.append(String.format("%n總用量：%.2f 度 | 預估總金額：%.2f 元%n",
                        res.getTotalUsage(), res.getTotalCost()));
                resultArea.setText(sb.toString());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "格式錯誤，請輸入數字。");
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createExpensePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField amountField = new JTextField();

        formPanel.add(new JLabel("項目名稱："));
        formPanel.add(nameField);
        formPanel.add(new JLabel("支出類別："));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("金額："));
        formPanel.add(amountField);

        JTextArea listArea = new JTextArea();
        listArea.setEditable(false);

        JButton addButton = new JButton("新增支出");
        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String amountRaw = amountField.getText().trim();

            if (name.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "名稱與類別不可為空白。");
                return;
            }
            try {
                double amount = Double.parseDouble(amountRaw);
                if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
                    JOptionPane.showMessageDialog(this, "金額必須大於或等於 0。");
                    return;
                }
                records.add(new ExpenseRecord(name, category, amount));
                nameField.setText("");
                categoryField.setText("");
                amountField.setText("");
                refreshExpenseArea(listArea);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "金額格式錯誤，請輸入數字。");
            }
        });

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(addButton, BorderLayout.SOUTH);

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(new JScrollPane(listArea), BorderLayout.CENTER);
        return panel;
    }

    private void refreshExpenseArea(JTextArea listArea) {
        double total = 0.0;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < records.size(); i++) {
            ExpenseRecord r = records.get(i);
            total += r.getAmount();
            sb.append(String.format("%d. %s%n", i + 1, r));
        }
        double avg = records.isEmpty() ? 0.0 : total / records.size();
        sb.append(String.format("%n共 %d 筆 | 總支出：%.2f 元 | 平均：%.2f 元%n",
                records.size(), total, avg));
        listArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiMain().setVisible(true));
    }
}