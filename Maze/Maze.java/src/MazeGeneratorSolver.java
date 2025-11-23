import javax.swing.*;
import java.awt.*;
import java.util.*;

public class MazeGeneratorSolver extends JFrame {
    public static final int CANVAS_SIZE = 500;
    public static final Color WALL_COLOR = Color.BLACK;
    public static final Color PATH_COLOR = Color.WHITE;
    public static final Color START_COLOR = new Color(76, 175, 80);
    public static final Color END_COLOR = new Color(244, 67, 54);
    public static final Color SOLUTION_COLOR = new Color(33, 150, 243);
    public static final Color VISITED_COLOR = new Color(255, 215, 0);

    private JSpinner widthSpinner;
    private JSpinner heightSpinner;
    private JButton generateBtn;
    private JButton solveBtn;
    private JButton clearBtn;
    private MazePanel mazePanel;
    private JLabel statusLabel;
    private MazeGenerator currentMaze;
    private boolean isSolving = false;

    public MazeGeneratorSolver() {
        initializeUI();
        generateMaze();
    }

    private void initializeUI() {
        setTitle("Maze Generator & Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(0, 0, new Color(102, 126, 234), 
                                                         getWidth(), getHeight(), new Color(118, 75, 162));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel controlsPanel = createControlsPanel();
        mainPanel.add(controlsPanel, BorderLayout.NORTH);
        mazePanel = new MazePanel();
        mazePanel.setPreferredSize(new Dimension(CANVAS_SIZE + 20, CANVAS_SIZE + 20));
        mazePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(mazePanel, BorderLayout.CENTER);
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        Color backgroundColor = color.brighter();
        button.setBackground(backgroundColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });
        button.setOpaque(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        return button;
    }

    private JPanel createControlsPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setOpaque(false);
        panel.add(new JLabel("Width:"));
        widthSpinner = new JSpinner(new SpinnerNumberModel(25, 5, 50, 1));
        panel.add(widthSpinner);
        panel.add(new JLabel("Height:"));
        heightSpinner = new JSpinner(new SpinnerNumberModel(25, 5, 50, 1));
        panel.add(heightSpinner);
        generateBtn = createStyledButton("Generate", Color.GREEN);
        generateBtn.addActionListener(e -> generateMaze());
        panel.add(generateBtn);
        solveBtn = createStyledButton("Solve", Color.CYAN);
        solveBtn.addActionListener(e -> solveMaze());
        solveBtn.setEnabled(false);
        panel.add(solveBtn);
        clearBtn = createStyledButton("Clear", Color.ORANGE);
        clearBtn.addActionListener(e -> clearMaze());
        panel.add(clearBtn);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        statusLabel = new JLabel("Click 'Generate Maze' to start!", JLabel.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(statusLabel, BorderLayout.NORTH);
        JPanel legendPanel = createLegendPanel();
        panel.add(legendPanel, BorderLayout.CENTER);
        JLabel infoLabel = new JLabel("<html><center>This maze generator uses a randomized depth-first search algorithm.<br/>The solver uses the A* pathfinding algorithm to find the optimal path.</center></html>", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(infoLabel, BorderLayout.SOUTH);
        return panel;
    }
    private JPanel createLegendPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setOpaque(false);
        addLegendItem(panel, "Wall", WALL_COLOR);
        addLegendItem(panel, "Path", PATH_COLOR);
        addLegendItem(panel, "Start", START_COLOR);
        addLegendItem(panel, "End", END_COLOR);
        addLegendItem(panel, "Solution", SOLUTION_COLOR);
        addLegendItem(panel, "Visited", VISITED_COLOR);
        return panel;
    }
    private void addLegendItem(JPanel panel, String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(20, 20));
        colorBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        item.add(colorBox);
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        item.add(label);
        panel.add(item);
    }
    private void generateMaze() {
        int width = (Integer) widthSpinner.getValue();
        int height = (Integer) heightSpinner.getValue();
        if (width % 2 == 0) width++;
        if (height % 2 == 0) height++;
        updateStatus("Generating maze");
        currentMaze = new MazeGenerator(width, height);
        currentMaze.generateMaze();
        mazePanel.setMaze(currentMaze);
        solveBtn.setEnabled(true);
        updateStatus("Click 'Solve Maze' to find the path if it exists");
    }
    private void solveMaze() {
        if (currentMaze == null || isSolving) return;
        isSolving = true;
        solveBtn.setEnabled(false);
        updateStatus("Solving maze");
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                MazeSolver solver = new MazeSolver(currentMaze, mazePanel);
                MazeSolver.SolutionResult result = solver.solve();
                SwingUtilities.invokeLater(() -> {
                    if (result.path.size() > 0) {
                        mazePanel.setSolution(result.path, result.visited);
                        updateStatus("Path length: " + result.path.size() + " steps");
                    } else {
                        updateStatus("No solutions");
                    }
                    isSolving = false;
                    solveBtn.setEnabled(true);
                });
                return null;
            }
        };
        worker.execute();
    }
    private void clearMaze() {
        currentMaze = null;
        mazePanel.clear();
        solveBtn.setEnabled(false);
        updateStatus("Please click the generate button to create the new maze");
    }
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MazeGeneratorSolver().setVisible(true);
        });
    }
}
class MazePanel extends JPanel {
    private MazeGenerator maze;
    private java.util.List<Point> solution;
    private java.util.List<Point> visited;
    private int cellSize;
    public MazePanel() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        solution = new ArrayList<>();
        visited = new ArrayList<>();
    }
    public void setMaze(MazeGenerator maze) {
        this.maze = maze;
        this.cellSize = Math.min(MazeGeneratorSolver.CANVAS_SIZE / maze.getWidth(), 
                                MazeGeneratorSolver.CANVAS_SIZE / maze.getHeight());
        solution.clear();
        visited.clear();
        repaint();
    }
    public void setSolution(java.util.List<Point> solution, java.util.List<Point> visited) {
        this.solution = new ArrayList<>(solution);
        this.visited = new ArrayList<>(visited);
        repaint();
    }
    public void clear() {
        maze = null;
        solution.clear();
        visited.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (maze == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int[][] mazeData = maze.getMaze();
        int width = maze.getWidth();
        int height = maze.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = mazeData[y][x] == 1 ? MazeGeneratorSolver.WALL_COLOR : MazeGeneratorSolver.PATH_COLOR;
                if (visited.contains(new Point(x, y))) {
                    color = MazeGeneratorSolver.VISITED_COLOR;
                }
                if (solution.contains(new Point(x, y))) {
                    color = MazeGeneratorSolver.SOLUTION_COLOR;
                }
                if (x == 1 && y == 1) color = MazeGeneratorSolver.START_COLOR;
                if (x == width - 2 && y == height - 2) color = MazeGeneratorSolver.END_COLOR;
                g2d.setColor(color);
                g2d.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }
    }
}
class MazeGenerator {
    private int width;
    private int height;
    private int[][] maze;

    public MazeGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        this.maze = new int[height][width];
    }
    private void initializeMaze() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                maze[y][x] = 1; // 1 = wall, 0 = path
            }
        }
    }
    public void generateMaze() {
        initializeMaze();
        Stack<Point> stack = new Stack<>();
        stack.push(new Point(1, 1));
        maze[1][1] = 0;
        int[][] directions = {{0, -2}, {2, 0}, {0, 2}, {-2, 0}};
        Random random = new Random();
        while (!stack.isEmpty()) {
            Point current = stack.peek();
            java.util.List<Point> neighbors = new ArrayList<>();
            for (int[] dir : directions) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];
                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1 && maze[ny][nx] == 1) {
                    neighbors.add(new Point(nx, ny));
                }
            }
            if (!neighbors.isEmpty()) {
                Point next = neighbors.get(random.nextInt(neighbors.size()));
                int wallX = current.x + (next.x - current.x) / 2;
                int wallY = current.y + (next.y - current.y) / 2;
                maze[wallY][wallX] = 0;
                maze[next.y][next.x] = 0;
                stack.push(next);
            } else {
                stack.pop();
            }
        }
        maze[1][1] = 0;
        maze[height - 2][width - 2] = 0;
    }

    public int[][] getMaze() {
        return maze;
    }
    public int getWidth() {
        return width;
    }
    public int getHeight() {
        return height;
    }
}
class MazeSolver {
    private MazeGenerator maze;
    private int width;
    private int height;
    private Point start;
    private Point end;
    private MazePanel panel;
    public static class SolutionResult {
        public java.util.List<Point> path;
        public java.util.List<Point> visited;

        public SolutionResult(java.util.List<Point> path, java.util.List<Point> visited) {
            this.path = path;
            this.visited = visited;
        }
    }
    public MazeSolver(MazeGenerator maze, MazePanel panel) {
        this.maze = maze;
        this.width = maze.getWidth();
        this.height = maze.getHeight();
        this.start = new Point(1, 1);
        this.end = new Point(width - 2, height - 2);
        this.panel = panel;
    }
    private int heuristic(Point a, Point b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }
    private java.util.List<Point> getNeighbors(Point node) {
        java.util.List<Point> neighbors = new ArrayList<>();
        int[][] directions = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

        for (int[] dir : directions) {
            int nx = node.x + dir[0];
            int ny = node.y + dir[1];

            if (nx >= 0 && nx < width && ny >= 0 && ny < height && maze.getMaze()[ny][nx] == 0) {
                neighbors.add(new Point(nx, ny));
            }
        }
        return neighbors;
    }
    public SolutionResult solve() {
        PriorityQueue<AStarNode> openSet = new PriorityQueue<>();
        Set<String> closedSet = new HashSet<>();
        Map<String, Point> cameFrom = new HashMap<>();
        Map<String, Integer> gScore = new HashMap<>();
        java.util.List<Point> visitedPoints = new ArrayList<>();

        openSet.add(new AStarNode(start, 0, heuristic(start, end)));
        gScore.put(pointToString(start), 0);

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.poll();
            String currentStr = pointToString(current.point);

            if (current.point.equals(end)) {
                java.util.List<Point> path = new ArrayList<>();
                Point temp = current.point;
                while (temp != null) {
                    path.add(0, temp);
                    temp = cameFrom.get(pointToString(temp));
                }
                return new SolutionResult(path, visitedPoints);
            }

            closedSet.add(currentStr);
            visitedPoints.add(new Point(current.point));
            SwingUtilities.invokeLater(() -> {
                panel.setSolution(new ArrayList<>(), visitedPoints);
            });

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            for (Point neighbor : getNeighbors(current.point)) {
                String neighborStr = pointToString(neighbor);
                if (closedSet.contains(neighborStr)) continue;
                int tentativeGScore = gScore.get(currentStr) + 1;
                if (!gScore.containsKey(neighborStr) || tentativeGScore < gScore.get(neighborStr)) {
                    cameFrom.put(neighborStr, current.point);
                    gScore.put(neighborStr, tentativeGScore);
                    int fScore = tentativeGScore + heuristic(neighbor, end);
                    openSet.add(new AStarNode(neighbor, tentativeGScore, fScore));
                }
            }
        }
        return new SolutionResult(new ArrayList<>(), visitedPoints);
    }
    private String pointToString(Point p) {
        return p.x + "," + p.y;
    }
    private static class AStarNode implements Comparable<AStarNode> {
        Point point;
        int gScore; 
        int fScore;
        public AStarNode(Point point, int gScore, int fScore) {
            this.point = point;
            this.gScore = gScore;
            this.fScore = fScore;
        }
        @Override
        public int compareTo(AStarNode other) {
            return Integer.compare(this.fScore, other.fScore);
        }
    }
}
