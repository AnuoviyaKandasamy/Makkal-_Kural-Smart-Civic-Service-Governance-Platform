import utils.PasswordUtil;

public class TestPassword {

    public static void main(String[] args) {

        String hash =
                PasswordUtil.hashPassWord("admin123");

        System.out.println(hash);
    }
}