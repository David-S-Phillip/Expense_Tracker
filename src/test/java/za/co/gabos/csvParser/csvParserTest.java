package za.co.gabos.csvParser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

    /**
     * Should my parseLineToArray method handle spaces, leading spaces and ,,, at the end?
     * I split it into another method that removes the trailing spaces of each element from the array.
     * Decided to keep splitting and cleaning the strings separate.
     * For an arrayList or List, we use get() to access the element index position value
     */
    @Test
    void trimsLeadingAndTrailingSpaces() {
        String spacedRow = " Thabo , Mokoena , thabo@example.com , male , T-Bone , sunshine123 ";
        String[] result = testParser.parseLineToArray(spacedRow);
        List<String> removedSpaces = testParser.removeTrailingSpaces(result);
        assertEquals(6, removedSpaces.size());
        assertEquals("Thabo", removedSpaces.get(0));
        assertEquals("Mokoena", removedSpaces.get(1));
        assertEquals("thabo@example.com", removedSpaces.get(2));
        assertEquals("male", removedSpaces.get(3));
        assertEquals("T-Bone", removedSpaces.get(4));
        assertEquals("sunshine123", removedSpaces.get(5));
    }

    /**
     * Before creating our user we need two things
     * The minimum size of an array for us to inspect and create a user
     * The maximum size of an array for it to be considered a valid row
     * minimum size if 3 because we need  4 arguments to create a User
     * But because of how the csv is setup since password is the last element the minimum size must be 5
     * List.of() shorted way of making a list why a list because before our List becomes a user object it will be a ArrayList<String>().
     */
    @Test
    void rowSizeTest(){
        List<String> validRow = List.of("Thabo", "Mokoena", "thabo@mail.com", "GP", "secret123");
        assertTrue(testParser.isValidRowSize(validRow));

        // 2. Too short: 4 columns (missing password)
        List<String> tooShortRow = List.of("Thabo", "Mokoena", "thabo@mail.com", "GP");
        assertFalse(testParser.isValidRowSize(tooShortRow));

        // 3. Too long: 6 columns (unexpected extra comma)
        List<String> tooLongRow = List.of("Thabo", "Mokoena", "thabo@mail.com", "GP", "pass", "word");
        assertFalse(testParser.isValidRowSize(tooLongRow));
    }

}
