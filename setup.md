# Setup Instructions

## Prerequisites
- Java 17 or higher
- Modern web browser

## Quick Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd java-project
   ```

2. **Download SQLite JDBC Driver**
   - Download `sqlite-jdbc-3.50.3.0.jar` from [Maven Central](https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc/3.50.3.0)
   - Place it in the `lib/` folder

3. **Run the application**
   ```bash
   # Windows
   compile_and_run.bat
   
   # Or manually
   javac -cp "lib\sqlite-jdbc-3.50.3.0.jar" -d out src\*.java
   java -cp "out;lib\sqlite-jdbc-3.50.3.0.jar" JobTrackerServer
   ```

4. **Open the web interface**
   - Open `web/index.html` in your browser
   - The server runs on `http://localhost:8000`

## Features
- ✅ Modern Notion-style UI
- ✅ Light/Dark theme toggle
- ✅ CRUD operations (Create, Read, Update, Delete)
- ✅ Search and filter functionality
- ✅ Dashboard with statistics
- ✅ CSV export
- ✅ Responsive design
- ✅ SQLite database

## File Structure
```
java project/
├── src/                    # Java source files
├── web/                    # Frontend files
├── lib/                    # Dependencies (SQLite JDBC)
├── out/                    # Compiled classes (ignored by git)
├── jobtracker.db          # Database (ignored by git)
├── compile_and_run.bat    # Windows startup script
├── README.md              # Project documentation
└── .gitignore            # Git ignore rules
```

## Security Notes
- Database file is excluded from git (contains user data)
- No sensitive information in source code
- Safe to push to public GitHub repository
