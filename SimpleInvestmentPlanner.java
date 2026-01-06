import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;

public class SimpleInvestmentPlanner {

    /**
     * Goal class - represents a financial goal
     * Can be converted to/from MongoDB Document
     */
    static class Goal {
        ObjectId id;  // MongoDB unique identifier
        String name;
        double targetAmount;
        LocalDate targetDate;
        double totalInvested = 0;

        // Constructor for creating new goals
        Goal(String name, double targetAmount, LocalDate targetDate) {
            this.id = new ObjectId();  // Generate new MongoDB ID
            this.name = name;
            this.targetAmount = targetAmount;
            this.targetDate = targetDate;
        }

        // Constructor for loading goals from MongoDB
        Goal(ObjectId id, String name, double targetAmount, LocalDate targetDate, double totalInvested) {
            this.id = id;
            this.name = name;
            this.targetAmount = targetAmount;
            this.targetDate = targetDate;
            this.totalInvested = totalInvested;
        }

        // Calculate progress percentage
        double progress() {
            return Math.min(100, (totalInvested / targetAmount) * 100);
        }

        // Calculate months remaining until target date
        long monthsRemaining() {
            return ChronoUnit.MONTHS.between(LocalDate.now(), targetDate);
        }

        /**
         * Convert Goal object to MongoDB Document
         * @return Document ready to be inserted into MongoDB
         */
        Document toDocument() {
            return new Document("_id", id)
                    .append("name", name)
                    .append("targetAmount", targetAmount)
                    .append("targetDate", targetDate.toString())
                    .append("totalInvested", totalInvested);
        }

        /**
         * Create Goal object from MongoDB Document
         * @param doc MongoDB Document
         * @return Goal object
         */
        static Goal fromDocument(Document doc) {
            return new Goal(
                    doc.getObjectId("_id"),
                    doc.getString("name"),
                    doc.getDouble("targetAmount"),
                    LocalDate.parse(doc.getString("targetDate")),
                    doc.getDouble("totalInvested")
            );
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        // Connect to MongoDB at startup
        MongoDBUtil.connect();
        MongoCollection<Document> goalsCollection = MongoDBUtil.getGoalsCollection();

        while (true) {
            System.out.println("\n=== Simple Investment Planner ===");
            System.out.println("1. Add Goal");
            System.out.println("2. Show Goals");
            System.out.println("3. Log Investment");
            System.out.println("4. Show Goal Progress");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    // Add new goal to MongoDB
                    System.out.print("Goal Name: ");
                    String name = sc.nextLine();
                    System.out.print("Target Amount: ");
                    double target = Double.parseDouble(sc.nextLine());
                    System.out.print("Target Date (YYYY-MM-DD): ");
                    LocalDate date = LocalDate.parse(sc.nextLine());
                    
                    Goal newGoal = new Goal(name, target, date);
                    goalsCollection.insertOne(newGoal.toDocument());  // Save to MongoDB
                    System.out.println("✓ Goal added to MongoDB!");
                    break;

                case "2":
                    // Fetch and display all goals from MongoDB
                    System.out.println("\n=== All Goals ===");
                    List<Goal> allGoals = new ArrayList<>();
                    for (Document doc : goalsCollection.find()) {
                        allGoals.add(Goal.fromDocument(doc));
                    }
                    
                    if (allGoals.isEmpty()) {
                        System.out.println("No goals found. Add a goal first!");
                    } else {
                        for (int i = 0; i < allGoals.size(); i++) {
                            Goal g = allGoals.get(i);
                            System.out.printf("%d. %s | Target: %.2f | Target Date: %s | Invested: %.2f\n",
                                    i + 1, g.name, g.targetAmount, g.targetDate, g.totalInvested);
                        }
                    }
                    break;

                case "3":
                    // Log investment - update goal in MongoDB using $inc
                    List<Goal> goalsForInvestment = new ArrayList<>();
                    for (Document doc : goalsCollection.find()) {
                        goalsForInvestment.add(Goal.fromDocument(doc));
                    }
                    
                    if (goalsForInvestment.isEmpty()) {
                        System.out.println("No goals found. Add a goal first!");
                        break;
                    }
                    
                    System.out.println("Available Goals:");
                    for (int i = 0; i < goalsForInvestment.size(); i++) {
                        System.out.printf("%d. %s\n", i + 1, goalsForInvestment.get(i).name);
                    }
                    
                    System.out.print("Enter Goal Number: ");
                    int gnum = Integer.parseInt(sc.nextLine()) - 1;
                    if (gnum >= 0 && gnum < goalsForInvestment.size()) {
                        System.out.print("Enter Investment Amount: ");
                        double amt = Double.parseDouble(sc.nextLine());
                        
                        Goal selectedGoal = goalsForInvestment.get(gnum);
                        // Update MongoDB using $inc operator to increment totalInvested
                        goalsCollection.updateOne(
                                Filters.eq("_id", selectedGoal.id),
                                Updates.inc("totalInvested", amt)
                        );
                        System.out.println("✓ Investment logged in MongoDB!");
                    } else {
                        System.out.println("Invalid goal number!");
                    }
                    break;

                case "4":
                    // Fetch and display goal progress from MongoDB
                    System.out.println("\n=== Goal Progress ===");
                    List<Goal> goalsForProgress = new ArrayList<>();
                    for (Document doc : goalsCollection.find()) {
                        goalsForProgress.add(Goal.fromDocument(doc));
                    }
                    
                    if (goalsForProgress.isEmpty()) {
                        System.out.println("No goals found. Add a goal first!");
                    } else {
                        for (Goal g : goalsForProgress) {
                            System.out.printf("%s | Progress: %.2f%% | Months Remaining: %d\n",
                                    g.name, g.progress(), g.monthsRemaining());
                        }
                    }
                    break;

                case "0":
                    // Close MongoDB connection before exit
                    MongoDBUtil.close();
                    System.out.println("Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}
