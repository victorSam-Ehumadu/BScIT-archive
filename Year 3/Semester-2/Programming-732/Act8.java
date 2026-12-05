import javax.swing.*;
import java.awt.*;

public class Act8 {

    public static void main(String[] args) {

        /*
         * SwingUtilities is a utility class supplied by Java Swing.
         *
         * invokeLater() schedules the GUI code to run on the
         * Event Dispatch Thread, commonly called the EDT.
         *
         * The EDT is responsible for:
         *
         * - creating and displaying Swing components;
         * - responding to user actions;
         * - processing events; and
         * - updating the interface.
         *
         * The following syntax is a lambda expression:
         *
         *     () -> {
         *         // Code to execute
         *     }
         *
         * The code inside the lambda expression will be executed
         * on the Event Dispatch Thread.
         */
        SwingUtilities.invokeLater(() -> {

            /*
             * Create the main application window.
             *
             * JFrame represents the main window of a Swing
             * application.
             *
             * The text supplied to the constructor is displayed
             * in the frame's title bar.
             */
            JFrame frame = new JFrame("Scrollable Text Area");

            /*
             * End the Java application when the user closes
             * the frame.
             */
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            /*
             * Call the custom method that creates the text-editing
             * section of the application.
             *
             * createTextPanel() creates:
             *
             * - the instruction label;
             * - the JTextArea;
             * - the JScrollPane;
             * - the Print Text button; and
             * - the button's functionality.
             *
             * The completed JPanel is returned and stored in
             * the variable textPanel.
             */
            JPanel textPanel = createTextPanel();

            /*
             * Add the completed panel to the frame.
             *
             * A JFrame uses BorderLayout by default. When no region
             * is specified, the component is added to the CENTER
             * region.
             */
            frame.add(textPanel);

            /*
             * Set the initial width and height of the frame.
             *
             * Width  = 500 pixels
             * Height = 350 pixels
             */
            frame.setSize(400, 350);

            /*
             * Passing null to setLocationRelativeTo() places the
             * frame in the centre of the screen.
             */
            frame.setLocationRelativeTo(null);

            /*
             * Display the completed frame.
             *
             * A JFrame is hidden by default, so setVisible(true)
             * must be used to show it.
             */
            frame.setVisible(true);
        });
    }

    /*
     * CUSTOM METHOD: createTextPanel()
     *
     * This method creates the components required for the
     * text-editing section of the application.
     *
     * Method header:
     *
     *     public static JPanel createTextPanel()
     *
     * public:
     * The method can be accessed from outside the Main class.
     *
     * static:
     * The method belongs to the Main class. This allows the static
     * main() method to call it directly.
     *
     * JPanel:
     * This is the return type. The method must return a JPanel.
     *
     * createTextPanel:
     * This is the name of the method.
     *
     * ():
     * The empty parentheses mean that the method does not receive
     * any arguments.
     */
    public static JPanel createTextPanel() {

        /*
         * Create the main panel and set its layout at the same time.
         *
         * JPanel is a container used to hold and organise other
         * Swing components.
         *
         * BorderLayout divides the panel into five possible regions:
         *
         * - NORTH
         * - SOUTH
         * - EAST
         * - WEST
         * - CENTER
         *
         * The horizontal and vertical gaps between the regions
         * are both set to 10 pixels.
         */
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        /*
         * Create an empty border around the inside of the panel.
         *
         * The values represent:
         *
         *     top, left, bottom, right
         *
         * This prevents the components from touching the edges
         * of the frame.
         */
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        /*
         * Create an instruction label.
         *
         * JLabel displays short, non-editable text.
         *
         * The label tells the user what information should be
         * entered into the text area.
         */
        JLabel instructionLabel =
                new JLabel("Enter your essay or feedback below:");

        /*
         * Create a JTextArea called textArea.
         *
         * JTextArea is a Swing component used to enter and display
         * multiple lines of text.
         *
         * The two values passed to the constructor represent:
         *
         *     new JTextArea(rows, columns)
         *
         * 10 = preferred number of visible text rows
         * 35 = preferred number of character columns
         *
         * These values help Java calculate the text area's preferred
         * size. They do not limit the amount of text the user can enter.
         */
        JTextArea textArea = new JTextArea(5, 15);

        /*
         * setLineWrap(true) allows a long line of text to continue
         * automatically on the next display line.
         *
         * Without line wrapping, the text would continue horizontally
         * beyond the visible width of the text area.
         */
        textArea.setLineWrap(true);

        /*
         * setWrapStyleWord(true) tells the text area to wrap text
         * between complete words.
         *
         * For example, Java will move an entire word to the next
         * line instead of splitting the word in the middle.
         *
         * Word wrapping works when line wrapping has been enabled.
         */
        textArea.setWrapStyleWord(true);

        /*
         * Place the typing cursor at the beginning of the text area.
         *
         * The number 0 represents the first character position.
         */
        textArea.setCaretPosition(0);

        /*
         * Create a JScrollPane and place the JTextArea inside it.
         *
         * A JScrollPane is a container that provides a scrollable
         * view of another component.
         *
         * The JTextArea itself does not automatically display
         * scroll bars. It must be placed inside a JScrollPane.
         *
         * Constructor syntax:
         *
         * new JScrollPane(
         *         component,
         *         verticalScrollBarPolicy,
         *         horizontalScrollBarPolicy
         * );
         */
        JScrollPane scrollPane = new JScrollPane(
                textArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        /*
         * VERTICAL_SCROLLBAR_AS_NEEDED means:
         *
         * The vertical scroll bar is displayed only when the text
         * becomes longer than the visible height of the text area.
         *
         * HORIZONTAL_SCROLLBAR_NEVER means:
         *
         * A horizontal scroll bar will not be displayed.
         *
         * A horizontal scroll bar is unnecessary because line
         * wrapping has been enabled.
         */

        /*
         * Create the button that the user will click to display
         * the entered text.
         *
         * The text passed to the JButton constructor becomes
         * the text displayed on the button.
         */
        JButton printButton = new JButton("Print Text");

        /*
         * EVENT HANDLING
         *
         * A Swing application is event-driven. The program waits
         * for the user to perform an action.
         *
         * addActionListener() attaches a listener to the button.
         *
         * When the button is clicked, an ActionEvent occurs and
         * the code inside the lambda expression is executed.
         *
         * event represents the ActionEvent. We do not need to use
         * the event information directly in this activity.
         */
        printButton.addActionListener(event -> {

            /*
             * getText() retrieves all the text currently contained
             * in the JTextArea.
             *
             * The returned text is stored in the String variable
             * called content.
             */
            String content = textArea.getText();

            /*
             * trim() removes unnecessary whitespace from the
             * beginning and end of the text.
             *
             * isEmpty() returns true when the resulting String
             * contains no characters.
             *
             * This condition checks whether the user has entered
             * any meaningful text.
             */
            if (content.trim().isEmpty()) {

                /*
                 * Display a warning dialog if the text area is empty.
                 *
                 * showMessageDialog() arguments:
                 *
                 * 1. panel
                 *    The parent component. The dialog appears relative
                 *    to this panel.
                 *
                 * 2. "Please enter..."
                 *    The message displayed inside the dialog.
                 *
                 * 3. "No Text Entered"
                 *    The title displayed in the dialog's title bar.
                 *
                 * 4. JOptionPane.WARNING_MESSAGE
                 *    Displays the dialog with a warning icon.
                 */
                JOptionPane.showMessageDialog(
                        panel,
                        "Please enter some text before printing.",
                        "No Text Entered",
                        JOptionPane.WARNING_MESSAGE
                );

            } else {

                /*
                 * Display the text entered by the user.
                 *
                 * JOptionPane.INFORMATION_MESSAGE displays an
                 * information icon in the dialog box.
                 */
                JOptionPane.showMessageDialog(
                        panel,
                        content,
                        "Your Entered Text",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        /*
         * Add the components to the panel.
         *
         * The instruction label is placed at the top.
         */
        panel.add(instructionLabel, BorderLayout.NORTH);

        /*
         * Place the scroll pane in the CENTER region.
         *
         * The CENTER region expands to occupy the available space.
         *
         * Notice that the JScrollPane is added to the panel—not the
         * JTextArea. The text area is already contained inside the
         * scroll pane.
         */
        panel.add(scrollPane, BorderLayout.CENTER);

        /*
         * Place the Print Text button at the bottom of the panel.
         */
        panel.add(printButton, BorderLayout.SOUTH);

        /*
         * Return the completed panel to main().
         *
         * In main(), the returned panel is received here:
         *
         *     JPanel textPanel = createTextPanel();
         */
        return panel;
    }
}