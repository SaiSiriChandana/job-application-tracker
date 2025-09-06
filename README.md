# Job Tracker - Notion Style

A modern, Notion-inspired job application tracker built with Java + SQLite backend and vanilla JavaScript frontend.

## Features

### 🎨 Modern UI
- Clean, Notion-style interface with cards and smooth animations
- Responsive design that works on desktop and mobile
- Color-coded status indicators
- Hover effects and smooth transitions

### 📊 Dashboard
- Real-time statistics showing total jobs, applied, interviews, offers, and rejections
- Visual cards with icons for each status type

### 🔍 Search & Filter
- Real-time search across company names, roles, status, and notes
- Filter by job status (Applied, Interview, Offer, Rejected)
- Sort by applied date or company name

### ✏️ CRUD Operations
- Add new job applications with detailed information
- Edit existing applications
- Delete applications with confirmation
- Form validation for required fields

### 📅 Enhanced Data
- Applied date tracking
- Interview date scheduling
- Notes section for additional information
- Status management with color coding

### 📤 Export
- Export all jobs to CSV format
- Includes all job details and dates

## Quick Start

### Prerequisites
- Java 17 or higher
- Modern web browser

### Running the Application

1. **Start the Server**
   ```bash
   # Double-click compile_and_run.bat
   # OR run manually:
   javac -cp "lib\sqlite-jdbc-3.50.3.0.jar" -d out src\*.java
   java -cp "out;lib\sqlite-jdbc-3.50.3.0.jar" JobTrackerServer
   ```

2. **Open the Web Interface**
   - Open `web/index.html` in your browser
   - The server runs on `http://localhost:8000`

### API Endpoints

- `GET /jobs` - Get all jobs
- `POST /jobs` - Add new job
- `PUT /jobs` - Update existing job
- `DELETE /jobs?id={id}` - Delete job
- `GET /jobs/search?q={term}` - Search jobs
- `GET /jobs/filter?status={status}` - Filter by status
- `GET /jobs/stats` - Get statistics
- `GET /jobs/export` - Export to CSV

## Project Structure

```
java project/
├── src/
│   ├── JobTrackerServer.java    # Main server with HTTP handlers
│   ├── DatabaseHandler.java     # SQLite database operations
│   └── JobApplication.java      # Job data model
├── web/
│   ├── index.html              # Main web interface
│   ├── style.css               # Notion-style CSS
│   └── script.js               # Frontend JavaScript
├── lib/
│   └── sqlite-jdbc-3.50.3.0.jar
├── out/                        # Compiled Java classes
├── jobtracker.db              # SQLite database
└── compile_and_run.bat        # Easy startup script
```

## Database Schema

```sql
CREATE TABLE jobs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    company TEXT NOT NULL,
    role TEXT NOT NULL,
    status TEXT NOT NULL,
    applied_date TEXT,
    interview_date TEXT,
    notes TEXT
);
```

## Features in Detail

### Job Cards
- Each job is displayed as a card with company logo area
- Status badges with color coding
- Applied and interview dates
- Notes preview
- Edit and delete buttons (appear on hover)

### Modal Forms
- Clean modal popup for adding/editing jobs
- Form validation
- Date pickers for applied and interview dates
- Textarea for notes

### Search & Filter
- Real-time search as you type
- Filter dropdown for status
- Sort options for different criteria
- Empty state when no results found

### Responsive Design
- Mobile-friendly layout
- Touch-friendly buttons
- Adaptive grid system
- Optimized for all screen sizes

## Customization

### Colors
The app uses a neutral color palette inspired by Notion:
- Primary: #2383e2 (blue)
- Success: #10b981 (green)
- Warning: #f59e0b (amber)
- Danger: #ef4444 (red)
- Neutral: #9b9a97 (gray)

### Status Colors
- Applied: Blue (#2383e2)
- Interview: Amber (#f59e0b)
- Offer: Green (#10b981)
- Rejected: Red (#ef4444)

## Troubleshooting

### Server Won't Start
- Ensure Java 17+ is installed
- Check if port 8000 is available
- Verify SQLite JDBC driver is in lib/ folder

### Frontend Issues
- Open browser developer tools (F12) to check for errors
- Ensure server is running on localhost:8000
- Check CORS settings if running from file://

### Database Issues
- Database file is created automatically
- Check file permissions in project directory
- Verify SQLite JDBC driver compatibility

## License

This project is open source and available under the MIT License.
