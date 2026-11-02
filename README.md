# Sands

**Time, beautifully brewed.**

Sands is a quiet desktop clock, stopwatch, and sand timer built with JavaFX. Designed for Ubuntu, it combines a warm, minimal interface with an animated analog clock and hourglass.

## Features

- **Clock** — local time with analog and digital displays, plus the current date.
- **Stopwatch** — start, pause, resume, and reset elapsed time with hundredth-second precision.
- **Sand timer** — watch an animated hourglass count down a preset or custom duration.
- **Always on top** — pin the window above your other applications.
- **Keyboard control** — press **Space** to start or pause the stopwatch or timer.

## Requirements

- [JDK 25](https://jdk.java.net/25/)
- [Apache Maven](https://maven.apache.org/) 3.9 or newer
- A desktop environment capable of running JavaFX applications

Maven downloads the JavaFX dependencies automatically.

## Run the app

Clone the repository and start Sands through Maven:

```bash
git clone https://github.com/Dancan254/clock.git
cd clock
mvn javafx:run
```

## How to use

### Clock

Select **Clock** to see your local time and date. The clock starts in this mode when the app opens.

### Stopwatch

1. Select **Stopwatch**.
2. Click **Start**, or press **Space**, to begin counting.
3. Click **Pause**, or press **Space**, to pause. Use **Resume** to continue.
4. Click **Reset** to return to zero.

### Timer

1. Select **Timer**.
2. Choose a **5**, **10**, **25**, or **45** minute preset, or enter a custom duration and click **Set**.
3. Click **Start**, or press **Space**, to begin the countdown.
4. Press **Space** again to pause or resume. Click **Reset** to restore the selected duration.

Custom durations accept these formats:

| Input | Meaning |
| --- | --- |
| `90` | 90 minutes |
| `25:30` | 25 minutes, 30 seconds |
| `1:30:00` | 1 hour, 30 minutes |

The maximum timer duration is `99:59:59`. While the timer runs, the window title shows the remaining time; when it finishes, the title changes to **Time's up**.

### Keep Sands visible

Enable **Pin** in the top-right corner to keep the window above other windows. Disable it to restore normal window behavior.

## Build

To compile the app and create its JAR artifact:

```bash
mvn clean package
```

The artifact is written to `target/sands-1.0.0.jar`. Use `mvn javafx:run` to launch the application with its JavaFX runtime configured.

## Built with

- Java 25
- JavaFX 25
- Maven
