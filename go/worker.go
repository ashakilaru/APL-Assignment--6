package main

import (
	"fmt"
	"log"
	"time"
)

// Worker handles tasks sent through the task channel
func Worker(id int, taskChan <-chan Task, resultChan chan<- string, doneChan chan<- bool) {
	log.Printf("Worker %d started.\n", id)

	for task := range taskChan {
		log.Printf("Worker %d received task %d\n", id, task.ID)

		// Simulate processing delay
		time.Sleep(time.Duration(task.Duration) * time.Millisecond)

		// Process task
		result, err := task.Process()
		if err != nil {
			log.Printf("Worker %d error on task %d: %v\n", id, task.ID, err)
			continue
		}

		log.Printf("Worker %d completed task %d\n", id, task.ID)

		// Send result to the result channel
		resultChan <- fmt.Sprintf("[Worker %d] %s", id, result)
	}

	log.Printf("Worker %d exiting.\n", id)
	doneChan <- true
}
