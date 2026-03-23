import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class AdvancedCalculator extends JFrame {

    static final Color BG         = new Color(10, 12, 16);
    static final Color PANEL      = new Color(15, 19, 24);
    static final Color SURFACE    = new Color(22, 27, 34);
    static final Color SURFACE2   = new Color(28, 35, 48);
    static final Color BORDER_CLR = new Color(48, 54, 61);
    static final Color ACCENT     = new Color(0, 212, 255);
    static final Color ACCENT2    = new Color(255, 107, 53);
    static final Color POSITIVE   = new Color(126, 231, 135);
    static final Color NEGATIVE   = new Color(247, 129, 102);
    static final Color TEXT       = new Color(230, 237, 243);
    static final Color TEXT_DIM   = new Color(125, 133, 144);

    static final Font MONO   = new Font("Consolas", Font.PLAIN, 13);
    static final Font MONO_B = new Font("Consolas", Font.BOLD,  13);
    static final Font SMALL  = new Font("Consolas", Font.PLAIN, 11);
    static final Font BIG    = new Font("Consolas", Font.BOLD,  26);
    static final Font TITLE  = new Font("Consolas", Font.BOLD,  14);

    private StringBuilder expression = new StringBuilder();
    private String        lastResult  = "";
    private boolean       justCalc      = false;
    private boolean       errorState    = false;
    private boolean       undefinedState = false;
    private java.util.List<String>  history       = new java.util.ArrayList<>();

    private JLabel  displayResult;
    private JLabel  displayExpr;
    private JLabel  displayHistory;
    private JLabel  signBadge;
    private JPanel  basicGrid, sciGrid, progGrid;
    private JPanel  buttonArea;
    private JTextArea historyArea;
    private String  currentMode = "BASIC";

    private boolean isRadian = false;
    private String pendingFunction = null;

    private JComboBox<String> eqTypeBox;
    private JPanel   eqInputPanel;
    private JTextArea eqResultArea;
    private JTextField[] eqFields = new JTextField[6];
    private JButton modeBtn;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedCalculator().setVisible(true));
    }

    public AdvancedCalculator() {
        super(" ASHMIT_CALC  v2.0  —  Advanced Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel main = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        main.setBackground(BG);
        main.add(buildCalculator());
        main.add(buildEquationPanel());

        // Ensure focus when clicking on main panel
        main.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });

        JScrollPane scroll = new JScrollPane(main,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        setupKeyboard();

        pack();
        setLocationRelativeTo(null);
        this.setFocusable(true);
        this.requestFocusInWindow();
        this.setVisible(true);
        this.toFront();

        // Ensure keyboard focus works
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent e) {
                requestFocusInWindow();
            }
        });

        updateDisplay();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(14, 20, 6, 20));

        JLabel title = new JLabel(" SCIENTIFIC CALCULATOR", SwingConstants.CENTER);
        title.setFont(new Font("Consolas", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JLabel sub = new JLabel("ADVANCED CALCULATOR  ", SwingConstants.CENTER);
        sub.setFont(SMALL);
        sub.setForeground(TEXT_DIM);

        p.add(title, BorderLayout.CENTER);
        p.add(sub,   BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCalculator() {
        JPanel calc = new RoundedPanel(16, PANEL);
        calc.setLayout(new BoxLayout(calc, BoxLayout.Y_AXIS));
        calc.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(16, BORDER_CLR),
            new EmptyBorder(16, 16, 16, 16)
        ));
        calc.setPreferredSize(new Dimension(380, 720));

        calc.add(buildDisplay());
        calc.add(vgap(10));

        calc.add(buildModeTabs());
        calc.add(vgap(10));

        buttonArea = new JPanel(new CardLayout());
        buttonArea.setBackground(PANEL);
        basicGrid = buildBasicGrid();
        sciGrid   = buildSciGrid();
        progGrid  = buildProgGrid();
        buttonArea.add(basicGrid, "BASIC");
        buttonArea.add(sciGrid,   "SCI");
        buttonArea.add(progGrid,  "PROG");
        calc.add(buttonArea);
        calc.add(vgap(10));

        calc.add(buildHistoryBox());

        return calc;
    }

    private JPanel buildDisplay() {
        JPanel p = new RoundedPanel(10, SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, BORDER_CLR),
            new EmptyBorder(12, 14, 12, 14)
        ));
        p.setMaximumSize(new Dimension(340, 130));
        p.setPreferredSize(new Dimension(308, 125));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        signBadge = new JLabel("ZERO");
        signBadge.setFont(new Font("Consolas", Font.BOLD, 10));
        signBadge.setForeground(ACCENT);
        signBadge.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, ACCENT),
            new EmptyBorder(1, 6, 1, 6)
        ));
        topRow.add(signBadge, BorderLayout.WEST);

        modeBtn = new JButton("DEG");
        modeBtn.setFont(new Font("Consolas", Font.PLAIN, 10));
        modeBtn.setBackground(SURFACE);
        modeBtn.setForeground(ACCENT);
        modeBtn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(5, BORDER_CLR),
            new EmptyBorder(1, 4, 1, 4)
        ));
        modeBtn.setFocusPainted(false);
        modeBtn.addActionListener(e -> {
            isRadian = !isRadian;
            modeBtn.setText(isRadian ? "RAD" : "DEG");
        });
        topRow.add(modeBtn, BorderLayout.EAST);

        p.add(topRow);
        p.add(vgap(4));

        displayHistory = new JLabel(" ", SwingConstants.RIGHT);
        displayHistory.setFont(SMALL);
        displayHistory.setForeground(TEXT_DIM);
        displayHistory.setAlignmentX(Component.RIGHT_ALIGNMENT);
        p.add(displayHistory);

        displayExpr = new JLabel(" ", SwingConstants.RIGHT);
        displayExpr.setFont(SMALL);
        displayExpr.setForeground(ACCENT);
        displayExpr.setAlignmentX(Component.RIGHT_ALIGNMENT);
        p.add(displayExpr);
        p.add(vgap(2));

        displayResult = new JLabel("0", SwingConstants.RIGHT);
        displayResult.setFont(BIG);
        displayResult.setForeground(ACCENT);
        displayResult.setAlignmentX(Component.RIGHT_ALIGNMENT);
        p.add(displayResult);

        return p;
    }

    private JPanel buildModeTabs() {
        JPanel p = new JPanel(new GridLayout(1, 3, 4, 0));
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, BORDER_CLR),
            new EmptyBorder(3, 3, 3, 3)
        ));
        p.setMaximumSize(new Dimension(340, 36));
        p.setPreferredSize(new Dimension(308, 34));

        for (String mode : new String[]{"BASIC", "SCI", "PROG"}) {
            JButton btn = styledTab(mode);
            btn.addActionListener(e -> switchMode(mode, p));
            p.add(btn);
        }
        ((JButton)p.getComponent(0)).setBackground(SURFACE2);
        ((JButton)p.getComponent(0)).setForeground(ACCENT);
        return p;
    }

    private void switchMode(String mode, JPanel tabPanel) {
        currentMode = mode;
        CardLayout cl = (CardLayout) buttonArea.getLayout();
        cl.show(buttonArea, mode);
        for (Component c : tabPanel.getComponents()) {
            if (c instanceof JButton btn) {
                boolean active = btn.getText().equals(mode);
                btn.setBackground(active ? SURFACE2 : SURFACE);
                btn.setForeground(active ? ACCENT : TEXT_DIM);
            }
        }
    }

    private JPanel buildBasicGrid() {
        JPanel p = new JPanel(new GridLayout(5, 4, 7, 7));
        p.setBackground(PANEL);
        Object[][] btns = {
            {"AC","CLEAR"},  {"+/-","FN"},  {"%","FN"},   {"÷","OP"},
            {"7",null},      {"8",null},    {"9",null},   {"×","OP"},
            {"4",null},      {"5",null},    {"6",null},   {"−","OP"},
            {"1",null},      {"2",null},    {"3",null},   {"+","OP"},
            {"0",null},      {".",null},    {"⌫","FN"},   {"=","EQ"}
        };
        for (Object[] b : btns) p.add(calcBtn((String)b[0], (String)b[1]));
        return p;
    }

    private JPanel buildSciGrid() {
        JPanel p = new JPanel(new GridLayout(9, 4, 6, 6));
        p.setBackground(PANEL);
        Object[][] btns = {
            {"sin","FN"},  {"cos","FN"},  {"tan","FN"},  {"log","FN"},
            {"asin","FN"}, {"acos","FN"}, {"atan","FN"}, {"ln","FN"},
            {"√x","FN"},   {"∛x","FN"},   {"x²","FN"},   {"x³","FN"},
            {"|x|","FN"},  {"x!","FN"},   {"π","FN"},    {"e","FN"},
            {"xʸ","OP"},   {"(","FN"},    {")","FN"},    {"%","FN"},
            {"AC","CLEAR"},{"+/-","FN"},  {"BACK","FN"},    {"÷","OP"},
            {"7",null},    {"8",null},    {"9",null},    {"×","OP"},
            {"4",null},    {"5",null},    {"6",null},    {"−","OP"},
            {"1",null},    {"2",null},    {"3",null},    {"+","OP"},
            {"0",null},    {".",null},    {"",""},        {"=","EQ"}
        };
        Object[][] btns2 = {
            {"sin","FN"},  {"cos","FN"},  {"tan","FN"},  {"log","FN"},
            {"asin","FN"}, {"acos","FN"}, {"atan","FN"}, {"ln","FN"},
            {"√x","FN"},   {"∛x","FN"},   {"x²","FN"},   {"x³","FN"},
            {"|x|","FN"},  {"x!","FN"},   {"π","FN"},    {"e","FN"},
            {"AC","CLEAR"},{"+/-","FN"},  {"< BACK","FN"},    {"xʸ","OP"},
            {"7",null},    {"8",null},    {"9",null},    {"÷","OP"},
            {"4",null},    {"5",null},    {"6",null},    {"×","OP"},
            {"1",null},    {"2",null},    {"3",null},    {"−","OP"},
            {"0",null},    {".","FN"},    {"eˣ","FN"},    {"=","EQ"}
        };
        p.setLayout(new GridLayout(9, 4, 6, 6));
        for (Object[] b : btns2) p.add(calcBtn((String)b[0], (String)b[1]));
        return p;
    }

    private JPanel buildProgGrid() {
        JPanel p = new JPanel(new GridLayout(8, 4, 6, 6));
        p.setBackground(PANEL);
        Object[][] btns = {
            {"BIN","FN"},  {"OCT","FN"},  {"HEX","FN"},  {"DEC","FN"},
            {"AND","OP"},  {"OR","OP"},   {"XOR","OP"},  {"NOT","FN"},
            {"«","OP"},    {"»","OP"},    {"|x|","FN"},  {"x!","FN"},
            {"AC","CLEAR"},{"+/-","FN"},  {"< BACK","FN"},    {"MOD","OP"},
            {"7",null},    {"8",null},    {"9",null},    {"÷","OP"},
            {"4",null},    {"5",null},    {"6",null},    {"×","OP"},
            {"1",null},    {"2",null},    {"3",null},    {"−","OP"},
            {"0",null},    {".","FN"},    {"+","OP"},    {"=","EQ"}
        };
        for (Object[] b : btns) p.add(calcBtn((String)b[0], (String)b[1]));
        return p;
    }

    private JButton calcBtn(String label, String type) {
        JButton btn = new JButton(label);
        btn.setFont("=".equals(label) ? MONO_B : MONO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(7, BORDER_CLR),
            new EmptyBorder(10, 4, 10, 4)
        ));

        switch (type == null ? "NUM" : type) {
            case "EQ"    -> { btn.setBackground(ACCENT);   btn.setForeground(BG); }
            case "OP"    -> { btn.setBackground(SURFACE);  btn.setForeground(ACCENT); }
            case "FN"    -> { btn.setBackground(SURFACE);  btn.setForeground(POSITIVE); }
            case "CLEAR" -> { btn.setBackground(SURFACE);  btn.setForeground(NEGATIVE); }
            default      -> { btn.setBackground(SURFACE);  btn.setForeground(TEXT); }
        }

        btn.addMouseListener(new MouseAdapter() {
            Color orig = btn.getBackground();
            public void mouseEntered(MouseEvent e) { btn.setBackground(orig.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(orig); }
        });

        btn.addActionListener(e -> handleButton(label));
        return btn;
    }

    private void handleButton(String label) {
        if (errorState || undefinedState) {
            // Clear error/undefined state on next input so the calculator can resume normally
            errorState = false;
            undefinedState = false;
            expression.setLength(0);
            lastResult = "";
            displayHistory.setText(" ");
        }

        switch (label) {
            case "AC"  -> clearAll();
            case "< BACK"   -> backspace();
            case "+/-" -> toggleSign();
            case "%"   -> percent();
            case "="   -> calculate();
            case "."   -> appendDecimal();
            case "π"   -> appendConst(Math.PI, "π");
            case "e"   -> appendConst(Math.E,  "e");
            case "eˣ"  -> handleTrig("exp");
            case "("   -> appendChar("(");
            case ")"   -> appendChar(")");
            case "÷"   -> appendOp("/");
            case "×"   -> appendOp("*");
            case "−"   -> appendOp("-");
            case "+"   -> appendOp("+");
            case "xʸ"  -> appendOp("^");
            case "MOD" -> appendOp("%");
            case "AND" -> appendOp("&");
            case "OR"  -> appendOp("|");
            case "XOR" -> appendOp("^");
            case "«"   -> appendOp("<<");
            case "»"   -> appendOp(">>");
            case "NOT"     -> applyNOT();
            case "sin"     -> handleTrig("sin");
            case "cos"     -> handleTrig("cos");
            case "tan"     -> handleTrig("tan");
            case "asin"    -> handleTrig("asin");
            case "acos"    -> handleTrig("acos");
            case "atan"    -> handleTrig("atan");
            case "log"     -> handleTrig("log");
            case "ln"      -> handleTrig("ln");
            case "√x"      -> handleTrig("sqrt");
            case "∛x"      -> handleTrig("cbrt");
            case "x²"      -> handleTrig("sq");
            case "x³"      -> handleTrig("cube");
            case "|x|"     -> handleTrig("abs");
            case "x!"      -> handleTrig("fact");
            case "BIN"     -> convertBase(2);
            case "OCT"     -> convertBase(8);
            case "HEX"     -> convertBase(16);
            case "DEC"     -> convertBase(10);
            default -> {
                if (label.matches("[0-9]")) appendNum(label);
            }
        }
        updateDisplay();
    }

    private void handleTrig(String fn) {
        String expr = expression.toString().trim();
        if (pendingFunction != null && !expr.isEmpty()) {
            handleTrig(pendingFunction);
            pendingFunction = null;
        } else if (expr.isEmpty()) {
            pendingFunction = fn;
            displayExpr.setText(fn + "(");
        } else {
            handleTrig(fn);
        }
    }

    private void appendNum(String n) {
        if (justCalc) { expression.setLength(0); justCalc = false; }
        expression.append(n);
    }

    private void appendOp(String op) {
        justCalc = false;
        String e = expression.toString();
        if (!e.isEmpty()) {
            char last = e.charAt(e.length() - 1);
            if ("+-*/%^&|".indexOf(last) >= 0) {
                expression.setLength(expression.length() - 1);
            }
            expression.append(op);
        } else if (!lastResult.isEmpty()) {
            expression.append(lastResult).append(op);
        }
    }

    private void appendDecimal() {
        if (justCalc) { expression.setLength(0); expression.append("0"); justCalc = false; }
        String e = expression.toString();
        int i = e.length() - 1;
        while (i >= 0 && "0123456789.".indexOf(e.charAt(i)) >= 0) i--;
        String lastToken = e.substring(i + 1);
        if (!lastToken.contains(".")) expression.append(".");
    }

    private void appendChar(String c) { expression.append(c); }

    private void appendConst(double val, String sym) {
        if (justCalc) { expression.setLength(0); justCalc = false; }
        expression.append(fmtNum(val));
    }

    private void clearAll() {
        expression.setLength(0);
        lastResult = "";
        justCalc = false;
        errorState = false;
        pendingFunction = null;
        displayHistory.setText(" ");
    }

    private void backspace() {
        if (expression.length() > 0) expression.setLength(expression.length() - 1);
    }

    private void toggleSign() {
        String e = expression.toString();
        if (e.isEmpty()) return;
        if (e.startsWith("-")) expression.deleteCharAt(0);
        else { expression.insert(0, '-'); }
    }

    private void percent() {
        try {
            double v = evalExpr(expression.toString()) / 100.0;
            expression.setLength(0);
            expression.append(fmtNum(v));
        } catch (Exception ex) { showError("ERROR"); }
    }

    private double factorial(long n) {
        if (n < 0) return Double.NaN;
        if (n == 0 || n == 1) return 1;
        if (n > 20) return Double.POSITIVE_INFINITY;
        double r = 1;
        for (long i = 2; i <= n; i++) r *= i;
        return r;
    }

    private void applyNOT() {
        try {
            long v = (long) evalExpr(expression.toString());
            expression.setLength(0);
            expression.append(~v);
        } catch (Exception e) { showError("ERROR"); }
    }

    private void convertBase(int base) {
        try {
            long v = (long) evalExpr(expression.toString());
            String result = switch (base) {
                case  2 -> "0b" + Long.toBinaryString(v);
                case  8 -> "0" + Long.toOctalString(v);
                case 16 -> "0x" + Long.toHexString(v).toUpperCase();
                default -> String.valueOf(v);
            };
            addHistory("BASE" + base + "(" + v + ") = " + result);
            displayHistory.setText("→ BASE " + base);
            expression.setLength(0);
            expression.append(result);
            lastResult = result;
            justCalc = true;
        } catch (Exception e) { showError("ERROR"); }
    }

    private void calculate() {
        if (pendingFunction != null) {
            String e = expression.toString();
            if (e.isEmpty()) {
                pendingFunction = null;
                return;
            }
            try {
                double val = evalExpr(e);
                double angle = isRadian ? val : Math.toRadians(val);
                double result = switch (pendingFunction) {
                    case "sin" -> Math.sin(angle);
                    case "cos" -> Math.cos(angle);
                    case "tan" -> {
                        double mod = Math.abs(angle % Math.PI);
                        if (Math.abs(mod - Math.PI/2) < 1e-9) {
                            throw new ArithmeticException("tan(90°) undefined");
                        }
                        yield Math.tan(angle);
                    }
                    case "asin" -> isRadian ? Math.asin(val) : Math.toDegrees(Math.asin(val));
                    case "acos" -> isRadian ? Math.acos(val) : Math.toDegrees(Math.acos(val));
                    case "atan" -> isRadian ? Math.atan(val) : Math.toDegrees(Math.atan(val));
                    case "log" -> Math.log10(val);
                    case "ln" -> Math.log(val);
                    case "sqrt" -> Math.sqrt(val);
                    case "cbrt" -> Math.cbrt(val);
                    case "sq" -> val * val;
                    case "cube" -> val * val * val;
                    case "abs" -> Math.abs(val);
                    case "fact" -> factorial((long) Math.round(val));
                    case "exp" -> Math.exp(val);
                    default -> val;
                }; 
                String r = fmtNum(result);
                addHistory(pendingFunction + "(" + e + ") = " + r);
                displayHistory.setText(pendingFunction + "(" + e + ") =");
                expression.setLength(0);
                expression.append(r);
                lastResult = r;
                justCalc = true;
                pendingFunction = null;
            } catch (Exception ex) {
                if (ex.getMessage() != null && (ex.getMessage().contains("undefined") || ex.getMessage().contains("Div by 0"))) {
                    showUndefined();
                } else {
                    showError(ex.getMessage());
                }
            }
            updateDisplay();
            return;
        }
        String e = expression.toString();
        if (e.isEmpty()) return;
        try {
            double result = evalExpr(e);
            String r = fmtNum(result);
            addHistory(e + " = " + r);
            displayHistory.setText(e + " =");
            expression.setLength(0);
            expression.append(r);
            lastResult = r;
            justCalc = true;
        } catch (Exception ex) {
            if (ex instanceof ArithmeticException && ex.getMessage() != null && (ex.getMessage().contains("Div by 0") || ex.getMessage().contains("undefined"))) {
                showUndefined();
            } else {
                showError(ex.getMessage());
            }
        }
    }

    private void showError(String msg) {
        errorState = true;
        undefinedState = false;
        String errorMsg = "ERROR";
        if (msg != null && msg.toLowerCase().contains("zero")) errorMsg = "CAN'T DIVIDE BY ZERO";
        displayResult.setText(errorMsg);
        displayResult.setForeground(NEGATIVE);
        signBadge.setText("ERROR");
        signBadge.setForeground(NEGATIVE);
        setBadgeBorder(NEGATIVE);
        expression.setLength(0);
        lastResult = "";
    }

    private void showUndefined() {
        undefinedState = true;
        errorState = false;
        displayResult.setText("UNDEFINED");
        displayResult.setForeground(ACCENT);
        signBadge.setText("UNDEF");
        signBadge.setForeground(ACCENT);
        setBadgeBorder(ACCENT);
        expression.setLength(0);
        lastResult = "";
        justCalc = true;
    }

    private int pos;
    private String src;

    private double evalExpr(String input) {
        if (input == null || input.isBlank()) return 0;
        src = input.trim()
            .replace("**", "^")
            .replace("<<", "«")
            .replace(">>", "»");
        pos = 0;
        double result = parseExpr();
        if (pos < src.length()) throw new RuntimeException("Unexpected char at " + pos);
        return result;
    }

    private double parseExpr() {
        double left = parseTerm();
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if      (c == '+') { pos++; left += parseTerm(); }
            else if (c == '-') { pos++; left -= parseTerm(); }
            else if (c == '&') { pos++; left = (long)left & (long)parseTerm(); }
            else if (c == '|') { pos++; left = (long)left | (long)parseTerm(); }
            else break;
        }
        return left;
    }

    private double parseTerm() {
        double left = parsePow();
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if      (c == '*') { pos++; left *= parsePow(); }
            else if (c == '/') { pos++; double d = parsePow(); if (Math.abs(d) < 1e-15) throw new ArithmeticException("Div by 0"); left /= d; }
            else if (c == '%') { pos++; double m = parsePow(); if (Math.abs(m) < 1e-15) throw new ArithmeticException("Div by 0"); left %= m; }
            else if (c == '«') { pos++; left = (long)left << (int)parsePow(); }
            else if (c == '»') { pos++; left = (long)left >> (int)parsePow(); }
            else break;
        }
        return left;
    }

    private double parsePow() {
        double base = parseUnary();
        if (pos < src.length() && src.charAt(pos) == '^') {
            pos++;
            return Math.pow(base, parsePow());
        }
        return base;
    }

    private double parseUnary() {
        skipSpaces();
        if (pos < src.length() && src.charAt(pos) == '-') { pos++; return -parseUnary(); }
        if (pos < src.length() && src.charAt(pos) == '+') { pos++; return  parseUnary(); }
        return parsePrimary();
    }

    private double parsePrimary() {
        skipSpaces();
        if (pos >= src.length()) throw new RuntimeException("Unexpected end");
        char c = src.charAt(pos);

        if (c == '(') {
            pos++;
            double v = parseExpr();
            skipSpaces();
            if (pos < src.length() && src.charAt(pos) == ')') pos++;
            return v;
        }

        if (c == '0' && pos + 1 < src.length()) {
            char next = src.charAt(pos + 1);
            if (next == 'x' || next == 'X') { pos += 2; return parseHex(); }
            if (next == 'b' || next == 'B') { pos += 2; return parseBin(); }
            if (next == 'o' || next == 'O') { pos += 2; return parseOct(); }
        }

        if (Character.isDigit(c) || c == '.') return parseNumber();

        if (c == 'π') { pos++; return Math.PI; }
        if (c == 'e') { pos++; return Math.E; }

        throw new RuntimeException("Unknown char: " + c);
    }

    private double parseNumber() {
        int start = pos;
        while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) pos++;
        if (pos < src.length() && (src.charAt(pos) == 'E' || src.charAt(pos) == 'e')) {
            pos++;
            if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) pos++;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) pos++;
        }
        return Double.parseDouble(src.substring(start, pos));
    }

    private double parseHex() {
        int start = pos;
        while (pos < src.length() && "0123456789abcdefABCDEF".indexOf(src.charAt(pos)) >= 0) pos++;
        return Long.parseLong(src.substring(start, pos), 16);
    }

    private double parseBin() {
        int start = pos;
        while (pos < src.length() && (src.charAt(pos) == '0' || src.charAt(pos) == '1')) pos++;
        return Long.parseLong(src.substring(start, pos), 2);
    }

    private double parseOct() {
        int start = pos;
        while (pos < src.length() && src.charAt(pos) >= '0' && src.charAt(pos) <= '7') pos++;
        return Long.parseLong(src.substring(start, pos), 8);
    }

    private void skipSpaces() {
        while (pos < src.length() && src.charAt(pos) == ' ') pos++;
    }

    private void updateDisplay() {
        if (errorState || undefinedState) return;
        String e = expression.toString();
        if (pendingFunction != null) {
            displayExpr.setText(pendingFunction + "(" + e + ")");
        } else {
            displayExpr.setText(e.isEmpty() ? " " : e);
        }

        String show = e.isEmpty() ? (lastResult.isEmpty() ? "0" : lastResult) : e;
        double val = 0;
        try { val = evalExpr(show); } catch (Exception ex) {}

        String formatted = e.isEmpty() && !lastResult.isEmpty() ? lastResult : (e.isEmpty() ? "0" : e);

        try {
            if (!e.isEmpty()) {
                double v = evalExpr(e);
                formatted = fmtNum(v);
            }
        } catch (Exception ex) {
            formatted = e;
        }
        if (e.isEmpty() && !lastResult.isEmpty()) formatted = lastResult;
        if (e.isEmpty() && lastResult.isEmpty()) { formatted = "0"; val = 0; }

        displayResult.setText(formatted);

        try { val = Double.parseDouble(formatted.replaceAll("[^\\d.\\-Ee+]", "")); } catch (Exception ex) {}

        if (formatted.startsWith("ERR") || Double.isNaN(val)) {
            displayResult.setForeground(NEGATIVE);
            signBadge.setText("ERROR"); signBadge.setForeground(NEGATIVE);
            setBadgeBorder(NEGATIVE);
        } else if (Double.isInfinite(val)) {
            displayResult.setForeground(ACCENT);
            signBadge.setText("∞"); signBadge.setForeground(ACCENT);
            setBadgeBorder(ACCENT);
        } else if (val > 0) {
            displayResult.setForeground(POSITIVE);
            signBadge.setText("+POS"); signBadge.setForeground(POSITIVE);
            setBadgeBorder(POSITIVE);
        } else if (val < 0) {
            displayResult.setForeground(NEGATIVE);
            signBadge.setText("−NEG"); signBadge.setForeground(NEGATIVE);
            setBadgeBorder(NEGATIVE);
        } else {
            displayResult.setForeground(ACCENT);
            signBadge.setText("ZERO"); signBadge.setForeground(ACCENT);
            setBadgeBorder(ACCENT);
        }
    }

    private void setBadgeBorder(Color c) {
        signBadge.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10, c),
            new EmptyBorder(1, 6, 1, 6)
        ));
    }

    private JScrollPane buildHistoryBox() {
        historyArea = new JTextArea(3, 30);
        historyArea.setBackground(SURFACE);
        historyArea.setForeground(TEXT_DIM);
        historyArea.setFont(SMALL);
        historyArea.setEditable(false);
        historyArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        historyArea.setText("[ HISTORY EMPTY ]");

        JScrollPane sp = new JScrollPane(historyArea);
        sp.setBorder(new RoundedBorder(8, BORDER_CLR));
        sp.setBackground(SURFACE);
        sp.setMaximumSize(new Dimension(340, 70));
        sp.setPreferredSize(new Dimension(308, 65));
        return sp;
    }

    private void addHistory(String entry) {
        history.add(0, entry);
        if (history.size() > 8) history.remove(history.size() - 1);
        historyArea.setText(String.join("\n", history));
    }

    /** 
     * @return
     */
    private JPanel buildEquationPanel() {
        JPanel p = new RoundedPanel(16, PANEL);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(16, BORDER_CLR),
            new EmptyBorder(16, 16, 16, 16)
        ));
        p.setPreferredSize(new Dimension(290, 720));

        JLabel title = new JLabel(" MY EQUATION ");
        title.setFont(TITLE);
        title.setForeground(ACCENT2);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(vgap(12));

        // Type selector
        JLabel typeLabel = styledLabel("EQUATION TYPE");
        p.add(typeLabel);
        p.add(vgap(4));

        eqTypeBox = new JComboBox<>(new String[]{
            "LINEAR  (ax + b = c)",
            "QUADRATIC  (ax² + bx + c = 0)",
            "CUBIC  (ax³ + bx² + cx + d = 0)",
            "SYSTEM 2×2  (ax+by=c, dx+ey=f)",
            "EXPRESSION EVAL  f(x) at x"
        });
        styleCombo(eqTypeBox);
        eqTypeBox.addActionListener(e -> refreshEqInputs());
        p.add(eqTypeBox);
        p.add(vgap(10));

        eqInputPanel = new JPanel();
        eqInputPanel.setLayout(new BoxLayout(eqInputPanel, BoxLayout.Y_AXIS));
        eqInputPanel.setBackground(PANEL);
        eqInputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(eqInputPanel);
        p.add(vgap(10));

        JButton solveBtn = new JButton(" FINAL ANSWER");
        solveBtn.setFont(MONO_B);
        solveBtn.setBackground(ACCENT2);
        solveBtn.setForeground(BG);
        solveBtn.setFocusPainted(false);
        solveBtn.setBorderPainted(false);
        solveBtn.setOpaque(true);
        solveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        solveBtn.setMaximumSize(new Dimension(258, 36));
        solveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        solveBtn.addActionListener(e -> solveEquation());
        solveBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { solveBtn.setBackground(ACCENT2.brighter()); }
            public void mouseExited(MouseEvent e)  { solveBtn.setBackground(ACCENT2); }
        });
        p.add(solveBtn);
        p.add(vgap(10));

        eqResultArea = new JTextArea(10, 25);
        eqResultArea.setBackground(SURFACE);
        eqResultArea.setForeground(TEXT_DIM);
        eqResultArea.setFont(MONO);
        eqResultArea.setEditable(false);
        eqResultArea.setLineWrap(true);
        eqResultArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        eqResultArea.setText("[ AWAITING INPUT... ]");
        JScrollPane sp = new JScrollPane(eqResultArea);
        sp.setBorder(new RoundedBorder(8, BORDER_CLR));
        sp.setBackground(SURFACE);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(258, 200));
        p.add(sp);

        refreshEqInputs();
        return p;
    }

    private void refreshEqInputs() {
        eqInputPanel.removeAll();
        int idx = eqTypeBox.getSelectedIndex();
        String[][][] allConfigs = {
            {{"a (coeff of x)","2"}, {"b (constant)","3"}, {"c (right side)","7"}},
            {{"a (x²)","1"},         {"b (x)","-5"},        {"c (constant)","6"}},
            {{"a (x³)","1"},         {"b (x²)","-6"},       {"c (x)","11"},        {"d (constant)","-6"}},
            {{"Eq1: a","2"},         {"Eq1: b","1"},         {"Eq1: c (=)","5"},   {"Eq2: d","1"},         {"Eq2: e","3"}, {"Eq2: f (=)","10"}},
            {{"Expression (use x)","x*x - 4*x + 3"}, {"x value","2"}}
        };
        String[][] configs = allConfigs[idx];

        for (int i = 0; i < configs.length; i++) {
            eqInputPanel.add(styledLabel(configs[i][0]));
            eqInputPanel.add(vgap(3));
            JTextField tf = new JTextField(configs[i][1]);
            styleTextField(tf);
            eqFields[i] = tf;
            eqInputPanel.add(tf);
            eqInputPanel.add(vgap(7));
        }
        eqInputPanel.revalidate();
        eqInputPanel.repaint();
    }

    private void solveEquation() {
        int idx = eqTypeBox.getSelectedIndex();
        StringBuilder sb = new StringBuilder();

        try {
            switch (idx) {
                case 0 -> solveLinear(sb);
                case 1 -> solveQuadratic(sb);
                case 2 -> solveCubic(sb);
                case 3 -> solveSystem(sb);
                case 4 -> solveExpression(sb);
            }
        } catch (Exception e) {
            sb.append("ERROR: ").append(e.getMessage());
        }
        eqResultArea.setForeground(POSITIVE);
        eqResultArea.setText(sb.toString());
    }

    private double fv(int i) { return Double.parseDouble(eqFields[i].getText().trim()); }
    private String sv(int i) { return eqFields[i].getText().trim(); }

    private void solveLinear(StringBuilder sb) {
        double a = fv(0), b = fv(1), c = fv(2);
        sb.append("LINEAR EQUATION\n");
        sb.append("──────────────────────\n");
        sb.append(fmt(a)).append("x + ").append(fmt(b)).append(" = ").append(fmt(c)).append("\n");
        sb.append(fmt(a)).append("x = ").append(fmt(c)).append(" - ").append(fmt(b))
          .append(" = ").append(fmt(c - b)).append("\n");
        if (a == 0) {
            if (b == c) sb.append("∞ solutions (identity)\n");
            else sb.append("NO SOLUTION\n");
        } else {
            double x = (c - b) / a;
            sb.append("x = ").append(fmt(c - b)).append(" ÷ ").append(fmt(a)).append("\n\n");
            sb.append("x = ").append(fmtNum(x)).append("\n");
            sb.append("Root is ").append(signLabel(x)).append("\n");
        }
    }

    private void solveQuadratic(StringBuilder sb) {
        double a = fv(0), b = fv(1), c = fv(2);
        sb.append("QUADRATIC EQUATION\n");
        sb.append("──────────────────────\n");
        sb.append(fmt(a)).append("x² + ").append(fmt(b)).append("x + ").append(fmt(c)).append(" = 0\n\n");
        double disc = b * b - 4 * a * c;
        sb.append("Δ = b²−4ac = ").append(fmtNum(disc)).append("\n\n");
        if (a == 0) { sb.append("Not quadratic (a = 0)\n"); return; }
        if (disc > 0) {
            double x1 = (-b + Math.sqrt(disc)) / (2 * a);
            double x2 = (-b - Math.sqrt(disc)) / (2 * a);
            sb.append("Δ > 0 → TWO REAL ROOTS\n");
            sb.append("x₁ = ").append(fmtNum(x1)).append("  [").append(signLabel(x1)).append("]\n");
            sb.append("x₂ = ").append(fmtNum(x2)).append("  [").append(signLabel(x2)).append("]\n");
        } else if (disc == 0) {
            double x = -b / (2 * a);
            sb.append("Δ = 0 → ONE REPEATED ROOT\n");
            sb.append("x = ").append(fmtNum(x)).append("  [").append(signLabel(x)).append("]\n");
        } else {
            double re = -b / (2 * a);
            double im = Math.sqrt(-disc) / (2 * a);
            sb.append("Δ < 0 → COMPLEX ROOTS\n");
            sb.append("x = ").append(fmtNum(re)).append(" ± ").append(fmtNum(im)).append("i\n");
        }
    }

    private void solveCubic(StringBuilder sb) {
        double a = fv(0), b = fv(1), c = fv(2), d = fv(3);
        sb.append("CUBIC EQUATION\n");
        sb.append("──────────────────────\n");
        sb.append(fmt(a)).append("x³ + ").append(fmt(b)).append("x² + ")
          .append(fmt(c)).append("x + ").append(fmt(d)).append(" = 0\n\n");
        sb.append("Numerical roots (Durand-Kerner):\n\n");
        double[][] roots = cubicRoots(a, b, c, d);
        char[] labels = {'₁','₂','₃'};
        for (int i = 0; i < 3; i++) {
            double re = roots[i][0], im = roots[i][1];
            String val;
            if (Math.abs(im) < 1e-6) {
                val = fmtNum(re) + "  [" + signLabel(re) + "]";
            } else {
                val = fmtNum(re) + (im >= 0 ? " + " : " - ") + fmtNum(Math.abs(im)) + "i  [complex]";
            }
            sb.append("x").append(labels[i]).append(" = ").append(val).append("\n");
        }
    }

    private void solveSystem(StringBuilder sb) {
        double a = fv(0), b = fv(1), c = fv(2), d = fv(3), e = fv(4), f = fv(5);
        sb.append("2×2 LINEAR SYSTEM\n");
        sb.append("──────────────────────\n");
        sb.append(fmt(a)).append("x + ").append(fmt(b)).append("y = ").append(fmt(c)).append("\n");
        sb.append(fmt(d)).append("x + ").append(fmt(e)).append("y = ").append(fmt(f)).append("\n\n");
        double det = a * e - b * d;
        sb.append("det = ").append(fmt(a)).append("·").append(fmt(e))
          .append(" − ").append(fmt(b)).append("·").append(fmt(d))
          .append(" = ").append(fmtNum(det)).append("\n\n");
        if (Math.abs(det) < 1e-10) {
            sb.append("NO UNIQUE SOLUTION (det = 0)\n");
        } else {
            double x = (c * e - b * f) / det;
            double y = (a * f - c * d) / det;
            sb.append("x = ").append(fmtNum(x)).append("  [").append(signLabel(x)).append("]\n");
            sb.append("y = ").append(fmtNum(y)).append("  [").append(signLabel(y)).append("]\n");
        }
    }

    private void solveExpression(StringBuilder sb) {
        String expr = sv(0).replace("^", "**").replace("**", "^");
        double xVal = fv(1);
        String substituted = expr.replace("x", "(" + xVal + ")");
        sb.append("EXPRESSION EVALUATOR\n");
        sb.append("──────────────────────\n");
        sb.append("f(x) = ").append(sv(0)).append("\n");
        sb.append("x = ").append(fmtNum(xVal)).append("\n\n");
        try {
            double result = evalExpr(substituted);
            sb.append("f(").append(fmtNum(xVal)).append(") = ").append(fmtNum(result)).append("\n");
            sb.append("Result is ").append(signLabel(result)).append("\n");
        } catch (Exception e) {
            sb.append("Parse error: ").append(e.getMessage()).append("\n");
        }
    }

    private double[][] cubicRoots(double a, double b, double c, double d) {
        if (a == 0) return new double[][]{{0,0},{0,0},{0,0}};
        double p = b/a, q = c/a, r = d/a;
        double[] z0r = {0.4, -0.4, -0.4}, z0i = {0.9, 0.9, -0.9};
        for (int iter = 0; iter < 200; iter++) {
            for (int k = 0; k < 3; k++) {
                double[] f = cAdd(cAdd(cAdd(cPow3(z0r[k], z0i[k]),
                    cScale(cPow2(z0r[k], z0i[k]), p)),
                    cScale(new double[]{z0r[k],z0i[k]}, q)),
                    new double[]{r, 0});
                double dr = 1, di = 0;
                for (int j = 0; j < 3; j++) {
                    if (j == k) continue;
                    double[] diff = {z0r[k]-z0r[j], z0i[k]-z0i[j]};
                    double[] prod = cMul(new double[]{dr,di}, diff);
                    dr = prod[0]; di = prod[1];
                }
                double[] step = cDiv(f, new double[]{dr, di});
                z0r[k] -= step[0]; z0i[k] -= step[1];
            }
        }
        return new double[][]{{z0r[0],z0i[0]},{z0r[1],z0i[1]},{z0r[2],z0i[2]}};
    }

    private double[] cAdd(double[] a, double[] b) { return new double[]{a[0]+b[0], a[1]+b[1]}; }
    private double[] cMul(double[] a, double[] b) { return new double[]{a[0]*b[0]-a[1]*b[1], a[0]*b[1]+a[1]*b[0]}; }
    private double[] cDiv(double[] a, double[] b) {
        double d = b[0]*b[0]+b[1]*b[1];
        return new double[]{(a[0]*b[0]+a[1]*b[1])/d, (a[1]*b[0]-a[0]*b[1])/d};
    }
    private double[] cScale(double[] a, double s) { return new double[]{a[0]*s, a[1]*s}; }
    private double[] cPow2(double r, double i) { return cMul(new double[]{r,i}, new double[]{r,i}); }
    private double[] cPow3(double r, double i) { return cMul(cPow2(r,i), new double[]{r,i}); }

    private void setupKeyboard() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() != KeyEvent.KEY_PRESSED) return false;
            if (e.getSource() instanceof JTextField || e.getSource() instanceof JTextArea) return false;
            int k = e.getKeyCode(); char c = e.getKeyChar();

            // Support numeric keypad input regardless of Num Lock state
            switch (k) {
                case KeyEvent.VK_NUMPAD0 -> { appendNum("0"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD1 -> { appendNum("1"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD2 -> { appendNum("2"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD3 -> { appendNum("3"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD4 -> { appendNum("4"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD5 -> { appendNum("5"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD6 -> { appendNum("6"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD7 -> { appendNum("7"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD8 -> { appendNum("8"); updateDisplay(); return true; }
                case KeyEvent.VK_NUMPAD9 -> { appendNum("9"); updateDisplay(); return true; }
                case KeyEvent.VK_ADD     -> { appendOp("+"); updateDisplay(); return true; }
                case KeyEvent.VK_SUBTRACT-> { appendOp("-"); updateDisplay(); return true; }
                case KeyEvent.VK_MULTIPLY-> { appendOp("*"); updateDisplay(); return true; }
                case KeyEvent.VK_DIVIDE  -> { appendOp("/"); updateDisplay(); return true; }
                case KeyEvent.VK_DECIMAL -> { appendDecimal(); updateDisplay(); return true; }
            }

            if (c >= '0' && c <= '9') { appendNum(String.valueOf(c)); updateDisplay(); return true; }
            switch (k) {
                case KeyEvent.VK_ENTER, KeyEvent.VK_EQUALS -> { calculate(); updateDisplay(); return true; }
                case KeyEvent.VK_BACK_SPACE -> { backspace(); updateDisplay(); return true; }
                case KeyEvent.VK_ESCAPE     -> { clearAll();  updateDisplay(); return true; }
                case KeyEvent.VK_PERIOD     -> { appendDecimal(); updateDisplay(); return true; }
            }
            switch (c) {
                case '+' -> { appendOp("+"); updateDisplay(); return true; }
                case '-' -> { appendOp("-"); updateDisplay(); return true; }
                case '*' -> { appendOp("*"); updateDisplay(); return true; }
                case '/' -> { appendOp("/"); updateDisplay(); return true; }
                case '%' -> { appendOp("%"); updateDisplay(); return true; }
                case '(' -> { appendChar("("); updateDisplay(); return true; }
                case ')' -> { appendChar(")"); updateDisplay(); return true; }
            }
            return false;
        });
    }

    private String fmtNum(double v) {
        if (Double.isNaN(v))      return "NaN";
        if (Double.isInfinite(v)) return v > 0 ? "∞" : "-∞";
        if (v == Math.floor(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
        DecimalFormat df = new DecimalFormat("#.##########");
        return df.format(v);
    }

    private String fmt(double v) {
        if (v == Math.floor(v)) return String.valueOf((long)v);
        return String.valueOf(v);
    }

    private String signLabel(double v) {
        return v > 0 ? "POSITIVE" : v < 0 ? "NEGATIVE" : "ZERO";
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Consolas", Font.PLAIN, 10));
        l.setForeground(TEXT_DIM);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton styledTab(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Consolas", Font.PLAIN, 11));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBackground(SURFACE);
        b.setForeground(TEXT_DIM);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(SURFACE);
        tf.setForeground(TEXT);
        tf.setCaretColor(TEXT);
        tf.setFont(MONO);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(6, BORDER_CLR),
            new EmptyBorder(6, 10, 6, 10)
        ));
        tf.setMaximumSize(new Dimension(258, 34));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(SURFACE);
        cb.setForeground(TEXT);
        cb.setFont(MONO);
        cb.setBorder(new RoundedBorder(6, BORDER_CLR));
        cb.setMaximumSize(new Dimension(258, 34));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private Component vgap(int h) {
        return Box.createRigidArea(new Dimension(0, h));
    }

    static class RoundedPanel extends JPanel {
        private int radius; private Color bg;
        RoundedPanel(int r, Color bg) { this.radius = r; this.bg = bg; setOpaque(false); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius*2, radius*2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedBorder extends AbstractBorder {
        private int radius; private Color color;
        RoundedBorder(int r, Color c) { this.radius = r; this.color = c; }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w-1, h-1, radius*2, radius*2);
            g2.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }
}
