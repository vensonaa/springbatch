# Spring Batch Demo Application

A comprehensive Spring Batch application with a modern web interface for processing CSV data and managing batch jobs. Built with Spring Boot, SQLite, and a beautiful responsive frontend.

## 🚀 Features

### Core Functionality
- **CSV Data Processing**: Import and process CSV files containing user data
- **Batch Job Management**: Start, stop, and monitor batch job executions
- **Data Validation**: Comprehensive validation of user data during processing
- **SQLite Database**: Lightweight database for storing processed data and job metadata
- **Chunk-based Processing**: Efficient processing of large datasets in configurable chunks

### Web Interface
- **Modern Dashboard**: Beautiful, responsive dashboard with real-time statistics
- **Job Monitoring**: Real-time monitoring of batch job executions
- **File Upload**: Drag-and-drop CSV file upload with progress tracking
- **User Management**: View, search, and filter processed user data
- **Interactive Charts**: Visual representation of job statistics and user data

### Technical Features
- **Spring Batch 5.x**: Latest version with enhanced features
- **Spring Boot 3.2**: Modern Spring Boot with Java 17
- **SQLite**: Lightweight, serverless database
- **Thymeleaf**: Server-side templating for dynamic web pages
- **Bootstrap 5**: Modern, responsive UI framework
- **Font Awesome**: Beautiful icons throughout the interface

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Modern web browser

## 🛠️ Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd springbatch
```

### 2. Build the Application
```bash
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── config/
│   │   │   └── BatchConfig.java          # Spring Batch configuration
│   │   ├── controller/
│   │   │   ├── BatchController.java      # REST API endpoints
│   │   │   └── WebController.java        # Web page controllers
│   │   ├── model/
│   │   │   └── User.java                 # User entity
│   │   ├── processor/
│   │   │   └── UserItemProcessor.java    # Data validation and transformation
│   │   ├── reader/
│   │   │   └── CsvItemReader.java        # Custom CSV reader
│   │   ├── repository/
│   │   │   └── UserRepository.java       # Data access layer
│   │   ├── service/
│   │   │   └── BatchJobService.java      # Batch job management
│   │   ├── writer/
│   │   │   └── UserItemWriter.java       # Database writer
│   │   └── SpringBatchDemoApplication.java
│   └── resources/
│       ├── templates/
│       │   ├── dashboard.html            # Main dashboard
│       │   ├── jobs.html                 # Job management page
│       │   └── users.html                # User data page
│       ├── sample-data.csv               # Sample CSV data
│       └── application.properties        # Configuration
```

## 🎯 Usage

### 1. Dashboard Overview
- Visit `http://localhost:8080` to access the main dashboard
- View real-time statistics about processed users and job executions
- Monitor active batch jobs and their status

### 2. Upload and Process CSV Files
1. Navigate to the dashboard
2. Click on the upload area or drag-and-drop a CSV file
3. Ensure your CSV has the following headers:
   ```
   firstName,lastName,email,phoneNumber,department,salary,hireDate
   ```
4. Click "Start Processing" to begin the batch job
5. Monitor the job progress in real-time

### 3. Job Management
- Visit `/jobs` to view all job executions
- Start new jobs manually
- Stop running jobs
- View detailed job execution information
- Monitor step-by-step progress

### 4. User Data Management
- Visit `/users` to view processed user data
- Search and filter users by various criteria
- View user statistics and analytics
- Export user data (future enhancement)

## 📊 Sample CSV Format

Create a CSV file with the following structure:

```csv
firstName,lastName,email,phoneNumber,department,salary,hireDate
John,Doe,john.doe@example.com,+1-555-0101,Engineering,75000.00,2023-01-15 09:00:00
Jane,Smith,jane.smith@example.com,+1-555-0102,Marketing,65000.00,2023-02-20 10:30:00
Mike,Johnson,mike.johnson@example.com,+1-555-0103,Sales,70000.00,2023-03-10 14:15:00
```

## 🔧 Configuration

### Database Configuration
The application uses SQLite by default. The database file (`batch_demo.db`) will be created automatically in the project root.

### Batch Configuration
- **Chunk Size**: 10 records per chunk (configurable in `BatchConfig.java`)
- **Job Name**: `importUserJob`
- **Step Name**: `step1`

### Application Properties
Key configuration options in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:sqlite:batch_demo.db
spring.jpa.hibernate.ddl-auto=create-drop

# Batch
spring.batch.job.enabled=false
spring.batch.jdbc.initialize-schema=always

# Server
server.port=8080

# File Upload
spring.servlet.multipart.max-file-size=10MB
```

## 🎨 UI Features

### Dashboard
- **Statistics Cards**: Real-time metrics with animated backgrounds
- **File Upload Area**: Drag-and-drop interface with visual feedback
- **Recent Jobs Table**: Live job execution status
- **Recent Users Table**: Latest processed user data

### Job Management
- **Job Controls**: Start, stop, and refresh jobs
- **Execution History**: Comprehensive job execution details
- **Real-time Status**: Live updates of job progress
- **Step Details**: Detailed step execution information

### User Management
- **Search & Filter**: Advanced filtering by department and salary
- **Statistics**: User analytics and metrics
- **Data Table**: Sortable and searchable user records
- **Export Options**: Data export functionality (planned)

## 🔍 API Endpoints

### Batch Operations
- `POST /api/batch/start` - Start a batch job
- `POST /api/batch/upload-and-process` - Upload and process CSV file
- `GET /api/batch/status/{executionId}` - Get job execution status
- `GET /api/batch/jobs` - Get all job executions
- `POST /api/batch/stop/{executionId}` - Stop a running job

### Data Operations
- `GET /api/batch/users` - Get all processed users
- `GET /api/batch/stats` - Get application statistics

## 🚀 Performance Features

- **Chunk Processing**: Efficient memory usage for large datasets
- **Transaction Management**: Automatic transaction handling
- **Skip Policy**: Configurable skip policies for failed records
- **Retry Logic**: Built-in retry mechanisms for transient failures
- **Monitoring**: Comprehensive job and step monitoring

## 🔒 Security Considerations

- Input validation for all uploaded files
- SQL injection prevention through JPA
- File size limits to prevent DoS attacks
- CORS configuration for web interface

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Manual Testing
1. Start the application
2. Upload a sample CSV file
3. Monitor job execution
4. Verify processed data in the database

## 📈 Monitoring and Logging

- **Application Logs**: Detailed logging of batch operations
- **Job Metrics**: Read, write, and skip counts
- **Performance Monitoring**: Execution time tracking
- **Error Handling**: Comprehensive error logging and reporting

## 🔮 Future Enhancements

- [ ] Email notifications for job completion
- [ ] Advanced job scheduling with cron expressions
- [ ] Data export functionality
- [ ] User authentication and authorization
- [ ] Advanced analytics and reporting
- [ ] Support for multiple file formats
- [ ] Job templates and reusable configurations
- [ ] Real-time job progress updates via WebSocket

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the application logs for detailed error information
- Review the Spring Batch documentation

## 🙏 Acknowledgments

- Spring Batch team for the excellent framework
- Bootstrap team for the responsive UI components
- Font Awesome for the beautiful icons
- SQLite team for the lightweight database solution
