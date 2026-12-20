package ru.kafpin.translator.compiler;

import ru.kafpin.translator.model.Token;

import java.util.ArrayList;
import java.util.List;

import static ru.kafpin.translator.model.Token.*;
import static ru.kafpin.translator.model.Token.OutToken;

public class Leckser {
    static boolean flag = false;
    static List<String> errors = new ArrayList<>();

    public static List<String> getErrors() {
        return errors;
    }
    private static void error(int strNmb, String msg) {
        errors.add("Строка " + strNmb + ": " + msg);
    }
    public static void reset() {
        flag = false;
        errors.clear();
    }
    public static List<Token> detection(String line, int strNmb){
        List<Token> result = new ArrayList<>();
        char[] chars = line.toCharArray();
        int idx = 0;
        int  length = line.length();
        while (idx < length){
            char ch = chars[idx];
            if(Character.isWhitespace(ch)){
                idx++;
                continue;
            }
            if(chars[idx] =='/' && idx+1<chars.length && chars[idx+1] =='/'){
                break;
            }
            if(chars[idx] =='/' && idx+1<chars.length && chars[idx+1]=='*'){
                flag=true;
                idx+=2;
                continue;
            }
            if(flag){
                if(chars[idx] =='*' && idx+1<chars.length && chars[idx+1]=='/') {
                    flag = false;
                    idx+=2;
                }else{
                    idx++;
                }
                continue;
            }
            if(Character.isLetter(ch) || ch == '_'){
                StringBuilder word = new StringBuilder();
                while(idx<chars.length && ((Character.isLetterOrDigit(chars[idx]))  || chars[idx] == '_')){
                    word.append(chars[idx]);
                    idx++;
                }
                if(word.length()>20){
                    word.setLength(20);
                }
                String resultStr = word.toString();
                Token token = new Token(TType.IDENTIFIER,resultStr,strNmb);
                result.add(token);

            }
            else if(Character.isDigit(ch)){
                StringBuilder word = new StringBuilder();
                boolean flag = true;
                while(idx<chars.length && Character.isDigit(chars[idx])){
                    word.append(chars[idx]);
                    idx++;
                    if(idx<chars.length && Character.isLetter(chars[idx])){
                        while(true){
                            if(idx>=chars.length) break;
                            else if(!Character.isLetterOrDigit(chars[idx])){
                                break;
                            }
                            word.append(chars[idx]);
                            idx++;
                        }
                        error(strNmb,word+" - Идентификатор не может начинаться с цифры!");
                        flag = false;
                    }
                }
                if (flag && (Integer.parseInt(word.toString()) >>> 16) != 0) {
                    error(strNmb," - Целочисленная константа "+word+
                            " превышает допустимое максимальное значение - 2 байта");
                } else if (flag) {
                    Token token = new Token(TType.LITERAL,word.toString(),strNmb);
                    result.add(token);
                }
            }
            else if(ch == '+' || ch == '%' || ch == '-' || ch == '*' || ch == '/'){
                StringBuilder word = new StringBuilder();
                word.append(ch);
                idx++;
                if(idx<chars.length && chars[idx] == '='){
                    word.append(chars[idx]);
                    idx++;
                }
                Token token = new Token(TType.DELIMETR,word.toString(),strNmb);
                result.add(token);
            }
            else if(ch == '=' || ch == '(' || ch == ')' || ch == ':' || ch == ';'|| ch == ',' || ch == '{'
                    || ch == '}'){
                String word = String.valueOf(ch);
                Token token = new Token(TType.DELIMETR,word,strNmb);
                result.add(token);
                idx++;
            }
            else if(ch == '\''){
                StringBuilder word = new StringBuilder();
                idx++;

                while (idx < chars.length && chars[idx] != '\'') {
                    word.append(chars[idx]);
                    idx++;
                }
                if(idx < chars.length && chars[idx] == '\''){
                    idx++;
                }else {
                    error(strNmb," - Незакрытый char-литерал!");
                }
                if (word.length()==0) error(strNmb,
                        " - Тип char '' должен содержать хотя бы один символ!");
                Token tk = new Token(TType.LITERAL,word.toString(),strNmb);
                result.add(tk);
            }else {
                error(strNmb, " - Недопустимый символ '" + ch + "'");
                idx++;
            }
        }
        return result;
    }

    public static void intermTables(List<Token> lecksems){
        for(Token tk :lecksems){
            if(tk.type==TType.IDENTIFIER && !isServiceWord(tk.value) && !identifiers.contains(tk.value)){
                identifiers.add(tk.value);
            } else if(tk.type==TType.LITERAL && !literals.contains(tk.value)){
                literals.add(tk.value);
            }
        }
    }

    public static List<OutToken> finalTokens(List<Token> lecksems){
        List<OutToken> result = new ArrayList<>();
        for(Token tk :lecksems){
            if(Token.isServiceWord(tk.value)){
                int idx = serviceWords.indexOf(tk.value);
                OutToken otk = new OutToken(OutToken.OutTType.S,idx);
                result.add(otk);
            } else if (Token.isDelimetr(tk.value)) {
                int idx = delimetrs.indexOf(tk.value);
                OutToken otk = new OutToken(OutToken.OutTType.D,idx);
                result.add(otk);
            } else if (tk.type==TType.LITERAL) {
                int idx = literals.indexOf(tk.value);
                OutToken otk = new OutToken(OutToken.OutTType.L,idx);
                result.add(otk);
            } else{
                int idx = identifiers.indexOf(tk.value);
                OutToken otk = new OutToken(OutToken.OutTType.I,idx);
                result.add(otk);
            }
        }
        return result;
    }
}
