package ru.kafpin.translator.compiler;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static ru.kafpin.translator.model.Token.delimetrs;
import static ru.kafpin.translator.model.Token.serviceWords;
import static ru.kafpin.translator.model.Token.*;
import static ru.kafpin.translator.model.Token.OutToken.*;

public class SintaxLL {
    List<OutToken> outTokens;
    int index;
    Semantics semantics;
    List<String> semErrors;


    public SintaxLL(List<OutToken> outTokens, Semantics semantics) throws IOException{
        this.outTokens = outTokens;
        index=0;
        this.semantics = semantics;
        semErrors = new ArrayList<>();
    }

    //<прог> ::= int main(){<спис_опер>}
    public int prog(){
         int kod;
         OutToken tmp = peek();
         if (tmp == null) return 102;
         semantics.d0();
         if (!(tmp.type==OutTType.S && tmp.index == 0))  return 0;  //int
         index++;

        tmp=peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.S && tmp.index ==2))  return 2;  //main
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D && tmp.index ==11)) return 18;  //(
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D && tmp.index ==12)) return 19;  //)
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D && tmp.index ==13)) return 20;  // {
        index++;

        kod = spis_oper();
        if (kod>=0) return kod;

        if(index>=outTokens.size()) return 21;
        tmp=peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D && tmp.index == 14)) return 21;  // }
        index++;

        semantics.d1();
        return -1;
    }

//<спис_опер> ::= <опер> <X>
    public int spis_oper() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        kod = oper();
        if (kod>=0) return kod;

        return proc_X();
    }
    // <опер> ::= int <спис_перем>;
    // <опер> ::=  char <спис_перем>;
    //<опер> ::=  <выбор>
    //<опер> ::=  id <опер`>

    public int oper() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;
        if (tmp.type==OutTType.I){//id
            semantics.d3(identifiers.get(tmp.index));
            index++;
            return oper1();
        }
        switch (tmp.index){
            case 0: {  if (!(tmp.type==OutTType.S)) return 0; //int
                index++;
                semantics.d2("int");
                kod = spis_perem();
                if(kod>=0) return kod;

                tmp=peek();
                if (tmp == null) return 102;
                if (!(tmp.type==OutTType.D && tmp.index == 15)) return 22;  // ;
                index++;
                break;
            }
            case 1: {  if (!(tmp.type==OutTType.S)) return 1; // char
                index++;
                semantics.d2("char");
                kod = spis_perem();
                if(kod>=0) return kod;

                tmp=peek();
                if (tmp == null) return 102;
                if (!(tmp.type==OutTType.D && tmp.index == 15)) return 22;  // ;
                index++;
                break;
            }
            case 3: {   return  vibor();}
        }
        return -1;
    }
//    <X> ::= ε | } default break
//    <X> ::= <спис_опер> | int char switch id

    public int proc_X() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(((tmp.type==OutTType.D) && (tmp.index==14))
                || ((tmp.type==OutTType.S) && (tmp.index==4))
                || ((tmp.type==OutTType.S) && (tmp.index==5))){ // } default break
            return -1;
        }else if((tmp.type==OutTType.S && (tmp.index==0 || tmp.index==1 || tmp.index==3)) || (tmp.type==OutTType.I)){
            return spis_oper();
        }else{
            return -1;
        }
    }

    //  <опер`> ::=  = <выраж>;
    //  <опер`> ::=  += <выраж>;
    //  <опер`> ::=  -= <выраж>;
    //  <опер`> ::=  *= <выраж>;
    //  <опер`> ::=  /= <выраж>;
    //  <опер`> ::=  %= <выраж>;
    public int oper1() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D) || !(tmp.index>=0 && tmp.index <=5)) return 7;
        switch (tmp.index){
            case 0: {  //=
                semantics.d9(delimetrs.get(tmp.index));
                index++;
                kod = virazh();
                if(kod>=0)  return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
            case 1: { //+=
                semantics.d15();
                semantics.d9("+");
                index++;
                kod = virazh();
                if(kod>=0)  return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
            case 2: { //-=
                semantics.d15();
                semantics.d9("-");
                index++;
                kod = virazh();
                if (kod >= 0) return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
            case 3: { //*=
                semantics.d15();
                semantics.d9("*");
                index++;
                kod = virazh();
                if(kod>=0)  return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
            case 4: { // /=
                semantics.d15();
                semantics.d9("/");
                index++;
                kod = virazh();
                if(kod>=0)  return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
            case 5: { // %=
                semantics.d15();
                semantics.d9("%");
                index++;
                kod = virazh();
                if(kod>=0)  return kod;
                semantics.d10();
                semantics.d6();
                break;
            }
        }

        tmp=peek();
        if (tmp == null) return 22;
        if (!(tmp.type ==OutTType.D && tmp.index == 15)){
            if(tmp.type==OutTType.L || tmp.type==OutTType.I) return 13;
            if(tmp.type==OutTType.D && tmp.index==12) return 101;
            return 22;  // ;
        }
        index++;

        return -1;
    }
    //<спис_перем> ::= id<B>
    public int spis_perem() {
        int kod;

        OutToken tmp = peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.I)) return 99; //идентификатор
        semantics.d4(identifiers.get(tmp.index));
        index++;
        return proc_B();
    }

    // <B> ::= ε | ;
    // <B> ::= ,id <B> | ,

    public int proc_B() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        if(tmp.type==OutTType.D && tmp.index == 16){ //,
            index++;
            tmp=peek();
            if (tmp == null) return 102;
            if(!(tmp.type==OutTType.I)) return 99;
            semantics.d4(identifiers.get(tmp.index));
            index++;

            return proc_B();
        }else{
            return -1;
        }
    }
    //<выбор> ::= switch (id){<спис_вет><по_умол>}
    public int vibor() {
        int kod;

        OutToken tmp = peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.S && tmp.index==3)) return 3; //switch
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.D && tmp.index==11)) return 18; //(
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.I)) return 99; //дентификатор
        semantics.d5(identifiers.get(tmp.index));
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.D && tmp.index==12)) return 19; //)
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.D && tmp.index==13)) return 20; //{
        index++;

        kod = spis_vet();
        if(kod>=0) return kod;

        kod = po_ymol();
        if(kod>=0) return kod;

        tmp=peek();
        if(tmp == null || (!(tmp.type==OutTType.D && tmp.index==14))) return 21; //}
        semantics.d12();
        index++;

        return -1;
    }

    //<спис_вет> ::= <ветка><D>
    public int spis_vet() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        kod = vetka();
        if((kod>=0)) return kod;

        return proc_D();
    }
    //<D> ::= ε | } default
    //<D> ::= <спис_вет>  | case
    public int proc_D() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(tmp.type==OutTType.S && tmp.index==6){ // case
            return spis_vet();
        }
        return -1;
    }

    // <ветка> ::= case lit:<блок>
    public int vetka() {
        int kod;

        OutToken tmp = peek();
        if (tmp == null) return 102;
        if(!(tmp.type== OutTType.S && tmp.index==6)) return 6; //case
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.L)) return 100; //lit
        semantics.d8(literals.get(tmp.index));
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.D && tmp.index==17)) return 24; //:
        index++;

        kod = blok();
        if(kod>=0) return kod;
        semantics.d13();

        return -1;
    }

    //<блок> ::= <спис_опер><G> | int char switch id
    //<блок> ::= break; | break
    //<блок> ::= ε | } default case
    public int blok() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(tmp.type==OutTType.S && tmp.index==5){ // break
            index++;

            tmp=peek();
            if (tmp == null) return 102;
            if (!(tmp.type ==OutTType.D && tmp.index == 15)) return 22;  // ;
            index++;
            semantics.d14();
            return -1;
        }
        else if (((tmp.type == OutTType.D && tmp.index==14)
                || (tmp.type == OutTType.S && tmp.index==4)
                || (tmp.type == OutTType.S && tmp.index==6))) { // не } default case
            return -1;
        }
        else{
            kod = spis_oper();
            if(kod>=0) return kod;

            return proc_G();
        }
    }

    //<G> ::= ε | } case default
    //<G> ::= break; | break
    public int proc_G() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(tmp.type== OutTType.S && tmp.index==5) { //break
            index++;

            tmp=peek();
            if (tmp == null) return 102;
            if(!(tmp.type==OutTType.D && tmp.index==15)) return 22; //;
            semantics.d14();
            index++;
            return -1;
        }
        return -1;
    }

    //<по_умол> ::= default:<блок> | default
    //<по_умол> ::= ε | }
    public int po_ymol() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(!(tmp.type==OutTType.S && tmp.index==4)) return -1; //default
        index++;

        tmp=peek();
        if (tmp == null) return 102;
        if(!(tmp.type==OutTType.D && tmp.index==17)) return 24; //:
        index++;

        return blok();
    }
    //<выраж>  ::= <терм><T>
    public int virazh() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        kod = term();
        if(kod>=0) return kod;

        return proc_T();
    }

    //<T> ::= ε | ; )
    //<T> ::= <выраж`> | + -
    public int proc_T() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if(tmp.type==OutTType.D && (tmp.index==6 || tmp.index==7)) return virazh1(); //+ -
        else{ //; )
            return -1;
        }
    }
    //<выраж`> ::= +<терм><T> | +
    //<выраж`> ::= -<терм><T> | -
    public int virazh1() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;
        if (!(tmp.type==OutTType.D)) return 13;
        index++;
        if(tmp.index==6){ //+
            semantics.d9("+");
            kod = term();
            if(kod>=0) return kod;

            kod = proc_T();
            if(kod>=0) return kod;
            semantics.d10();
            return -1;
        }else{ //-
            semantics.d9("-");
            kod = term();
            if(kod>=0) return kod;

            kod = proc_T();
            if(kod>=0) return kod;
            semantics.d10();
            return -1;
        }
    }


    //<терм> ::= <множ><E>
    public int term() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        kod = mnozh();
        if(kod>=0) return kod;

        return proc_E();
    }

    //<E> ::= ε | ; ) + -
    //<E> ::= <терм`>  | * \ %
    public int proc_E() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return -1;

        if((tmp.type==OutTType.D && tmp.index==8)
                || (tmp.type==OutTType.D && tmp.index==9)
                || (tmp.type==OutTType.D && tmp.index==10)){ // * \ %
            return term1();
        }else{
            return -1;
        }
    }

    //<терм`> ::= *<множ><E> | *
    //<терм`>  ::= /<множ><E> | /
    //<терм`>  ::= %<множ><E> | %
    public int term1() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        if (!(tmp.type==OutTType.D)) return 15;
        switch (tmp.index){
            case 8: //*
                semantics.d9("*");
                index++;

                kod = mnozh();
                if(kod>=0) return kod;

                kod = proc_E();
                if(kod>=0) return kod;

                semantics.d10();
                return -1;
            case 9: // /
                semantics.d9("/");
                index++;

                kod = mnozh();
                if(kod>=0) return kod;

                kod = proc_E();
                if(kod>=0) return kod;

                semantics.d10();
                return -1;
            case 10: // %
                semantics.d9("%");
                index++;

                kod = mnozh();
                if(kod>=0) return kod;

                kod = proc_E();
                if(kod>=0) return kod;

                semantics.d10();
                return -1;
        }
        return -1;
    }

    // <множ> ::= lit | lit
    //<множ> ::= id  | id
    //<множ> ::= (<выраж>) | (
    public int mnozh() {
        int kod;
        OutToken tmp = peek();
        if (tmp == null) return 102;

        if(tmp.type==OutTType.D && tmp.index==11){ //(
            semantics.d16("(");
            index++;

            kod = virazh();
            if(kod>=0) return kod;

            tmp=peek();
            if (tmp == null) return 102;
            if(!(tmp.type==OutTType.D && tmp.index==12)) return 19; //)
            semantics.d16(")");
            index++;
        } else if (tmp.type==OutTType.I) { // id
            semantics.d3(identifiers.get(tmp.index));
            index++;
        }else if(tmp.type==OutTType.L){ //lit
            semantics.d11(literals.get(tmp.index));
            index++;
        }else{
            return 100;
        }
        return -1;
    }
    private OutToken peek() {
        return index < outTokens.size() ? outTokens.get(index) : null;
    }
    public String error(int errCode){
        String expected;
        if(errCode<7){
            expected = serviceWords.get(errCode);
        }
        else if(errCode<=25){
            expected = delimetrs.get(errCode-7);
        } else if (errCode==99) {
            expected = "идентификатор";
        }else if(errCode==101) {
            expected = "; - возможно лишняя )";
        } else if(errCode==102){
            return "Неожиданный конец файла";
        }
        else{
            expected = "литерал";
        }

        return " Ожидалось - "+"\'"+expected+"\'";
    }
}
