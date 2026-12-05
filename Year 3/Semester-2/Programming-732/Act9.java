import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;

public class Act9 {

    public static void main(String[] args) {

        /*
         * SwingUtilities.invokeLater() ensures that the Swing
         * interface is created on the Event Dispatch Thread (EDT).
         *
         * The EDT is responsible for creating, displaying and
         * updating Swing components and processing user events.
         *
         * () -> { } is a lambda expression containing the code
         * that must be executed on the EDT.
         */
        SwingUtilities.invokeLater(() -> {

            /*
             * Create the main application window.
             *
             * The text passed to the JFrame constructor is displayed
             * in the title bar.
             */
            JFrame frame = new JFrame("University Table and Tree Demo");

            /*
             * Set the initial width and height of the frame.
             *
             * Width  = 700 pixels
             * Height = 400 pixels
             */
            frame.setSize(700, 400);

            /*
             * Position the frame in the centre of the screen.
             */
            frame.setLocationRelativeTo(null);
            /*
             * Close the Java application when the user closes
             * the frame.
             */
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            /*
             * Set the layout of the JFrame.
             *
             * GridLayout arranges components in equally sized cells.
             *
             * Syntax:
             *
             *     new GridLayout(rows, columns, horizontalGap, verticalGap)
             *
             * 1  = one row
             * 2  = two columns
             * 10 = horizontal gap between the components
             * 0  = no vertical gap is needed because there is only one row
             *
             * This layout places the table and tree side by side.
             */
            frame.setLayout(new GridLayout(1, 2, 10, 0));

            /*
             * Call the custom method that creates the table panel.
             *
             * The returned JPanel is stored in tablePanel.
             */
            JPanel tablePanel = createTablePanel();

            /*
             * Call the custom method that creates the tree panel.
             *
             * The returned JPanel is stored in treePanel.
             */
            JPanel treePanel = createTreePanel();

            /*
             * Add the two completed panels to the frame.
             *
             * GridLayout places components in the order in which
             * they are added:
             *
             * First cell  = tablePanel
             * Second cell = treePanel
             */
            frame.add(tablePanel);
            frame.add(treePanel);

            /*
             * Display the completed frame.
             *
             * A JFrame is hidden by default, so setVisible(true)
             * is required to show it.
             */
            frame.setVisible(true);
        });
    }

    /*
     * CUSTOM METHOD 1: createTablePanel()
     *
     * This method creates the table and all components belonging
     * to the table section.
     *
     * Method header:
     *
     *     public static JPanel createTablePanel()
     *
     * public:
     * The method can be accessed from outside the Main class.
     *
     * static:
     * The method belongs to the Main class. This allows main(),
     * which is also static, to call it directly.
     *
     * JPanel:
     * This is the method's return type. The method must return
     * a JPanel.
     *
     * ():
     * The empty parentheses mean that the method does not receive
     * any arguments.
     */
    public static JPanel createTablePanel() {

        /*
         * Create the panel that will contain the table section.
         *
         * BorderLayout is set when the panel is created.
         *
         * The heading will be placed in the NORTH region and the
         * scroll pane containing the table will be placed in the
         * CENTER region.
         */
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        /*
         * Add empty spacing around the inside edges of the panel.
         *
         * The values represent:
         *
         *     top, left, bottom, right
         */
        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 5)
        );

        /*
         * Create a heading for the table section.
         *
         * SwingConstants.CENTER positions the text in the centre
         * of the JLabel.
         */
        JLabel tableHeading =
                new JLabel("Student Results", SwingConstants.CENTER);

        /*
         * Create an array containing the table's column headings.
         *public
         * String[] indicates that this is an array of String values.
         *
         * The table will contain three columns:
         *
         * - Name
         * - Course
         * - Marks
         */
        String[] columns = {
                "Name",
                "Course",
                "Marks"
        };

        /*
         * Create a two-dimensional array containing the table data.
         *
         * Object[][] means that the array contains rows and columns
         * and may store different object types.
         *
         * Each inner set of braces represents one table row.
         *
         * For example:
         *
         * {"Josh", "Software Engineering", 60}
         *
         * Name   = Josh
         * Course = Software Engineering
         * Marks  = 60
         */
        Object[][] data = {
                {"Josh", "Software Engineering", 60},
                {"Farah", "Cybersecurity", 95},
                {"kia", "Accounting", 80}
        };

        /*
         * Create a DefaultTableModel.
         *
         * A table model stores and manages the data displayed
         * by a JTable.
         *
         * The constructor receives:
         *
         * 1. data    - the rows of table data
         * 2. columns - the table's column headings
         */
        DefaultTableModel tableModel = new DefaultTableModel(data, columns);

        /*
         * Create the JTable and pass the table model to its
         * constructor.
         *
         * The JTable uses the model to determine:
         *
         * - the number of rows;
         * - the number of columns;
         * - the column headings; and
         * - the values displayed in each cell.
         */
        JTable table = new JTable(tableModel);

        /*
         * Make the table use the full height of the scroll pane's
         * visible area, even if only a few rows are available.
         *
         * This produces a more complete table background.
         */
        table.setFillsViewportHeight(true);

        /*
         * Allow the table to use the available width of its
         * container by resizing its columns automatically.
         */
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        /*
         * Place the JTable inside a JScrollPane.
         *
         * The JScrollPane provides scroll bars when the table
         * becomes larger than the available display area.
         *
         * It also ensures that the table's column headings remain
         * visible above the table data.
         *
         * The JTable should therefore be placed inside the
         * JScrollPane instead of being added directly to the panel.
         */
        JScrollPane tableScrollPane =
                new JScrollPane(table);

        /*
         * Add the heading to the top of the table panel.
         */
        panel.add(tableHeading, BorderLayout.NORTH);

        /*
         * Add the scroll pane to the centre of the panel.
         *
         * BorderLayout.CENTER allows the scroll pane to expand
         * and occupy the available space.
         */
        panel.add(tableScrollPane, BorderLayout.CENTER);

        /*
         * Return the completed table panel to main().
         */
        return panel;
    }

    /*
     * CUSTOM METHOD 2: createTreePanel()
     *
     * This method creates the JTree and all components belonging
     * to the tree section.
     *
     * The method returns a completed JPanel to main().
     */
    public static JPanel createTreePanel() {

        /*
         * Create the panel that will contain the tree section.
         *
         * The heading will appear at the top and the scrollable
         * tree will occupy the centre.
         */
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        /*
         * Add spacing around the inside edges of the panel.
         */
        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 10, 10)
        );

        /*
         * Create a heading for the tree section.
         */
        JLabel treeHeading = new JLabel("University Structure", SwingConstants.CENTER);

        /*
         * A JTree displays hierarchical information.
         *
         * Hierarchical data is arranged in levels using parent
         * and child relationships.
         *
         * DefaultMutableTreeNode represents one item, or node,
         * in the tree.
         *
         * Create the root node called University.
         *
         * The root is the highest node in the hierarchy.
         */
        DefaultMutableTreeNode root =
                new DefaultMutableTreeNode("University");

        /*
         * Create the Faculty of IT node.
         *
         * This node will become a child of University and a parent
         * of the qualifications belonging to the faculty.
         */
        DefaultMutableTreeNode facultyIT =
                new DefaultMutableTreeNode("Faculty of IT");

        /*
         * Create the Software Engineering node and add it directly
         * to the Faculty of IT node.
         *
         * The add() method creates a parent-child relationship.
         */
        facultyIT.add(
                new DefaultMutableTreeNode("Software Engineering")
        );

        /*
         * Add Cybersecurity as another child of Faculty of IT.
         */
        facultyIT.add(
                new DefaultMutableTreeNode("Cybersecurity")
        );

        /*
         * Create the Faculty of Commerce node.
         */
        DefaultMutableTreeNode facultyCommerce =
                new DefaultMutableTreeNode("Faculty of Commerce");

        /*
         * Add Accounting as a child of Faculty of Commerce.
         */
        facultyCommerce.add(
                new DefaultMutableTreeNode("Accounting")
        );

        /*
         * Add both faculty nodes to the University root node.
         *
         * The resulting hierarchy is:
         *
         * University
         * ├── Faculty of IT
         * │   ├── Software Engineering
         * │   └── Cybersecurity
         * └── Faculty of Commerce
         *     └── Accounting
         */
        root.add(facultyIT);
        root.add(facultyCommerce);

        /*
         * Create the JTree using the University root node.
         *
         * JTree reads the parent-child relationships beginning
         * with the root node and displays the complete hierarchy.
         */
        JTree tree = new JTree(root);

        /*
         * Display the small handles that allow the user to expand
         * or collapse the tree nodes.
         */
        tree.setShowsRootHandles(true);

        /*
         * Set the number of visible rows the tree would prefer
         * to display.
         */
        tree.setVisibleRowCount(10);

        /*
         * Expand the first row.
         *
         * Row 0 represents the University root node.
         * Expanding it makes the faculty nodes visible when the
         * application opens.
         */
        tree.expandRow(0);

        /*
         * Place the JTree inside a JScrollPane.
         *
         * The scroll pane allows the user to scroll through the
         * hierarchy if it becomes larger than the visible area.
         */
        JScrollPane treeScrollPane =
                new JScrollPane(tree);

        /*
         * Add the heading to the top of the tree panel.
         */
        panel.add(treeHeading, BorderLayout.NORTH);

        /*
         * Add the scroll pane containing the tree to the centre.
         */
        panel.add(treeScrollPane, BorderLayout.CENTER);

        /*
         * Return the completed tree panel to main().
         */
        return panel;
    }
}