package za.co.gabos.csvParser;

import java.util.ArrayList;
import java.util.List;

public class csvParser {

    public static int MIN_COLUMN_SIZE = 5;

    /**
     * Takes in a String and returns a Array []
     * Each element is split using a ','
     * @param line
     */
    public String[] parseLineToArray(String line){
        String[] listedLine = line.split(",",-1);
        return listedLine;
    }

    /**
     * Takes in a Array containing String elements.
     * Inspects each element and removes any spaces before the word begins and after it ends
     * @param listOfStrings
     * @return
     */
    public List<String> removeTrailingSpaces(String[] listOfStrings){
        List<String> removedTrailingSpaces = new ArrayList<>();
        for (String lines : listOfStrings){
            String removedSpaces = lines.trim();
            removedTrailingSpaces.add(removedSpaces);
        }

        return removedTrailingSpaces;
    }

    /**
     * Checks the row size of the List<String>
     * Must be 5 at all times because the .size() starts counting at 1
     * Why not more because the last heading in the csv file is password and thats at index position 4
     */
    public boolean isValidRowSize(List<String> removedTrailingSpaces){
        int rowLength = removedTrailingSpaces.size();
        if (rowLength == MIN_COLUMN_SIZE ){
            return true;
        }

        return false;
    }
}
