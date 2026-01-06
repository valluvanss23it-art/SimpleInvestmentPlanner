# Investment Planner with MongoDB

A Java application for managing investment goals using MongoDB as the backend database.

## Features

- **MongoDB Integration**: Connects to MongoDB to store and retrieve investment goals
- **Investment Planning**: Simple investment planner to track financial goals
- **Data Persistence**: All data is saved in MongoDB

## Project Structure

- `MongoDBUtil.java` - Utility class for MongoDB connection management
- `SimpleInvestmentPlanner.java` - Main application logic for investment planning

## Prerequisites

- Java 8 or higher
- MongoDB running on `localhost:27017`
- Maven (for building)

## Dependencies

- MongoDB Java Driver 4.11.1
- BSON libraries

## Getting Started

### 1. Setup MongoDB

Make sure MongoDB is installed and running on your machine:
```bash
mongod
```

### 2. Compile the Project

```bash
javac -cp "lib/*" MongoDBUtil.java SimpleInvestmentPlanner.java
```

### 3. Run the Application

```bash
java -cp "lib/*:." SimpleInvestmentPlanner
```

## Usage

The application will:
1. Connect to MongoDB on startup
2. Access the `investment_planner` database
3. Store goals in the `goals` collection
4. Close the connection when finished

## Configuration

Edit the following constants in `MongoDBUtil.java` to customize:
- `CONNECTION_STRING` - MongoDB connection URL
- `DATABASE_NAME` - Database name
- `COLLECTION_NAME` - Collection name

## Author

Java Placement Practice Project

## License

MIT
