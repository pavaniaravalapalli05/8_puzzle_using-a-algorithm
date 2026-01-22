import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.*;

class Node {
    int[][] state;
    int x, y, g, h, f;
    Node parent;

    Node(int[][] state, int x, int y, int g, int h, Node parent) {
        this.state = state;
        this.x = x;
        this.y = y;
        this.g = g;
        this.h = h;
        this.f = g + h;
        this.parent = parent;
    }
}

public class EightPuzzleAStarSimulation extends JFrame {

    private final int[][] INITIAL = {
            {1, 2, 3},
            {4, 0, 6},
            {7, 5, 8}
    };

    private final int[][] GOAL = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
    };

    private JLabel[][] puzzleCells = new JLabel[3][3];
    private java.util.List<Node> solutionPath;
    private int step = 0;

    private JTextArea logArea;
    private JLabel stepLabel;

    public EightPuzzleAStarSimulation() {
        setTitle("8-Puzzle Problem – A* Search Simulation");
        setSize(980, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(20, 20, 20));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createPuzzleBoard(), BorderLayout.CENTER);
        add(createLogPanel(), BorderLayout.EAST);
        add(createBottomPanel(), BorderLayout.SOUTH);

        solutionPath = solvePuzzle();
        updateBoard(INITIAL);
    }

    // ---------------- TOP PANEL ----------------
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 80, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        panel.add(createTablePanel("Initial State", INITIAL));
        panel.add(createTablePanel("Goal State", GOAL));

        return panel;
    }

    private JPanel createTablePanel(String title, int[][] data) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(new Color(20, 20, 20));

        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(label, BorderLayout.NORTH);

        JTable table = new JTable(3, 3);
        table.setEnabled(false);
        table.setFont(new Font("Segoe UI", Font.BOLD, 18));
        table.setRowHeight(50);               // height adjusted for 4cm
        table.setBackground(Color.WHITE);
        table.setBorder(new LineBorder(Color.BLACK, 2));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        center.setBorder(new LineBorder(Color.BLACK, 1));

        for (int i = 0; i < 3; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(50); // width adjusted
            table.getColumnModel().getColumn(i).setCellRenderer(center);
            for (int j = 0; j < 3; j++) {
                table.setValueAt(data[i][j] == 0 ? "" : data[i][j], i, j);
            }
        }

        table.setPreferredScrollableViewportSize(new Dimension(150, 150));
        panel.add(table, BorderLayout.CENTER);

        return panel;
    }

    // ---------------- PUZZLE BOARD ----------------
    private JPanel createPuzzleBoard() {
        JPanel panel = new JPanel(new GridLayout(3, 3, 10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(Color.WHITE, 2),
                "A* Search Simulation Board",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                Color.WHITE
        ));

        Font font = new Font("Segoe UI", Font.BOLD, 42);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(new Color(0, 153, 204));
                cell.setForeground(Color.WHITE);
                cell.setFont(font);
                cell.setBorder(new LineBorder(Color.BLACK, 2));
                puzzleCells[i][j] = cell;
                panel.add(cell);
            }
        }
        return panel;
    }

    // ---------------- LOG PANEL ----------------
    private JScrollPane createLogPanel() {
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(35, 35, 35));
        logArea.setForeground(Color.WHITE);
        logArea.append("A* Algorithm Execution Log\n\n");

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(300, 0));
        return scroll;
    }

    // ---------------- BOTTOM PANEL ----------------
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(20, 20, 20));

        stepLabel = new JLabel("Step: 0");
        stepLabel.setForeground(Color.WHITE);
        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton next = new JButton("Next Move");
        JButton reset = new JButton("Restart");

        next.setFont(new Font("Segoe UI", Font.BOLD, 14));
        reset.setFont(new Font("Segoe UI", Font.BOLD, 14));

        next.addActionListener(e -> nextStep());
        reset.addActionListener(e -> reset());

        panel.add(stepLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(next);
        panel.add(reset);

        return panel;
    }

    // ---------------- LOGIC ----------------
    private void updateBoard(int[][] state) {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                puzzleCells[i][j].setText(state[i][j] == 0 ? "" : String.valueOf(state[i][j]));
    }

    private void nextStep() {
        if (step < solutionPath.size()) {
            Node n = solutionPath.get(step);
            updateBoard(n.state);
            logArea.append("Step " + step +
                    "   g=" + n.g +
                    "   h=" + n.h +
                    "   f=" + n.f + "\n");
            stepLabel.setText("Step: " + step);
            step++;

            if (step == solutionPath.size())
                JOptionPane.showMessageDialog(this, "✔ Goal State Reached!");
        }
    }

    private void reset() {
        step = 0;
        logArea.setText("Simulation reset.\n\n");
        updateBoard(INITIAL);
        solutionPath = solvePuzzle();
        stepLabel.setText("Step: 0");
    }

    // ---------------- A* SEARCH ----------------
    private java.util.List<Node> solvePuzzle() {
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Set<String> closed = new HashSet<>();

        int bx = 0, by = 0;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (INITIAL[i][j] == 0) {
                    bx = i;
                    by = j;
                }

        open.add(new Node(copy(INITIAL), bx, by, 0, heuristic(INITIAL), null));

        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        while (!open.isEmpty()) {
            Node cur = open.poll();
            if (Arrays.deepEquals(cur.state, GOAL)) {
                java.util.List<Node> path = new ArrayList<>();
                while (cur != null) {
                    path.add(cur);
                    cur = cur.parent;
                }
                Collections.reverse(path);
                return path;
            }

            closed.add(encode(cur.state));

            for (int k = 0; k < 4; k++) {
                int nx = cur.x + dx[k];
                int ny = cur.y + dy[k];
                if (nx >= 0 && ny >= 0 && nx < 3 && ny < 3) {
                    int[][] next = copy(cur.state);
                    next[cur.x][cur.y] = next[nx][ny];
                    next[nx][ny] = 0;
                    if (!closed.contains(encode(next)))
                        open.add(new Node(next, nx, ny, cur.g + 1, heuristic(next), cur));
                }
            }
        }
        return new ArrayList<>();
    }

    private int heuristic(int[][] s) {
        int h = 0;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (s[i][j] != 0) {
                    int v = s[i][j] - 1;
                    h += Math.abs(i - v / 3) + Math.abs(j - v % 3);
                }
        return h;
    }

    private int[][] copy(int[][] s) {
        int[][] c = new int[3][3];
        for (int i = 0; i < 3; i++) c[i] = s[i].clone();
        return c;
    }

    private String encode(int[][] s) {
        StringBuilder sb = new StringBuilder();
        for (int[] r : s) for (int v : r) sb.append(v);
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EightPuzzleAStarSimulation().setVisible(true));
    }
}
