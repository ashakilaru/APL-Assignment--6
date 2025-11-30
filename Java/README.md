# Multi-threaded Data Processing System

## Overview
This repository contains implementations of a multi-threaded data processing system in **Java** and **Go**. The system simulates multiple worker threads processing tasks from a shared queue and saving results to a shared resource.

## Java Implementation
- `DataProcessingSystem.java` contains the complete Java program.
- Uses `BlockingQueue` for thread-safe task access.
- Workers managed using `ExecutorService`.
- Shared results list is synchronized.
- Exception handling via try-catch blocks.
- Logs task start, completion, and errors.

### Run Instructions
```bash
javac DataProcessingSystem.java
java DataProcessingSystem
