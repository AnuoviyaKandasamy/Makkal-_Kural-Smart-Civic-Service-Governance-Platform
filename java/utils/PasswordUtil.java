package utils;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hashPassWord(String passWord) {
        return BCrypt.hashpw(passWord, BCrypt.gensalt());
    }

    public static boolean checkPassWord(String passWord, String hashPassWord) {
        return BCrypt.checkpw(passWord, hashPassWord);
    }
}
