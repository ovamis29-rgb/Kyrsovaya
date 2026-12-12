package ru.kafpin.translator.model;
import java.util.*;

public class Token {
    public enum TType{
        IDENTIFIER,LITERAL,DELIMETR
    }
    public static List<String> serviceWords = new ArrayList<>(Arrays.asList(
            "int", //0
            "char", //1
            "main", //2
            "switch", //3
            "default", //4
            "break", //5
            "case" //6
    ));

    public static final List<String> delimetrs = new ArrayList<>(Arrays.asList(
            "=", // 0 - 7
            "+=", //1 - 8
            "-=", //2 - 9
            "/=", //3 - 10
            "*=", //4 - 11
            "%=", //5 - 12
            "+", //6 - 13
            "-", //7 - 14
            "*", //8 - 15
            "/", //9 - 16
            "%", //10 - 17
            "(",  //11 - 18
            ")", //12 - 19
            "{", //13 - 20
            "}", //14 - 21
            ";", //15 - 22
            ",", //16 - 23
            ":", //17 - 24
            "'" //18 - 25
    ));
    public static final List<String> rules = new ArrayList<>(Arrays.asList(
            "<прог>", //0 - 26
            "<спис_опер>",//1 - 27
            "<опер>", //2 - 28
            "<спис_перем>", //3 - 32
            "<выбор>", //4 - 33
            "<спис_вет>", //5 - 34
            "<ветка>", //6 - 35
            "<блок>", //7 - 36
            "<по_умол>", //8 - 37
            "выраж>", //9 - 38
            "<терм>", //10 - 39
            "<множ>"  //11 - 40
    ));

    public static final Map<Integer,String> expected = new HashMap<>();
    static {
        expected.put(0,"int");
        expected.put(1,"main");
        expected.put(2,"(");//57,
        expected.put(3,")");//59
        expected.put(4,"{");//60
        expected.put(5,"char|int|id|switch");
        expected.put(8,"}|int|char|id|switch");
        expected.put(11,"id");//13,16,58
        expected.put(14,",|;");//18
        expected.put(20,"=|+=|-=|*=|/=|%=");
        expected.put(21,"lit|id|(");//27,29,32,35,38,41,44,48,50,52,54
        expected.put(22,";|+|-|)|%|/|*");//28,30
        expected.put(26,";|+|-");//33,36,39,42,45
        expected.put(55,")|+|-");
        expected.put(61,"case");
        expected.put(62,"}|case|default");
        expected.put(65,"}");
        expected.put(67,":");//76
        expected.put(68,"}|char|int|id|switch|break");
        expected.put(70,"}|case|default|char|int|id|switch|break");//77
        expected.put(71,";");
        expected.put(75,"lit");
    }

    public static List<String> literals = new ArrayList<>();
    public static List<String> identifiers = new ArrayList<>();

    public static boolean isServiceWord(String word){
        if((word==null) || (word.isEmpty())) return false;
        return serviceWords.contains(word);
    }
    public static boolean isDelimetr(String ch){
        return delimetrs.contains(ch);
    }
    public TType type;
    public String value;
    public int lineNmb;

    public Token() {}
    public Token(TType type,String value,int lineNmb) {
        this.type = type;
        this.value = value;
        this.lineNmb = lineNmb;
    }
    @Override
    public String toString() {
            return String.format("%s - %s",value,type);
    }

    public static class OutToken{
        public OutTType type;
        public int index;
        public enum OutTType{
            S,D,L,I,R
        }
        public OutToken() {
        }
        public OutToken(OutTType type, int index) {
            this.type = type;
            this.index = index;
        }
        @Override
        public String toString() {
            return String.format("%s - %s",type,index);
        }
    }
}
