package fnote2.common.util;

import javax.crypto.Cipher;
import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.regex.Pattern;

/**
 * @author dozr83
 */
public class CryptoUtil {

    /**
     * 字节工具类
     * Created by dozr83 on 2015/8/19.
     */
    static final public class ByteUtil {
        private ByteUtil() {

        }

        public static void main(String[] args) {
            System.out.println(Integer.toBinaryString(255));
            System.out.println(Integer.toHexString(1 & 0xFF));
            ;
            System.out.println(Integer.toHexString(255 & 0xFF));
            ;
        }

        /**
         * 将二进制转换成16进制
         * 返回的长度*2
         *
         * @param buf
         * @return
         */
        public static String parseByte2HexStr(byte buf[]) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < buf.length; i++) {
                //0xFF为十进制255，二进制 11111111，字节本来就8位，其实& 0xFF没有起到作用，只是习惯写法
                //如果是int，只想补码相同，需要把前面的都置为0
                /**
                 * 1.byte的大小为8bits而int的大小为32bits
                 * 2.java的二进制采用的是补码形式
                 */
                String hex = Integer.toHexString(buf[i] & 0xFF);
                //高位补0
                if (hex.length() == 1) {
                    hex = '0' + hex;
                }
                sb.append(hex.toUpperCase());
            }
            return sb.toString();
        }

        /**
         * 将16进制转换为二进制
         *
         * @param hexStr
         * @return
         */
        public static byte[] parseHexStr2Byte(String hexStr) {
            if (hexStr.length() < 1)
                return null;
            //结果大小应该是除以2，因为转换的时候一个字节转了二位
            byte[] result = new byte[hexStr.length() / 2];
            for (int i = 0; i < hexStr.length() / 2; i++) {
                //计算的时候，要分别算出低位和高位，乘以进制，再相加
                int beginIndex = i * 2;
                int high = Integer.parseInt(hexStr.substring(beginIndex, beginIndex + 1), 16);
                int low = Integer.parseInt(hexStr.substring(beginIndex + 1, beginIndex + 2), 16);
                result[i] = (byte) (high * 16 + low);
            }
            return result;
        }

        public static boolean isHexStr(String str) {
            String regString = "^[a-f0-9A-F]+$";
            return Pattern.matches(regString, str);

        }
    }

    /**
     * Created by dozr83 on 2016/4/28.
     */
    public static class MD5Util {

        /***
         * MD5加码 生成32位md5码
         */
        public static String string2MD5(String inStr) {
            MessageDigest md5 = null;
            try {
                md5 = MessageDigest.getInstance("MD5");
            } catch (Exception e) {
                System.out.println(e.toString());
                e.printStackTrace();
                return "";
            }
            char[] charArray = inStr.toCharArray();
            byte[] byteArray = new byte[charArray.length];

            for (int i = 0; i < charArray.length; i++)
                byteArray[i] = (byte) charArray[i];
            byte[] md5Bytes = md5.digest(byteArray);
            StringBuffer hexValue = new StringBuffer();
            for (int i = 0; i < md5Bytes.length; i++) {
                int val = ((int) md5Bytes[i]) & 0xff;
                if (val < 16)
                    hexValue.append("0");
                hexValue.append(Integer.toHexString(val));
            }
            return hexValue.toString();

        }

        public static long ketamaHash(String k) {
            long rv = 0L;
            MessageDigest md5;
            try {
                md5 = MessageDigest.getInstance("MD5");
            } catch (NoSuchAlgorithmException var3) {
                throw new RuntimeException("MD5 not supported", var3);
            }

            md5.reset();
            md5.update(getKeyBytes(k));
            byte[] bKey = md5.digest();
            rv = ((long) (bKey[3] & 0xFF) << 24)
                    | ((long) (bKey[2] & 0xFF) << 16)
                    | ((long) (bKey[1] & 0xFF) << 8)
                    | (bKey[0] & 0xFF);
            return rv & 0xffffffffL; /* Truncate to 32-bits */
        }

        public static byte[] getKeyBytes(String k) {
            try {
                return k.getBytes("UTF-8");
            } catch (UnsupportedEncodingException var2) {
                throw new RuntimeException(var2);
            }
        }

        // 测试主函数
        public static void main(String args[]) throws Exception {
            String s = "abc";
            System.out.println("原始：" + s);
            System.out.println("MD5后：" + string2MD5(s) + string2MD5(s).length());
            System.out.println("MD5后：" + ketamaHash(s));
        }
    }

    /**
     * Created by dozr83 on 2015/8/28.
     */
    public static class RsaKey {
        //模
        public String pub_modulus;
        public String pri_modulus;
        //公钥指数
        public String pubKey;
        //私钥指数
        public String priKey;

    }

    /**
     * Created by dozr83 on 2015/8/27.
     */

    public static class RSAUtils {

        /**
         * 生成公钥和私钥
         *
         * @throws NoSuchAlgorithmException
         */
        public static RsaKey getKeys() throws NoSuchAlgorithmException {
            RsaKey rsaKey = new RsaKey();
            KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
            keyPairGen.initialize(1024);
            KeyPair keyPair = keyPairGen.generateKeyPair();
            RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
            RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
            //模
            rsaKey.pub_modulus = publicKey.getModulus().toString();
            rsaKey.pri_modulus = privateKey.getModulus().toString();
            //公钥指数
            rsaKey.pubKey = publicKey.getPublicExponent().toString();
            //私钥指数
            rsaKey.priKey = privateKey.getPrivateExponent().toString();
            return rsaKey;
        }

        /**
         * 使用模和指数生成RSA公钥
         * 注意：【此代码用了默认补位方式，为RSA/None/PKCS1Padding，不同JDK默认的补位方式可能不同，如Android默认是RSA
         * /None/NoPadding】
         *
         * @param modulus  模
         * @param exponent 指数
         * @return
         */
        private static RSAPublicKey getPublicKey(String modulus, String exponent) {
            try {
                BigInteger b1 = new BigInteger(modulus);
                BigInteger b2 = new BigInteger(exponent);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                RSAPublicKeySpec keySpec = new RSAPublicKeySpec(b1, b2);
                return (RSAPublicKey) keyFactory.generatePublic(keySpec);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        /**
         * 使用模和指数生成RSA私钥
         * 注意：【此代码用了默认补位方式，为RSA/None/PKCS1Padding，不同JDK默认的补位方式可能不同，如Android默认是RSA
         * /None/NoPadding】
         *
         * @param modulus  模
         * @param exponent 指数
         * @return
         */
        private static RSAPrivateKey getPrivateKey(String modulus, String exponent) {
            try {
                BigInteger b1 = new BigInteger(modulus);
                BigInteger b2 = new BigInteger(exponent);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                RSAPrivateKeySpec keySpec = new RSAPrivateKeySpec(b1, b2);
                return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        /**
         * 公钥加密
         *
         * @param data
         * @param publicKey
         * @return
         * @throws Exception
         */
        public static String encryptByPublicKey(String data, String modulus, String exponent)
                throws Exception {
            RSAPublicKey publicKey = getPublicKey(modulus, exponent);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            // 模长
            int key_len = publicKey.getModulus().bitLength() / 8;
            // 加密数据长度 <= 模长-11
            String[] datas = splitString(data, key_len - 11);
            String mi = "";
            //如果明文长度大于模长-11则要分组加密
            for (String s : datas) {
                mi += bcd2Str(cipher.doFinal(s.getBytes()));
            }
            return mi;
        }

        /**
         * 私钥解密
         *
         * @param data
         * @param privateKey
         * @return
         * @throws Exception
         */
        public static String decryptByPrivateKey(String data, String modulus, String exponent)
                throws Exception {
            RSAPrivateKey privateKey = getPrivateKey(modulus, exponent);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            //模长
            int key_len = privateKey.getModulus().bitLength() / 8;
            byte[] bytes = data.getBytes();
            byte[] bcd = ASCII_To_BCD(bytes, bytes.length);
            System.err.println(bcd.length);
            //如果密文长度大于模长则要分组解密
            String ming = "";
            byte[][] arrays = splitArray(bcd, key_len);
            for (byte[] arr : arrays) {
                ming += new String(cipher.doFinal(arr));
            }
            return ming;
        }

        /**
         * ASCII码转BCD码
         */
        public static byte[] ASCII_To_BCD(byte[] ascii, int asc_len) {
            byte[] bcd = new byte[asc_len / 2];
            int j = 0;
            for (int i = 0; i < (asc_len + 1) / 2; i++) {
                bcd[i] = asc_to_bcd(ascii[j++]);
                bcd[i] = (byte) (((j >= asc_len) ? 0x00 : asc_to_bcd(ascii[j++])) + (bcd[i] << 4));
            }
            return bcd;
        }

        public static byte asc_to_bcd(byte asc) {
            byte bcd;

            if ((asc >= '0') && (asc <= '9'))
                bcd = (byte) (asc - '0');
            else if ((asc >= 'A') && (asc <= 'F'))
                bcd = (byte) (asc - 'A' + 10);
            else if ((asc >= 'a') && (asc <= 'f'))
                bcd = (byte) (asc - 'a' + 10);
            else
                bcd = (byte) (asc - 48);
            return bcd;
        }

        /**
         * BCD转字符串
         */
        public static String bcd2Str(byte[] bytes) {
            char temp[] = new char[bytes.length * 2], val;

            for (int i = 0; i < bytes.length; i++) {
                val = (char) (((bytes[i] & 0xf0) >> 4) & 0x0f);
                temp[i * 2] = (char) (val > 9 ? val + 'A' - 10 : val + '0');

                val = (char) (bytes[i] & 0x0f);
                temp[i * 2 + 1] = (char) (val > 9 ? val + 'A' - 10 : val + '0');
            }
            return new String(temp);
        }

        /**
         * 拆分字符串
         */
        public static String[] splitString(String string, int len) {
            int x = string.length() / len;
            int y = string.length() % len;
            int z = 0;
            if (y != 0) {
                z = 1;
            }
            String[] strings = new String[x + z];
            String str = "";
            for (int i = 0; i < x + z; i++) {
                if (i == x + z - 1 && y != 0) {
                    str = string.substring(i * len, i * len + y);
                } else {
                    str = string.substring(i * len, i * len + len);
                }
                strings[i] = str;
            }
            return strings;
        }

        /**
         * 拆分数组
         */
        public static byte[][] splitArray(byte[] data, int len) {
            int x = data.length / len;
            int y = data.length % len;
            int z = 0;
            if (y != 0) {
                z = 1;
            }
            byte[][] arrays = new byte[x + z][];
            byte[] arr;
            for (int i = 0; i < x + z; i++) {
                arr = new byte[len];
                if (i == x + z - 1 && y != 0) {
                    System.arraycopy(data, i * len, arr, 0, y);
                } else {
                    System.arraycopy(data, i * len, arr, 0, len);
                }
                arrays[i] = arr;
            }
            return arrays;
        }
    }

    /**
     * 图片工具
     * Created by dozr83 on 2016/10/31.
     */
    public static class XorUtil {

        public static void xorFile2File(Path sourceFileUrl, Path targetFileUrl, int pass) throws IOException {
            if (!Files.exists(targetFileUrl)) {
                Files.createFile(targetFileUrl);
            }
            try (FileInputStream in = new FileInputStream(sourceFileUrl.toFile());
                 FileOutputStream out = new FileOutputStream(targetFileUrl.toFile())) {
                xorEncrypt(in, out, pass);
            } catch (Exception e) {
                throw e;
            }
        }

        private static void xorEncrypt(InputStream in, OutputStream out, int pass) throws IOException {
            int data = 0;
            while ((data = in.read()) != -1) {
                //将读取到的字节异或上一个数，加密输出
                out.write(data ^ pass);
            }
        }


        public static byte[] xorFile2Byte(Path sourceFileUrl, int pass) {
            try (FileInputStream in = new FileInputStream(sourceFileUrl.toFile()); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                xorEncrypt(in, out, pass);
                return out.toByteArray();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        public static byte[] xorByte2Byte(byte[] bytes, int pass) throws IOException {
            try (InputStream in = new ByteArrayInputStream(bytes); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                xorEncrypt(in, out, pass);
                return out.toByteArray();
            }
        }
    }
}
