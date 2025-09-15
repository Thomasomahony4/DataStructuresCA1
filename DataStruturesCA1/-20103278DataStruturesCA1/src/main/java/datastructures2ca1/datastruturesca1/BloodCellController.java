package datastructures2ca1.datastruturesca1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;

public class BloodCellController implements Initializable {
    public ImageView iv1;

    @FXML
    private ChoiceBox<String> choiceBox;

    public Label Name;
    public Label Size;
    public Label Path;
    public Label ImageSize;
    public Label BloodCellCount;
    public Label WhiteCellCount;
    public Pane imagePane;

    public TextField FilterSize;

    public TextField Red;
    public TextField Green;
    public TextField Blue;

    public TextField Hue;
    public TextField Saturation;
    public TextField Brightness;

    public Image newImage;
    private File loadedImage;
    public static int[] disjointSet;

    // The amount of pixels a cell needs to not be filtered out
    public int filterAmount = 60;

    // Default filter values for red cell
    public double red = 0.5;
    public double green = 0.60;
    public double blue = 0.55;

    // Default filter values for white cell
    public double hue = 265;
    public double saturation = 0.45;
    public double brightness = 0.65;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Add options to the choiceBox
        choiceBox.getItems().addAll("Load", "View Image", "Image Details", "Update Filters", "View Processed Image", "Analyse", "Filter", "Count Blood Cells", "Highlight Blood Cells", "Number Blood Cells","Clear Image");
    }

    // Method to exit the application
    public void exitApplication(ActionEvent actionEvent) {
        System.exit(1);
    }

    // Method to handle the different choice box options
    public void choiceBoxOptions(ActionEvent actionEvent) throws IOException {
        // Handle "Load" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Load")) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Resource File");
            Window stage = null;
            final File selectedDirectory = fileChooser.showOpenDialog(stage);
            if (selectedDirectory != null) {
                loadedImage = new File(selectedDirectory.getAbsolutePath());
                System.out.println(selectedDirectory.getAbsolutePath());
            }
        }

        // Handle "View Image" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("View Image")) {
            Image sourceImage = new Image(loadedImage.getAbsolutePath(), iv1.getFitWidth(), iv1.getFitHeight(), false, true);
            iv1.setImage(sourceImage);
            System.out.println("working");
        }

        // Handle "Image Details" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Image Details")) {
            Name.setText(loadedImage.getName());
            Size.setText(loadedImage.length() + " Bytes");
            Path.setText(loadedImage.getAbsolutePath());

            // Converts from file to image to get image size
            Image sourceImage = new Image(loadedImage.getAbsolutePath(), iv1.getFitWidth(), iv1.getFitHeight(), false, true);
            ImageSize.setText(sourceImage.getWidth() + " x " + sourceImage.getHeight());
        }

        // Handle "Update Filters" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Update Filters")) {
            // Try block to update red, green, blue filters independently
            try {
                if (Double.parseDouble(Red.getText()) >= 0 && Double.parseDouble(Green.getText()) >= 0 && Double.parseDouble(Blue.getText()) >= 0 && Double.parseDouble(Red.getText()) <= 1 && Double.parseDouble(Green.getText()) <= 1 && Double.parseDouble(Blue.getText()) <= 1) {
                    red = Double.parseDouble(Red.getText());
                    green = Double.parseDouble(Green.getText());
                    blue = Double.parseDouble(Blue.getText());

                    System.out.println(red);
                    System.out.println(green);
                    System.out.println(blue);
                }
            } catch (Exception e) {
                System.out.println(e);
            }

            // Try block to update hue, saturation, brightness filters independently
            try {
                if (Double.parseDouble(Hue.getText()) >= 0 && Double.parseDouble(Saturation.getText()) >= 0 && Double.parseDouble(Brightness.getText()) >= 0 && Double.parseDouble(Hue.getText()) <= 360 && Double.parseDouble(Saturation.getText()) <= 1 && Double.parseDouble(Brightness.getText()) <= 1) {
                    hue = Double.parseDouble(Hue.getText());
                    saturation = Double.parseDouble(Saturation.getText());
                    brightness = Double.parseDouble(Brightness.getText());

                    System.out.println(hue);
                    System.out.println(saturation);
                    System.out.println(brightness);
                }
            } catch (Exception e) {
                System.out.println(e);
            }

            // Try block to update filter size
            try {
                if (Integer.parseInt(FilterSize.getText()) >= 0) {
                    filterAmount = Integer.parseInt(FilterSize.getText());
                    System.out.println(filterAmount);
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }

        // Handle "View Processed Image" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("View Processed Image")) {
            Image sourceImage = new Image(loadedImage.getAbsolutePath(), iv1.getFitWidth(), iv1.getFitHeight(), false, true);
            PixelReader pixelReader = sourceImage.getPixelReader();

            int width = (int) sourceImage.getWidth();
            int height = (int) sourceImage.getHeight();

            WritableImage analysedImage = new WritableImage(width, height);
            PixelWriter pixelRewritten = analysedImage.getPixelWriter();

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    Color col = pixelReader.getColor(x, y);
                    // Apply filter for red and purple cells
                    if (col.getBlue() <= blue && col.getRed() >= red && col.getGreen() <= green) {
                        pixelRewritten.setColor(x, y, Color.RED);
                    } else if (col.getHue() < hue && col.getBrightness() > saturation && col.getBrightness() < brightness) {
                        pixelRewritten.setColor(x, y, Color.PURPLE);
                    } else {
                        pixelRewritten.setColor(x, y, Color.WHITE);
                    }
                }
            }
            newImage = analysedImage;
            iv1.setImage(analysedImage);
        }

        // Handle "Analyse" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Analyse")) {

            int height = (int) newImage.getHeight();
            int width = (int) newImage.getWidth();

            disjointSet = new int[width * height];
            int index = 0;
            PixelReader pixelReader2 = newImage.getPixelReader();

            // Process the image to create the disjoint sets
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (pixelReader2.getColor(x, y).equals(Color.WHITE)) {
                        disjointSet[index] = -1;
                    } else {
                        disjointSet[index] = index;
                    }
                    index++;
                }
            }

            // Apply union-find to connect adjacent cells
            for (int i = 0; i < disjointSet.length; i++) {

                int X = (int) (i % width);
                int Y = (int) (i / width);
                int X2 = (int) ((i + 1) % width);
                int Y2 = (int) ((i + width) / width);

                // Union adjacent cells in the horizontal direction
                if (i + 1 < height * width && X2 < width && (i + 1) % width != 0) {
                    if ((disjointSet[i] > -1 && disjointSet[i + 1] > -1) && (newImage.getPixelReader().getColor(X, Y).equals(Color.RED) && newImage.getPixelReader().getColor(X2, Y).equals(Color.RED)) || (newImage.getPixelReader().getColor(X, Y).equals(Color.PURPLE) && newImage.getPixelReader().getColor(X2, Y).equals(Color.PURPLE))) {
                        union(disjointSet, i, i + 1);
                    }
                }
                // Union adjacent cells in the vertical direction
                if (i + width < height * width && Y2 < height && (i + 1) % width != 0) {
                    if ((disjointSet[i] > -1 && disjointSet[i + width] > -1) && (newImage.getPixelReader().getColor(X, Y).equals(Color.RED) && newImage.getPixelReader().getColor(X, Y2).equals(Color.RED)) || (newImage.getPixelReader().getColor(X, Y).equals(Color.PURPLE) && newImage.getPixelReader().getColor(X, Y2).equals(Color.PURPLE))) {
                        union(disjointSet, i, i + width);
                    }
                }
            }
            // Print disjoint set array
            printArray(disjointSet);
        }

        // Handle "Count Blood Cells" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Count Blood Cells")) {
            int count = 0;
            int countWhiteCell = 0;
            for (int i = 0; i < disjointSet.length; i++) {
                if (disjointSet[i] != -1) {
                    if (find(disjointSet, i) == i) {
                        int X = (int) (i % newImage.getWidth());
                        int Y = (int) (i / newImage.getWidth());
                        if (newImage.getPixelReader().getColor(X, Y).equals(Color.RED)) {
                            count++;
                        } else if (newImage.getPixelReader().getColor(X, Y).equals(Color.PURPLE)) {
                            count++;
                            countWhiteCell++;
                        }
                    }
                }
            }
            BloodCellCount.setText(String.valueOf(count));
            WhiteCellCount.setText(String.valueOf(countWhiteCell));
            System.out.println(count);
            System.out.println(countWhiteCell);
        }

        // Handle "Filter" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Filter")) {

            // Check if the number of pixels in a disjoint set is less than filterAmount, and filter out small sets
            for (int i = 0; i < disjointSet.length; i++) {
                if (disjointSet[i] != -1) {
                    if (find(disjointSet, i) == i) {
                        int count = 0;
                        for (int j = 0; j < disjointSet.length; j++) {
                            if (disjointSet[j] != -1) {
                                if (find(disjointSet, j) == i) {
                                    count++;
                                }
                            }
                        }

                        // If the set has less than filterAmount pixels, filter it out
                        if (count < filterAmount) {
                            int[] arrayList = new int[filterAmount];
                            int countTwo = 0;

                            // Add the indexes of the set to be filtered out to an array
                            for (int f = 0; f < disjointSet.length; f++) {
                                if (disjointSet[f] != -1) {
                                    if (find(disjointSet, f) == i) {
                                        if (countTwo < filterAmount) {
                                            arrayList[countTwo] = f;
                                            countTwo++;
                                        }
                                    }
                                }
                            }

                            // Delete the whole set if there are fewer than filterAmount pixels
                            if (countTwo < filterAmount) {
                                for (int e = 0; e < countTwo; e++) {
                                    disjointSet[arrayList[e]] = -1;
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("Filtered Array");
            printArray(disjointSet);
        }

        // Handle "Highlight Blood Cells" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Highlight Blood Cells")) {
            clearScreen();
            highlightCells();
        }

        // Handle "Number Blood Cells" option
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Number Blood Cells")) {
            clearScreen();
            highlightCells();
            int count = 0;
            int lastIndex = 0;
            for (int i = 0; i < disjointSet.length; i++) {
                if (disjointSet[i] != -1) {
                    if (find(disjointSet, i) > lastIndex) {
                        if (find(disjointSet, i) == i) {
                            ArrayList<Integer> elems = new ArrayList<Integer>();
                            for (int j = 0; j < disjointSet.length; j++) {
                                if (disjointSet[j] != -1) {
                                    if (find(disjointSet, j) == i) {
                                        elems.add(j);
                                    }
                                }
                            }
                            lastIndex = find(disjointSet, i);

                            // Calculate top, left, bottom, and right positions for the label
                            int top = (int) (Collections.min(elems) / newImage.getWidth());
                            int left = (int) (Collections.min(elems, (a, b) -> (int) (a % newImage.getWidth() - b % newImage.getWidth())) % newImage.getWidth());

                            // Create a label with the cell number
                            Label label = new Label(String.valueOf(count + 1));
                            label.setLayoutX(left);
                            label.setLayoutY(top);
                            imagePane.getChildren().add(label);
                            count++;
                        }
                    }
                }
            }
        }
        if (choiceBox.getSelectionModel().getSelectedItem().equals("Clear Image")) {
        clearScreen();
        }
    }

    // Deletes everything in imagePane including imageView iv1
    // This is done to ensure highlight boxes and numbering is removed
    // As .remove[index] does not consistently remove all highlights or numbers
    public void clearScreen() {
        imagePane.getChildren().clear();
        ImageView iv1 = new ImageView(newImage);
        imagePane.getChildren().add(iv1);
    }

    // Method to highlight blood cells (used for numbering) TODO add cluster highlight
    public void highlightCells() {
        int lastIndex = 0;
        for (int i = 0; i < disjointSet.length; i++) {
            if (disjointSet[i] != -1) {
                if (find(disjointSet, i) > lastIndex) {
                    if (find(disjointSet, i) == i) {
                        ArrayList<Integer> elems = new ArrayList<Integer>();
                        for (int j = 0; j < disjointSet.length; j++) {
                            if (disjointSet[j] != -1) {
                                if (find(disjointSet, j) == i) {
                                    elems.add(j); // Add all pixels of a cell to an array
                                }
                            }
                        }
                        lastIndex = find(disjointSet, i); // Prevent the same cell from being highlighted multiple times

                        // Calculate dimensions of the bounding box for each cell
                        int top = (int) (Collections.min(elems) / newImage.getWidth());
                        int bottom = (int) (Collections.max(elems) / newImage.getWidth());
                        int left = (int) (Collections.min(elems, (a, b) -> (int) (a % newImage.getWidth() - b % newImage.getWidth())) % newImage.getWidth());
                        int right = (int) (Collections.max(elems, (a, b) -> (int) (a % newImage.getWidth() - b % newImage.getWidth())) % newImage.getWidth());

                        // Create a rectangle to highlight the cell
                        Rectangle rectangle = new Rectangle(left, top, right - left, bottom - top);

                        // Set the rectangle color based on the pixel color
                        int X = (int) (i % newImage.getWidth());
                        int Y = (int) (i / newImage.getWidth());

                        rectangle.setFill(Color.TRANSPARENT);
                        if (newImage.getPixelReader().getColor(X, Y).equals(Color.PURPLE)) {
                            rectangle.setStroke(Color.BLUE);
                        }
                        else if (elems.size() > 400) {
                            rectangle.setStroke(Color.PURPLE);
                        }
                        else if (newImage.getPixelReader().getColor(X, Y).equals(Color.RED)) {
                            rectangle.setStroke(Color.GREEN);
                        }

                        imagePane.getChildren().add(rectangle);
                    }
                }
            }
        }
    }


    // Find function for the disjoint set (union-find)
    public static int find(int[] array, int id) {
        while (array[id] != id) {
            id = array[id];
        }
        return id;
    }

    // Union function for the disjoint set (union-find)
    public static void union(int[] array, int parent, int child) {
        array[find(array, child)] = find(array, parent);
    }

    // Utility method to print the disjoint set array
    public void printArray(int[] array) {
        for (int i = 0; i < disjointSet.length; i++)
            if (disjointSet[i] != -1) {
                System.out.print(find(disjointSet, i) + ((i + 1) % (int) newImage.getWidth() == 0 ? "\n" : " "));
            }
        else{
                System.out.print((-1) + ((i + 1) % (int) newImage.getWidth() == 0 ? "\n" : " "));
            }
    }
}