package fr.leagueuhc.uhc.util;

public class StringUtil {
    public static String repeat(String s, int count){
        return new String(new char[count]).replace("\0", s);
    }
}
