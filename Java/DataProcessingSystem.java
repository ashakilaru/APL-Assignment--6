import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

public class DataProcessingSystem {

    // Simple Task class
    static class Task {
        final int id;
        final String payload;

        Task(int id, String payload) {
            this.id = id;
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "Task{id=" + id + ", payload='" + payload + "'}";
        }
    }

    // Worker callable
    static class Worker implements Callable<Void> {
        private final BlockingQueue<Task> queue;
        private final List<String> results;
        private final int workerId;
        private final int processingMillis;

        Worker(int workerId, BlockingQueue<Task> queue, List<String> results, int processingMillis) {
            this.workerId = workerId;
            this.queue = queue;
            this.results = results;
            this.processingMillis = processingMillis;
        }

        @Override
        public Void call() {
            System.out.printf("[%s] Worker-%d started.%n", Instant.now(), workerId);
            try {
                while (true) {
                    Task t = queue.poll(200, TimeUnit.MILLISECONDS);
                    if (t == null) break; // queue empty, exit

                    try {
                        Thread.sleep(processingMillis); // simulate processing
                        String output = String.format("Worker-%d processed %s at %s", workerId, t, Instant.now());
                        results.add(output);
                        System.out.printf("[%s] Worker-%d completed task %d%n", Instant.now(), workerId, t.id);
                    } catch (InterruptedException ie) {
                        System.err.printf("[%s] Worker-%d interrupted.%n", Instant.now(), workerId);
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception ex) {
                        System.err.printf("[%s] Worker-%d error on task %d: %s%n", Instant.now(), workerId, t.id, ex.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                System.err.printf("[%s] Worker-%d interrupted while waiting.%n", Instant.now(), workerId);
                Thread.currentThread().interrupt();
            }
            System.out.printf("[%s] Worker-%d exiting.%n", Instant.now(), workerId);
            return null;
        }
    }

    public static void main(String[] args) {
        final int NUM_WORKERS = 4;
        final int NUM_TASKS = 20;
        final int PROCESSING_MS = 100;

        BlockingQueue<Task> queue = new LinkedBlockingQueue<>();
        List<String> results = Collections.synchronizedList(new ArrayList<>());

        // Populate tasks
        for (int i = 1; i <= NUM_TASKS; i++) {
            queue.add(new Task(i, "Payload_" + i));
        }

        ExecutorService executor = Executors.newFixedThreadPool(NUM_WORKERS);
        List<Future<Void>> futures = new ArrayList<>();

        // Start workers
        for (int i = 1; i <= NUM_WORKERS; i++) {
            futures.add(executor.submit(new Worker(i, queue, results, PROCESSING_MS)));
        }

        // Wait for all workers to complete
        for (Future<Void> f : futures) {
            try {
                f.get();
            } catch (InterruptedException | ExecutionException e) {
                System.err.println("Error waiting for worker completion: " + e.getMessage());
            }
        }

        executor.shutdown();

        // Write results to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("results.txt"))) {
            for (String r : results) {
                writer.write(r);
                writer.newLine();
            }
            System.out.println("Results written to results.txt");
        } catch (IOException e) {
            System.err.println("Error writing results: " + e.getMessage());
        }
    }
}
