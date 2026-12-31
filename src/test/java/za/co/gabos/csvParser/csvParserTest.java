package za.co.gabos.csvParser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testing if we read a csv file, does it turn into a String.
 * how we handle all the data
 * Do we skip the first line of the csv file --> columns
 * Testing the methods return the expected output
 */
public class csvParserTest {

    private String happyRow;
    private csvParser testParser;

    /**
     * Setup my test data inside this method.
     * Create a instance of csvParser --> in order to allow me to use the methods
     */
    @BeforeEach
    void setup(){
        testParser = new csvParser();

        happyRow = "Thabo,Mokoena,thabo@example.com,male,T-Bone,sunshine123";
    }

    /**
     * Splits a single row, turns a String into an Array [] splitting each element in the string using a ','
     * We take a "perfect" row and ensure the index position is exactly what the column heading states
     * Test the data type changes from String to Array
     * Test the element index position matches the csv headings
     */
    @Test
    void parseLineToArrayTest(){
         String[] happyArray = testParser.parseLineToArray(happyRow);
         assertEquals(6, happyArray.length);
         assertEquals("Thabo", happyArray[0]);
        assertEquals("Mokoena", happyArray[1]);
        assertEquals("thabo@example.com", happyArray[2]);
        assertEquals("male", happyArray[3]);
        assertEquals("T-Bone", happyArray[4]);
        assertEquals("sunshine123", happyArray[5]);

    }
}
