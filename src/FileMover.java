import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

/**
 * A Java program to move all files from a source directory to a destination directory.
 * This program demonstrates how to use the java.nio.file package for modern file operations.
 */
public class FileMover {

    public static void main(String[] args) {

        // --- Step 1: Define the source and destination paths ---
        // IMPORTANT: Change these paths to your actual source and destination folders.
        // For Windows, use double backslashes or forward slashes, e.g., "C:\\data\\source" or "C:/data/source".
        Path sourcePath = Paths.get("C:\\data\\FileMoverProject\\src\\destination");
        Path destinationPath = Paths.get("C:\\data\\FileMoverProject\\src\\source");

        System.out.println("Starting file move operation...");

        // --- Step 2: Check if the source folder exists ---
        if (!Files.exists(sourcePath)) {
            System.err.println("Error: Source folder does not exist at " + sourcePath);
            return; // Exit the program if the source folder is not found
        }
        System.out.println("Source folder found at: " + sourcePath);

        try {
            // --- Step 3: Check if the destination folder exists, if not, create it ---
            if (!Files.exists(destinationPath)) {
                Files.createDirectories(destinationPath);
                System.out.println("Destination folder created at: " + destinationPath);
            } else {
                System.out.println("Destination folder already exists at: " + destinationPath);
            }

            // --- Step 4: Iterate through all files in the source folder and move them ---
            // The Files.list() method returns a stream of paths, which is efficient for listing files.
            try (Stream<Path> files = Files.list(sourcePath)) {
                long filesMovedCount = files
                    .filter(Files::isRegularFile) // We only want to move files, not subdirectories
                    .map(file -> {
                        try {
                            // Construct the target path in the destination folder
                            Path targetPath = destinationPath.resolve(file.getFileName());
                            // Use Files.move() to move the file
                            // StandardCopyOption.REPLACE_EXISTING ensures the move succeeds even if a file with the same name exists
                            Files.move(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                            System.out.println("Moved: " + file.getFileName());
                            return 1; // Return 1 for each file moved to count them
                        } catch (IOException e) {
                            System.err.println("Failed to move " + file.getFileName() + ". Error: " + e.getMessage());
                            return 0;
                        }
                    })
                    .mapToLong(Integer::longValue) // Map stream to Long
                    .sum(); // Sum up all the successful moves

                if (filesMovedCount == 0) {
                    System.out.println("No files found or moved from the source folder.");
                } else {
                    System.out.println("Successfully moved " + filesMovedCount + " file(s).");
                }
            }
        } catch (IOException e) {
            System.err.println("An error occurred during file operations: " + e.getMessage());
        }
        System.out.println("File move operation complete.");
    }
}
