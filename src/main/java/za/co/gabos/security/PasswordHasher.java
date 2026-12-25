package za.co.gabos.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * This class is meant to hash a String and add a Salt at the beginning or the end of the input string before hashing occurs
 * First take the String add the Salt
 * Then we hash the completed String
 * Salt --> a random set of characters, letters, digits
 */
public class PasswordHasher {
    // private constructor ensures no one accidentally types new PasswordHasher()
    // Nothing bad happens if you do create a instance, but it becomes redundant....premium english features again so i add a private constructor which will result in a compilation error if you decide to create a instance
    private PasswordHasher(){}

    //Why is the methods static --> because this is a helper class we don't want to have to create a instance when calling these 2 methods.

    public static String hash(String plainPassword){
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        return hashedPassword;
    }

    public static boolean verification(String plainPassword, String hashedPassword){
        boolean correctPassword = BCrypt.checkpw(plainPassword, hashedPassword);
        return correctPassword;
    }

}
