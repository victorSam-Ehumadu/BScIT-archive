import javax.swing.*;
// Import Swing components for GUI (Graphical User Interface)
// JFrame is the window, JLabel is the text displayed inside the window
import java.awt.*;
import java.util.Timer;
// Import Timer class for scheduling tasks to run in the future
// Timer can run tasks repeatedly or once after a delay
import java.util.TimerTask;
// Import TimerTask class which represents the task that Timer will run
// Each TimerTask defines the work to perform when the Timer triggers it

public class Act10 {

    /*
     * Store the current countdown value.
     *
     * The variable is declared static because it is used by
     * the static methods in this class.
     */
    private static int countdown = 10;

    public static void main(String[] args) {

        /*
         * SwingUtilities.invokeLater() ensures that the Swing
         * interface is created on the Event Dispatch Thread (EDT).
         *
         * The EDT is responsible for creating, displaying and
         * updating Swing components.
         */
        SwingUtilities.invokeLater(() -> {

            /*
             * MAIN METHOD RESPONSIBILITY: FRAME CODE
             *
             * Create the main application window.
             */
            JFrame frame = new JFrame("Countdown Timer");
            frame.setSize(400,200);

            /*
             * End the application when the frame is closed.
             */
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            /*
             * Call createCountdownPanel() to create the components
             * displayed inside the frame.
             *
             * The returned JPanel is stored in countdownPanel.
             */
            JPanel countdownPanel = createCountdownPanel();

            /*
             * Add the completed panel to the frame.
             *
             * A JFrame uses BorderLayout by default. Because no
             * region is specified, the panel is added to the
             * CENTER region.
             */
            frame.add(countdownPanel);

            /*
             * Set the width and height of the frame.
             */
            frame.setSize(300, 180);

            /*
             * Position the frame in the centre of the screen.
             */
            frame.setLocationRelativeTo(null);

            /*
             * Display the completed frame.
             */
            frame.setVisible(true);
        });
    }

    /*
     * CUSTOM METHOD 1: createCountdownPanel()
     *
     * This method is responsible for creating the panel and
     * the Swing components displayed inside it.
     *
     * The method returns a JPanel to the main() method.
     */
    public static JPanel createCountdownPanel() {

        /*
         * Create the panel and set its layout at the same time.
         *
         * GridBagLayout places the label in the centre of
         * the panel.
         */
        JPanel panel = new JPanel(new GridBagLayout());

        /*
         * Create a JLabel to display the countdown.
         *
         * The + operator joins the String "Countdown: " with
         * the value stored in the countdown variable.
         *
         * The initial label text will be:
         *
         *     Countdown: 10
         */
        JLabel countdownLabel =
                new JLabel("Countdown: " + countdown);

        /*
         * Change the appearance of the label.
         *
         * getFont() retrieves the label's current font.
         *
         * deriveFont() creates a modified version of the font.
         *
         * Font.BOLD makes the text bold.
         *
         * 24f sets the font size to 24. The letter f indicates
         * that the value is a float.
         */
        countdownLabel.setFont(
                countdownLabel.getFont().deriveFont(
                        Font.BOLD,
                        24f
                )
        );

        /*
         * Add the label to the panel.
         *
         * GridBagLayout centres the label horizontally and
         * vertically.
         */
        panel.add(countdownLabel);

        /*
         * Start the countdown and pass the label to the method.
         *
         * Passing countdownLabel allows startCountdown() to
         * update the same label displayed on the panel.
         */
        startCountdown(countdownLabel);

        /*
         * Return the completed panel to the main() method.
         */
        return panel;
    }

    /*
     * CUSTOM METHOD 2: startCountdown()
     *
     * This method controls the countdown functionality.
     *
     * It receives the JLabel that must be updated.
     *
     * The method has a void return type because it performs
     * an action but does not return a value.
     * startCountdown() is not called directly in main() because
     * the timer needs access to the countdownLabel, and that label
     * is created inside createCountdownPanel().
     */
    public static void startCountdown(JLabel countdownLabel) {

        /*
         * Create a Timer.
         *
         * java.util.Timer is used to schedule a task for future
         * or repeated execution.
         *
         * The argument true creates a daemon timer. A daemon
         * timer will not prevent the application from closing.
         */
        Timer timer = new Timer(true);

        /*
         * Create a TimerTask.
         *
         * TimerTask is an abstract class representing the work
         * that the Timer must perform.
         *
         * An anonymous inner class is used because the run()
         * method must be completed.
         */
        TimerTask countdownTask = new TimerTask() {

            /*
             * @Override shows that this run() method replaces
             * the run() method inherited from TimerTask.
             *
             * The Timer calls run() every second.
             */
            @Override
            public void run() {

                /*
                 * Decrease the countdown value by one.
                 *
                 * The -- operator subtracts 1 from the current
                 * value.
                 */
                countdown--;

                /*
                 * Store a copy of the current countdown value.
                 *
                 * final means that currentValue cannot be changed
                 * after it has been assigned.
                 *
                 * This value can then be used safely inside the
                 * following lambda expression.
                 */
                final int currentValue = countdown;

                /*
                 * A TimerTask runs on a separate background thread.
                 *
                 * Swing components must be updated on the Event
                 * Dispatch Thread.
                 *
                 * SwingUtilities.invokeLater() sends the label
                 * update to the EDT.
                 */
                SwingUtilities.invokeLater(() -> {

                    /*
                     * If the countdown is still above zero,
                     * display its current value.
                     */
                    if (currentValue > 0) {

                        countdownLabel.setText(
                                "Countdown: " + currentValue
                        );

                    } else {

                        /*
                         * When the countdown reaches zero,
                         * display the final message.
                         */
                        countdownLabel.setText("Time's Up!");
                    }
                });

                /*
                 * Stop the task and timer when the countdown
                 * reaches zero.
                 */
                if (currentValue <= 0) {

                    /*
                     * cancel() refers to the current TimerTask.
                     * It prevents this task from running again.
                     */
                    cancel();

                    /*
                     * timer.cancel() stops the Timer and removes
                     * any remaining scheduled tasks.
                     */
                    timer.cancel();
                }
            }
        };

        /*
         * Schedule the countdown task.
         *
         * Syntax:
         *
         * timer.scheduleAtFixedRate(task, delay, period);
         *
         * countdownTask:
         * The task that must be executed.
         *
         * First 1000:
         * Wait 1 000 milliseconds before the first execution.
         *
         * Second 1000:
         * Repeat the task every 1 000 milliseconds.
         *
         * 1 000 milliseconds is equal to 1 second.
         */
        timer.scheduleAtFixedRate(
                countdownTask,
                1000,
                1000
        );
    }
}

