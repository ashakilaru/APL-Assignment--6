package main

import "fmt"

// Task represents a unit of work
type Task struct {
	ID       int
	Data     string
	Duration int // simulated processing time in milliseconds
}

// Process simulates task processing
func (t Task) Process() (string, error) {
	// Simulated data processing
	result := fmt.Sprintf("Task %d processed: %s", t.ID, t.Data)
	return result, nil
}
