# file-system

A **Java-based file system utility** for managing drives, folders, files, and ZIP archives.  
It offers a structured, modular design with logging, utility helpers, validation, and clear separation of concerns.

## 📦 Project Structure

```
file-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/github/filesystem/
│   │   │       ├── cli/         # Command-line entry points
│   │   │       ├── core/        # Core business logic and services
│   │   │       ├── entity/      # POJOs representing Drive, Folder, File, Zip
│   │   │       ├── enums/       # Enumerations (e.g., file types)
│   │   │       ├── exception/   # Custom exceptions
│   │   │       ├── helper/      # Utility/helper classes
│   │   │       └── validation/  # Validation logic
│   │   └── resources/           # Config files (e.g., log4j2.xml)
│   └── test/
│       └── java/                # Unit tests
├── pom.xml
└── README.md
```

## 🗂 Package Overview

| Package | Purpose                                                  |
|---------|----------------------------------------------------------|
| **io.github.filesystem.cli** | CLI entry points for running the application             |
| **io.github.filesystem.core** | Core logic for file system operations                    |
| **io.github.filesystem.entity** | Entity classes like `Drive`, `Folder`, `Zip`, `TextFile` |
| **io.github.filesystem.enums** | Enumerations (e.g., file type constants)                 |
| **io.github.filesystem.exception** | Custom exceptions for error handling                     |
| **io.github.filesystem.helper** | Helper methods for reusable operations                   |
| **io.github.filesystem.validation** | Validation rules and utilities                           |

## ⚙️ Technologies & Dependencies

From `pom.xml`:

| Dependency | Version | Purpose |
|------------|---------|---------|
| **org.slf4j:slf4j-api** | 2.0.17 | Logging API abstraction |
| **org.apache.logging.log4j:log4j-slf4j2-impl** | 2.25.1 | SLF4J binding for Log4j2 |
| **org.apache.logging.log4j:log4j-api** | 2.25.1 | Log4j2 API |
| **org.apache.logging.log4j:log4j-core** | 2.25.1 | Log4j2 core implementation |
| **org.apache.commons:commons-lang3** | 3.18.0 | String, object, and number utilities |
| **org.projectlombok:lombok** | 1.18.38 | Reduce boilerplate code |
| **org.junit.jupiter:junit-jupiter-engine** | 5.13.3 | Unit testing engine |

---

## 🛠 Requirements

- **Java 23**
- **Maven 3.9+**
- IDE (IntelliJ IDEA or Eclipse recommended)

---

## 📥 Installation

```bash
git clone https://github.com/yukesh/file-system.git
cd file-system
mvn clean package
```
---

## ▶️ Running

Run directly via Maven
```bash
mvn exec:java -Dexec.mainClass="io.github.filesystem.cli.FileSystemCLI"
```

Build a Runnable JAR
```bash
mvn clean package
java -jar target/file-system-1.0-dev-shaded.jar
```
---

## 💻 CLI Commands

| Aliases                  | Description                          |
|--------------------------|------------------------------------|
| C / c / create           | Create a drive, folder, or file    |
| D / d / delete           | Delete an item                     |
| M / m / move             | Move an item to another location   |
| W / w / write            | Write content to a file            |
| l / ls / list            | List contents of a folder or drive |
| Q / q / exit / quit      | Exit the application               |
| h / help / Help          | Show help information              |

---
