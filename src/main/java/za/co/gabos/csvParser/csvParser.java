package za.co.gabos.csvParser;

public class csvParser {
    /**
     * Takes in a String and returns a Array []
     * Each element is split using a ','
     * @param line
     */
    public String[] parseLineToArray(String line){
        String[] listedLine = line.split(",");
        return listedLine;
    }
}
