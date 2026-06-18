import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.Scanner;

/**
 * Represents a single schedulable task.
 * Higher 'priority' value = more urgent.
 */
class Task {
    private static int counter = 0;

    private final int id;
    private final String name;
    private final int priority;
    private final int sequence; // used to break ties (FIFO order)

    public Task(String name, int priority) {
        this.id = ++counter;
        this.name = name;
        this.priority = priority;
        this.sequence = counter;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getPriority() { return priority; }
    public int getSequence() { return sequence; }

    @Override
    public String toString() {
        return String.format("Task[id=%d, name='%s', priority=%d]", id, name, priority);
    }
}

/**
 * Manages tasks using a PriorityQueue so the highest-priority task
 * is always executed next. Equal priorities are resolved FIFO.
 */
class TaskScheduler {
    private final PriorityQueue<Task> queue;

    public TaskScheduler() {
        Comparator<Task> byPriorityThenOrder =
                Comparator.comparingInt(Task::getPriority).reversed()
                          .thenComparingInt(Task::getSequence);
        this.queue = new PriorityQueue<>(byPriorityThenOrder);
    }

    public void addTask(String name, int priority) {
        Task task = new Task(name, priority);
        queue.offer(task);
        System.out.println("Added: " + task);
    }

    public Task executeNextTask() {
        Task task = queue.poll();
        if (task != null) {
            System.out.println("Executing: " + task);
        } else {
            System.out.println("No tasks to execute.");
        }
        return task;
    }

    public Task peekNextTask() {
        return queue.peek();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    /**
     * Displays every pending task in priority order without
     * removing anything from the real queue.
     */
    public void viewAllTasks() {
        if (queue.isEmpty()) {
            System.out.println("No tasks pending.");
            return;
        }
        PriorityQueue<Task> copy = new PriorityQueue<>(queue);
        System.out.println("--- Pending Tasks (priority order) ---");
        int rank = 1;
        while (!copy.isEmpty()) {
            System.out.println(rank++ + ". " + copy.poll());
        }
    }
}

public class TaskSchedulingSystem {
    public static void main(String[] args) {
        TaskScheduler scheduler = new TaskScheduler();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n===== TASK SCHEDULING SYSTEM =====");
            System.out.println("1. Add Task");
            System.out.println("2. View All Tasks");
            System.out.println("3. Execute Highest Priority Task");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter task name: ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Task name cannot be empty.");
                        break;
                    }
                    System.out.print("Enter task priority (higher number = more urgent): ");
                    String priorityInput = scanner.nextLine().trim();
                    try {
                        int priority = Integer.parseInt(priorityInput);
                        scheduler.addTask(name, priority);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid priority. Please enter a whole number.");
                    }
                    break;

                case "2":
                    scheduler.viewAllTasks();
                    break;

                case "3":
                    scheduler.executeNextTask();
                    break;

                case "4":
                    running = false;
                    System.out.println("Exiting Task Scheduling System. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
            }
        }

        scanner.close();
    }
}