package posretail;
import java.security.*; import java.util.regex.Pattern;
public class SecurityUtil {
    public static String sha256(String s){ try{ MessageDigest md=MessageDigest.getInstance("SHA-256"); byte[] b=md.digest(s.getBytes("UTF-8")); StringBuilder sb=new StringBuilder(); for(byte x:b) sb.append(String.format("%02x",x)); return sb.toString(); }catch(Exception e){ throw new RuntimeException(e);} }
    public static boolean validPassword(String p){ return p!=null && p.length()>=7 && p.length()<12 && Pattern.compile("[A-Z]").matcher(p).find() && Pattern.compile("[a-z]").matcher(p).find() && Pattern.compile("[0-9]").matcher(p).find() && Pattern.compile("[^A-Za-z0-9]").matcher(p).find(); }
}
