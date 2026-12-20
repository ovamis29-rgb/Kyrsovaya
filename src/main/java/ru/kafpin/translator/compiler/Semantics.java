package ru.kafpin.translator.compiler;

import ru.kafpin.translator.model.Token.*;

import java.util.*;

public class Semantics {
    Deque<String> jvmStack;
    Deque<String> opStack;
    Deque<String> switchStack;
    String type;
    int switchCounter;
    Map<String, String[]> variables;
    Map<String, Set<String>> caseLiterals;
    List<String> semanticErrors;
    List<String> semanticWarnings;
    List<String> poliz;
    String globalVar;

    public Semantics() {
        this.jvmStack = new ArrayDeque<>();
        this.opStack = new ArrayDeque<>();
        this.switchStack = new ArrayDeque<>();
        variables = new HashMap<>();
        poliz = new ArrayList<>();
        caseLiterals = new HashMap<>();
        semanticErrors = new ArrayList<>();
        semanticWarnings = new ArrayList<>();
    }

    public List<String> getSemanticErrors() {
        return semanticErrors;
    }

    public Map<String, String[]> getVariables() {
        return variables;
    }

    public List<String> getSemanticWarnings() {
        return semanticWarnings;
    }

    public List<String> getPoliz() {
        return poliz;
    }
    /**
     * Генерирует начало кода программы
     * */
    public void d0() {
        poliz.add("_start");
    }

    /**
     * Генерирует конец кода программы
     * */
    public void d1() {
        poliz.add("_end");
    }
    /**
     * Запоминает тип переменной в глобальную переменную
     * @param type тип переменной
     */
    public void d2(String type) {
        this.type = type;
    }
    /**
     * Помещает переменную в стек + проверка на объявление
     * @param var имя переменной
     */
    public void d3(String var){
        globalVar = var;
        if (!variables.containsKey(var)) {
            semanticErrors.add("Error: Переменная '" + var + "' не объявлена");
            jvmStack.push("?");
            poliz.add(var);
        }else{
            globalVar = var;
            jvmStack.push(var);
            poliz.add("@"+var);
        }
    }
    /**
     * Задается тип переменной с проверкой на ранее объявленный тип и саму переменную
     * @param var имя переменной
     */
    public void d4(String var){
        if(variables.containsKey(var)){
            semanticErrors.add("Error: Переменная '" + var + "' уже объявлена с типом "+variables.get(var)[0]);
        }else{
            variables.put(var, new String[]{type,null});
        }
    }

    /**
     * Резервирует счётчик метки, сохраняет в стеке
     * @param var значение переменной switch
     */
    public void d5(String var){
        String[] info = variables.get(var);
        if (info == null) {
            semanticErrors.add("Error: Переменная '" + var + "' не объявлена");
        } else if (info[1] == null) {
            semanticWarnings.add("Warning: переменная '" + var + "' не проинициализирована");
        }
        switchCounter++;
        String label = String.valueOf(switchCounter);
        switchStack.push(var);
        switchStack.push(label);
        caseLiterals.put(label, new HashSet<>());

    }
    /**
     * Присваивает результат вершины стека переменной
     */
    public void d6(){
        poliz.add("=");
        String value = jvmStack.pop();
        String var = jvmStack.pop();
        String[] info = variables.get(var);
        if (var.equals("?") || info == null) {
            return;
        }
        String varType = info[0];
        boolean valueIsInt = value.matches("-?\\d+");
        boolean valueIsChar = !valueIsInt && !value.isEmpty();

        if (varType.equals("int") && !valueIsInt) {
            semanticErrors.add("Error: Несовместимый тип при присваивании переменной '" + var + "'");
        } else if (varType.equals("char") && !valueIsChar) {
            semanticErrors.add("Error: Несовместимый тип при присваивании переменной '" + var + "'");
        }
        if (valueIsInt) {
            int v = Integer.parseInt(value);
            if (v < -32768 || v > 32767) {
                semanticErrors.add("Error: Переполнение при присваивании переменной '" + var + "'");
            }
        }
        info[1] = value;
    }

    /**
     * Проверка уникальности значения case + запись сравнения в полиз
     * @param lit значение case
     */
    public void d8(String lit) {
        String label = switchStack.peek();
        if(label!=null){
            Set<String> literals = caseLiterals.get(label);
            if(literals!=null && !literals.add(lit)){
                semanticErrors.add("Error: Дублирование метки case '"+lit+"'");
            }
            poliz.add(currentVar());
            poliz.add(lit);
            poliz.add("if != goto L"+label+"_else");
        }
    }

    /**
     * Повторно помещает переменную в стек и полиз
     */
    public  void d15(){
        jvmStack.push(globalVar);
        poliz.add(globalVar);
    }
    /**
     * Помещает знак операции в стек операций,
     * при более приоритетный операции отдает на вычисление
     * @param operand знак операции
     */
    public void d9(String operand){
        int priority = priority(operand);
        while(!opStack.isEmpty()){
            String top = opStack.peek();
            if (top.equals("(") || top.equals("=")) break;
            if (priority(top)<= priority) d10();
            else break;
        }
        opStack.push(operand);
    }
    /**
     *Выполняет операцию на вершине стека операций
     */
    public void d10(){
        if (opStack.isEmpty()) return;
        String op = opStack.pop();
        if (op.equals("=")) {
            return;
        }
        int result = 0;
        int right = val(jvmStack.pop());
        int left = val(jvmStack.pop());

        switch (op) {
            case "+":
                result = left + right;
                break;
            case "-":
                result = left - right;
                break;
            case "*":
                result = left * right;
                break;
            case "/":
                if (right == 0) {
                    semanticErrors.add("Error: Деление на ноль");
                    result = 0;
                } else {
                    result = left / right;
                }
                break;
            case "%":
                if (right == 0) {
                    semanticErrors.add("Error: Деление на ноль");
                    result = 0;
                } else {
                    result = left % right;
                }
                break;
            default:
                result = right;
                break;
        }
        if (result < -32768 || result > 32767) {
            semanticErrors.add("Error: Переполнение при арифметической операции");
        }
        poliz.add(op);
        jvmStack.push(String.valueOf(result));
    }

    /**
     * Помещает литерал в стек и полиз
     * @param lit знаечние литерала
     */
    public void d11(String lit){
        jvmStack.push(lit);
        poliz.add(lit);
    }

    /**
     * Снимает запись со стека switch и генерирует метку конца switch
     */
    public void d12(){
        String label = switchStack.pop();
        switchStack.pop();
        caseLiterals.remove(label);
        poliz.add("L"+label+"_end:");
    }

    /**
     * Генерирует метку перехода при несовпадении значения case
     */
    public void d13(){
        String label = currentLabel();
        if(label!=null) poliz.add("L"+label+"_else:");
    }
    /**
     * Генерирует метку break с проверкой, что он находится внутри switch и заносит его в полиз
     */
    public void d14(){
        String label = currentLabel();
        if (label == null) {
            semanticErrors.add("Error: Оператор break вне оператора switch");
            return;
        }
        if(label!=null) poliz.add("goto L"+label+"_end");
    }
    /**
     * Помещает скобку в стек операций, при закрывающей скобке выполняет действие на вершине стека
     * @param bracket скобка
     */
    public void d16(String bracket){
        if(bracket.equals("("))opStack.push(bracket);
        else{
            while (!opStack.isEmpty() && !opStack.peek().equals("(")) {
                d10();
            }
            if (!opStack.isEmpty()) opStack.pop();
        }
    }
    /**
     * Возвращает значение переменной по имени
     * @param var имя переменной
     * @return значение переменной
     */
    private int val(String var){
            String[] info = variables.get(var);
            if(info!=null){
                if(info[1]==null){
                    semanticErrors.add("Error: Переменная '" + var + "' не имеет значения");
                    return 0;
                }
                return Integer.parseInt(info[1]);
            }
            try{
                return Integer.parseInt(var);
            } catch (NumberFormatException e) {
                return 0;
            }
        }

    /**
     * Возвращает текущую метку switch
     * @return значение текущей метки
     */
    private String currentLabel(){
        return switchStack.peek();
    }
    /**
     *Возвращает переменную текущего switch
     * @return имя переменной
     */
    private String currentVar(){
       String label = switchStack.pop();
       String var = switchStack.peek();
       switchStack.push(label);
       return var;
    }

    int priority(String op) {
        switch (op) {
            case "(": case ")": return 1;
            case "*": case "/": case "%": return 2;
            case "+": case "-": return 3;
            case "=": return 4;
            default: return 4;
        }
    }
}

