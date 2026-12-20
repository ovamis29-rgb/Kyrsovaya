package ru.kafpin.translator.compiler;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Coder {
    File file;
    private final List<String> code = new ArrayList<>();
    private final Map<String,Integer> slots = new HashMap<>();
    private int depth = 0; //текущая глубина стека
    private int maxDepth = 0; //максимальная глубина стека
    private int slotLabel = 1; //количестов слотов под переменные
    private String currentVar;

    public Coder(){
        file = new File("src/main/resources/ru/kafpin/translator/byteCodes/byteCode.txt");
    }

    public List<String> getCode() {
        return code;
    }

    /**
     * Генерирует байт-код по полизу
     * @param poliz
     */
    public void generate(List<String> poliz){
        code.clear();
        depth = 0;
        maxDepth = 0;
        slotLabel = 1;
        for(String elm:poliz){
            if (elm.equals("_start")) g0();
            else if (elm.equals("_end")) g1();
            else if (elm.matches("\\d+")) g11(elm);
            else if(elm.startsWith("goto ")) g14(elm.substring(5));
            else if (elm.startsWith("@")) g2(elm.substring(1));
            else if (elm.equals("=")) g6();
            else if (elm.length()==1 && "+-%/*".contains(elm)) g10(elm);
            else if (elm.matches("L\\d+_end:") || elm.matches("L\\d+_else:")) g12(elm);
            else if (elm.endsWith(":")) g18(elm);
            else if (elm.startsWith("if != goto ")) g17(elm);
            else g3(elm);
        }
        try(FileWriter writer = new FileWriter(file)){
            for(String line:code){
                writer.write(line);
                writer.write("\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Генерирует начало программы
     */
    public void g0(){
        code.add("public static main([Ljava/lang/String;)V");
    }
    /**
     * Генерирует конец программы
     */
    public void g1(){
        code.add("      RETURN");
        code.add("      MAXSTACK = " + Math.max(maxDepth, 1));
        code.add("      MAXLOCALS = " + Math.max(slotLabel, 1));
    }
    /**
     * Присваивает текущую переменную для присваивания
     */
    public void g2(String var){
        currentVar = var;
    }
    /**
     * Генерирует чтение локальной переменной
     * @param var имя переменной
     */
    public void g3(String var){
        code.add("      iload "+slot(var));
        depth++;
        if(depth>maxDepth) maxDepth=depth;
    }
    /**
     * Генерирует снятие значения с вершины стека и присваение
     * ее текущей локальной переменной
     */
    public void g6(){
        code.add("      istore "+slot(currentVar));
        depth--;
        if(depth>maxDepth) maxDepth=depth;
    }
    /**
     * Генерирует выполнение соответствующей арифметической операции
     * @param op знак операции
     */
    public void g10(String op){
        switch (op){
            case "+":
                code.add("      iadd"); break;
            case "-":
                code.add("      isub"); break;
            case "*":
                code.add("      imul"); break;
            case "/":
                code.add("      idiv"); break;
            case "%":
                code.add("      irem"); break;
        }
        depth--;
    }
    /**
     * Генерирует помещение на стек соответствующей константы
     * @param lit значение константы
     */
    public void g11(String lit){
        int var = Integer.parseInt(lit);
        if(var>=0 && var<=5) code.add("      iconst_"+var);
        else if(var>=-128 && var<=127) code.add("      bipush "+var);
        else if(var>=-32768 && var<=32767) code.add("      sipush "+var);
        else code.add("      ldc "+var);
        depth += 1;
        if(depth>maxDepth) maxDepth=depth;
    }
    /**
     * Размещает метку в коде без преобразования
     * @param label имя метки
     */
    public void g12(String label){
        code.add(label);
    }
    /**
     * Генерирует безусловный переход на метку
     * @param label имя метки
     */
    public void g14(String label){
        code.add("      goto "+label);
    }

    /**
     * Генерирует условный переход по несовпадению операндов
     * @param elm элемент полиза
     */
    public void g17(String elm){
        code.add("      if_icmpne " + elm.substring(11));
        depth -= 2;
    }

    /**
     * Размещает метку перехода в коде
     * @param elm метка
     */
    public void g18(String elm){
        code.add(elm);
    }

    /**
     * Возвращает номер слота локальной переменной
     * @param var имя переменной
     * @return номер слота в памяти стека
     */
    private int slot(String var){
        Integer s = slots.get(var);
        if (s == null) { s = slotLabel; slots.put(var, s); slotLabel++; }
        return s;
    }
}
