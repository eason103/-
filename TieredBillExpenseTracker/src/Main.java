

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_CSV_PATH = "expenses.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        TieredCalculator calculator = TieredCalculator.defaultElectricityCalculator();
        List<ExpenseRecord> records = new ArrayList<>();

        System.out.println("=== 分段電費與日常支出計算器 ===");
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("請選擇功能（1-6）：");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleTieredCalculation(scanner, calculator);
                    break;
                case "2":
                    handleAddExpense(scanner, records);
                    break;
                case "3":
                    handleListExpenses(records);
                    break;
                case "4":
                    handleSaveCsv(scanner, records);
                    break;
                case "5":
                    handleLoadCsv(scanner, records);
                    break;
                case "6":
                    running = false;
                    System.out.println("已結束程式，祝作業順利！");
                    break;
                default:
                    System.out.println("輸入無效，請輸入 1 到 6 之間的數字。");
                    break;
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("1. 分段用量費率試算（預設電費級距）");
        System.out.println("2. 新增日常支出明細");
        System.out.println("3. 查看支出明細與統計");
        System.out.println("4. 匯出支出明細至 CSV");
        System.out.println("5. 從 CSV 載入支出明細");
        System.out.println("6. 離開程式");
    }

    private static void handleTieredCalculation(Scanner scanner, TieredCalculator calculator) {
        double usage = readNonNegativeDouble(scanner, "請輸入用電度數（例如 350）：");
        TieredCalculator.CalculationResult result = calculator.calculate(usage);

        System.out.println("--- 試算明細 ---");
        for (String line : result.getBreakdown()) {
            System.out.println(line);
        }
        System.out.printf("總用量：%.2f 度 | 預估總金額：%.2f 元%n",
                result.getTotalUsage(), result.getTotalCost());
    }

    private static void handleAddExpense(Scanner scanner, List<ExpenseRecord> records) {
        String name = readNonEmptyString(scanner, "請輸入支出項目名稱：");
        String category = readNonEmptyString(scanner, "請輸入支出類別（例如 餐飲、交通、文具）：");
        double amount = readNonNegativeDouble(scanner, "請輸入金額：");

        records.add(new ExpenseRecord(name, category, amount));
        System.out.println("已新增支出紀錄。");
    }

    private static void handleListExpenses(List<ExpenseRecord> records) {
        if (records.isEmpty()) {
            System.out.println("目前尚無任何支出紀錄。");
            return;
        }

        double total = 0.0;
        System.out.println("--- 支出明細列表 ---");
        for (int i = 0; i < records.size(); i++) {
            ExpenseRecord r = records.get(i);
            total += r.getAmount();
            System.out.printf("%d. %s%n", i + 1, r);
        }
        double average = total / records.size();
        System.out.printf("共 %d 筆紀錄 | 總支出：%.2f 元 | 平均每筆：%.2f 元%n",
                records.size(), total, average);
    }

    private static void handleSaveCsv(Scanner scanner, List<ExpenseRecord> records) {
        String path = readOptionalPath(scanner, DEFAULT_CSV_PATH);
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(path, StandardCharsets.UTF_8))) {
            writer.write("name,category,amount");
            writer.newLine();
            for (ExpenseRecord r : records) {
                writer.write(r.toCsvLine());
                writer.newLine();
            }
            System.out.println("已成功匯出至：" + path);
        } catch (IOException e) {
            System.out.println("匯出失敗：" + e.getMessage());
        }
    }

    private static void handleLoadCsv(Scanner scanner, List<ExpenseRecord> records) {
        String path = readOptionalPath(scanner, DEFAULT_CSV_PATH);
        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            System.out.println("找不到檔案：" + path);
            return;
        }

        int loadedCount = 0;
        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (isFirstLine && trimmed.toLowerCase().startsWith("name,category,amount")) {
                    isFirstLine = false;
                    continue;
                }
                isFirstLine = false;

                ExpenseRecord parsed = ExpenseRecord.fromCsvLine(trimmed);
                if (parsed != null) {
                    records.add(parsed);
                    loadedCount++;
                }
            }
            System.out.printf("載入完成，共新增 %d 筆紀錄。%n", loadedCount);
        } catch (IOException e) {
            System.out.println("讀取失敗：" + e.getMessage());
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("內容不可為空白，請重新輸入。");
        }
    }

    private static double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (!Double.isNaN(value) && !Double.isInfinite(value) && value >= 0) {
                    return value;
                }
                System.out.println("請輸入大於或等於 0 的有效數字。");
            } catch (NumberFormatException e) {
                System.out.println("格式錯誤，請輸入數字。");
            }
        }
    }

    private static String readOptionalPath(Scanner scanner, String defaultPath) {
        System.out.print("請輸入檔案路徑（直接按 Enter 使用預設 " + defaultPath + "）：");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultPath : input;
    }
 {
    
    }
}
