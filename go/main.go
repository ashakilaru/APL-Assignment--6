package main

import (
	"fmt"
	"log"
	"os"
	"sync"
)

func main() {
	SetupLogging()

	// Create output file
	outputFile, err := os.Create("output.txt")
	if err != nil {
		log.Fatalf("Failed to create output file: %v", err)
	}
	defer outputFile.Close()

	// Channels
	taskChan := make(chan Task)
	resultChan := make(chan string)
	doneChan := make(chan bool)

	var wg sync.WaitGroup

	numWorkers := 3
	numTasks := 10

	// Start workers
	for i := 1; i <= numWorkers; i++ {
		go Worker(i, taskChan, resultChan, doneChan)
	}

	// Add tasks
	go func() {
		for i := 1; i <= numTasks; i++ {
			task := Task{
				ID:       i,
				Data:     fmt.Sprintf("Data %d", i),
				Duration: 500, // simulate 0.5 second of processing
			}
			taskChan <- task
		}
		close(taskChan)
	}()

	// Handle results
	wg.Add(1)
	go func() {
		defer wg.Done()
		for i := 0; i < numTasks; i++ {
			result := <-resultChan
			_, err := outputFile.WriteString(result + "\n")
			if err != nil {
				log.Printf("Error writing result: %v", err)
			}
		}
	}()

	// Wait for workers to finish
	for i := 0; i < numWorkers; i++ {
		<-doneChan
	}

	close(resultChan)
	wg.Wait()

	log.Println("All tasks processed successfully.")
	fmt.Println("Processing complete. Check output.txt for results.")
}
