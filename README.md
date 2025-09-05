# BoulderStats - KiipeilymuistioOhjelma

BoulderStats is a desktop application for tracking and analyzing bouldering/climbing sessions. It allows users to log climbing sessions, record routes, view statistics, and visualize progress over time.

## Features

- **Session Logging:** Add, edit, and delete climbing sessions with details such as date, duration, location, routes, and whether you climbed with others.
- **Route Tracking:** Record multiple routes per session, including difficulty (Font grade), attempts, style, and comments.
- **Statistics:** View total sessions, average and total duration, highest grade climbed, and average grade. Visualize stats with custom charts.
- **Calendar View:** See your climbing activity in monthly and weekly calendar formats.
- **Data Filtering:** Filter sessions and routes by date, location, difficulty, duration, and more.
- **Modern UI:** Built with ScalaFX for a responsive and visually appealing interface.

## Getting Started

### Prerequisites

- [Java 17+](https://adoptium.net/)
- [SBT](https://www.scala-sbt.org/) (Scala Build Tool)

### Build & Run

1. **Clone the repository:**
   ```sh
   git clone <repo-url>
   cd KiipeilymuistioOhjelma
   ```

2. **Run the application:**
   ```sh
   sbt run
   ```

### Project Structure

- `src/main/scala/app/BoulderStats.scala` - Main entry point.
- `src/main/scala/GUI/` - UI components (Home, Calendar, Stats, Data forms).
- `src/main/scala/controller/` - Business logic and data management.
- `src/main/scala/model/` - Data models (Session, Route, FontGrade, etc.).
- `src/main/scala/storage/` - File and index handlers for session persistence.
- `data/` - Session data and index files.

### Data Storage

Sessions are stored as JSON files in `data/sessions/`. The session index is maintained in `data/session_index.json`.

## Usage

- **Add Session:** Click "New Session" on the Home screen, fill in details, and save.
- **View Calendar:** Switch to Calendar tab to see sessions by date.
- **Analyze Stats:** Use the Stats tab to view and filter statistics.
- **Manage Data:** Use the Data tab to search, edit, or delete sessions and routes.

## Dependencies

- [ScalaFX](https://www.scalafx.org/) (`scalafx_3`)
- [ControlsFX](https://github.com/controlsfx/controlsfx)
- [Play JSON](https://github.com/playframework/play-json)

See [`build.sbt`](build.sbt) for full dependency list.

## License

This project is for educational purposes.

---

**Author:**
Kaj Mildh