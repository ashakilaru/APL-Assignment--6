package main

import (
	"log"
	"os"
)

// SetupLogging configures a log file
func SetupLogging() {
	file, err := os.OpenFile("system.log", os.O_CREATE|os.O_WRONLY|os.O_APPEND, 0666)
	if err != nil {
		log.Println("Could not create log file, logging to console")
		return
	}
	log.SetOutput(file)
}
