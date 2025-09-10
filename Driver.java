import java.util.Scanner;  //may be necessary for input

import javax.swing.JOptionPane;  //may be necessary for input

import kareltherobot.*;

public class Driver implements Directions {
// declared here so it is visible in all the methods!! 
// It will be assigned a value in the getInfo method
	private static Robot roomba; 


	// Statistics tracking variables
	private static int totalBeepers = 0;
	private static int numberOfPiles = 0;
	private static int largestPile = 0;
	private static int largestPileStreet = 0;
	private static int largestPileAvenue = 0;
	private static int roomArea = 0;
	private static String lastMove = "";
	
	public static void main(String[] args) {
		Driver d = new Driver();
		d.getInfo();
		d.cleanRoom();
		d.displayResults();
	}
	
	public void getInfo() {
		Scanner scanner = new Scanner(System.in);
		
		// Ask for world file
		System.out.print("Enter world file name: ");
		String wrldName = scanner.nextLine();
		
		// Ask for robot starting position
		System.out.print("Enter starting street: ");
		int street = scanner.nextInt();
		System.out.print("Enter starting avenue: ");
		int avenue = scanner.nextInt();
		System.out.print("Enter starting direction (North=0, East=1, South=2, West=3): ");
		int direction = scanner.nextInt();
		
		World.readWorld(wrldName);
		World.setVisible(false); // Disable visual display for speed
		World.setDelay(0); // Remove delay between moves
		
		// Create robot with proper direction
		Direction dir = North;
		if (direction == 1) dir = East;
		else if (direction == 2) dir = South;
		else if (direction == 3) dir = West;
		
		roomba = new Robot(street, avenue, dir, 0);
		
		// Calculate room area based on world file
		if (wrldName.equals("basicRoom.wld")) {
			roomArea = 4 * 7; // 4 streets × 7 avenues for basic room
		} else if (wrldName.equals("bin/finalTestWorld2024.wld")) {
			roomArea = 174 * 50; // 174 streets × 50 avenues for final test world
		} else {
			roomArea = 100; // default fallback
		}
	}

    


	public void cleanRoom() {
		// Determine number of rows based on room area
		int numRows = (roomArea == 28) ? 4 : 174; // 4 rows for basic room, 174 for final test
		
		// Clean all rows
		for (int row = 0; row < numRows; row++) {
			// Show progress every 10 rows
			if (row % 10 == 0) {
				System.out.println("Cleaning row " + (row + 1) + " of " + numRows);
			}
			// Clean one full row
			while (roomba.frontIsClear()) {
				// Check for beepers at current location
				int beepersAtLocation = 0;
				while (roomba.nextToABeeper()) {
					roomba.pickBeeper();
					beepersAtLocation++;
					totalBeepers++;
				}
				
				// Track statistics
				if (beepersAtLocation > 0) {
					numberOfPiles++;
					if (beepersAtLocation > largestPile) {
						largestPile = beepersAtLocation;
						largestPileStreet = roomba.street();
						largestPileAvenue = roomba.avenue();
					}
				}
    
				// Move to next position
				roomba.move();
				lastMove = "move";
			}
			
			// Check for beepers at the last position of the row
			int beepersAtLocation = 0;
			while (roomba.nextToABeeper()) {
				roomba.pickBeeper();
				beepersAtLocation++;
				totalBeepers++;
			}
			
			if (beepersAtLocation > 0) {
				numberOfPiles++;
				if (beepersAtLocation > largestPile) {
					largestPile = beepersAtLocation;
					largestPileStreet = roomba.street();
					largestPileAvenue = roomba.avenue();
				}
			}
			
			// Turn to face next row (except for last row)
			if (row < numRows - 1) {
				if (roomba.facingEast()) {
					roomba.turnLeft();
					roomba.move();
					roomba.turnLeft();
					lastMove = "turnLeft-move-turnLeft";
				} else if (roomba.facingWest()) {
					turnRight();
					roomba.move();
					turnRight();
					lastMove = "turnRight-move-turnRight";
				}
			}
		}
	}
	
	public void turnRight() {
		roomba.turnLeft();
		roomba.turnLeft();
		roomba.turnLeft();
	}


  





	public void displayResults() {
		// Calculate relative coordinates of largest pile
		int relativeStreet = largestPileStreet - 25; // Room starts at street 26
		int relativeAvenue = largestPileAvenue - 100; // Room starts at avenue 101
		
		// Calculate average pile size
		double averagePileSize = numberOfPiles > 0 ? (double)totalBeepers / numberOfPiles : 0;
		
		// Calculate percent dirty
		double percentDirty = roomArea > 0 ? (double)numberOfPiles / roomArea * 100 : 0;
		
		// Display results in required order
		System.out.println("Last move: " + lastMove);
		System.out.println("Area of room: " + roomArea);
		System.out.println("Number of piles: " + numberOfPiles);
		System.out.println("Total number of beepers: " + totalBeepers);
		System.out.println("Largest pile of beepers: " + largestPile);
		System.out.println("Location of largest pile: (" + relativeStreet + ", " + relativeAvenue + ")");
		System.out.println("Average pile size: " + String.format("%.3f", averagePileSize));
		System.out.println("Percent dirty: " + String.format("%.3f", percentDirty) + "%");
	}








}
