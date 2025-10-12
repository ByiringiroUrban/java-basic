import java.util.Scanner;

// File name: StudentResult.java

import java.util.Scanner;

public class Exercise {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Step 1: Get input from user
        System.out.print("Enter your name: ");
        String name = input.nextLine();

        System.out.print("Enter your total marks (0 - 100): ");
        int marks = input.nextInt();

        System.out.println("\n--- Result for " + name + " ---");

        // Step 2: Simple if
        if (marks >= 50) {
            System.out.println("Status: Passed ✅");
        }

        // Step 3: if-else
        if (marks >= 50) {
            System.out.println("Congratulations, you passed!");
        } else {
            System.out.println("Sorry, you failed. Try again next time.");
        }

        // Step 4: if-else-if chain for grading
        if (marks >= 90) {
            System.out.println("Grade: A");
        } else if (marks >= 80) {
            System.out.println("Grade: B");
        } else if (marks >= 70) {
            System.out.println("Grade: C");
        } else if (marks >= 60) {
            System.out.println("Grade: D");
        } else {
            System.out.println("Grade: F");
        }

        // Step 5: Nested if example — scholarship eligibility
        if (marks >= 85) {
            System.out.println("You are eligible for a scholarship!");
            System.out.print("Do you have a recommendation letter? (true/false): ");
            boolean hasLetter = input.nextBoolean();

            if (hasLetter) {
                System.out.println("🎓 Scholarship Approved!");
            } else {
                System.out.println("📄 Scholarship pending — please provide your recommendation letter.");
            }
        } else {
            System.out.println("You are not eligible for the scholarship this time.");
        }

        input.close();
    }
}
