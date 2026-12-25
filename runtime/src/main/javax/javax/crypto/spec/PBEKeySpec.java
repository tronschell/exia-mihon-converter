package javax.crypto.spec;

public class PBEKeySpec implements java.security.spec.KeySpec {
    private final char[] password;
    private final byte[] salt;
    private final int iterations;
    private final int keyLength;
    public PBEKeySpec(char[] password, byte[] salt, int iterations, int keyLength) {
        this.password = password.clone(); this.salt = salt.clone(); this.iterations = iterations; this.keyLength = keyLength;
    }
    public final char[] getPassword() { return password.clone(); }
    public final byte[] getSalt() { return salt.clone(); }
    public final int getIterationCount() { return iterations; }
    public final int getKeyLength() { return keyLength; }
}
