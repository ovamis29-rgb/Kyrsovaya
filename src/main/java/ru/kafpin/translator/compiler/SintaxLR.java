package ru.kafpin.translator.compiler;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import static ru.kafpin.translator.model.Token.*;
import static ru.kafpin.translator.model.Token.OutToken.*;

public class SintaxLR {
    List<OutToken> outTokens;
    int index;
    Deque<Integer> states; //стек состояний
    Deque<OutToken> razbor; //стек разбора

    public SintaxLR(List<OutToken> outTokens) {
        this.outTokens = outTokens;
        states = new ArrayDeque<>(100);
        razbor = new ArrayDeque<>(100);
    }
    void sdvig(){ //закидываем в стек разбора токенов следущий токен
        razbor.push(outTokens.get(index++));
    }
    void perehod(int numbr){ //
        states.push(numbr);
    }
    void privedenie(int amount,OutToken token){
        for(int i=0;i<amount;i++){
            states.pop();
            razbor.pop();
        }
        razbor.push(token);
    }
    int sintax(){
        states.push(0);
        while(true){
            switch (states.peek()){
                case 0:
                    if(razbor.isEmpty()) sdvig();
                    if(razbor.peek().type==OutTType.R && razbor.peek().index==0) return -1; //<прог>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(1); break; } //int
                    else return states.peek();
                case 1:
                    if(razbor.peek().type==OutTType.S && razbor.peek().index==0) sdvig();//int
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==2)) { perehod(2); break; } //main
                    else return states.peek();
                case 2:
                    if(razbor.peek().type==OutTType.S && razbor.peek().index==2){ sdvig();//main
                        break;}
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(3); break; } //(
                    else return states.peek();
                case 3:
                    if(razbor.peek().type==OutTType.D && razbor.peek().index==11){ sdvig(); break;} //(
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==12)) { perehod(4); break; } //)
                    else return states.peek();
                case 4:
                    if(razbor.peek().type==OutTType.D && razbor.peek().index==12){ sdvig(); break;}//)
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==13)) { perehod(5); break; } //{
                    else return states.peek();
                case 5:
                    if(razbor.peek().type==OutTType.D && razbor.peek().index==13) {sdvig();break;}//{
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==1)) { perehod(8); break; } //<спис_опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==2)) { perehod(6); break; }//<опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==4)) { perehod(7); break; }//<выбор>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==1)) { perehod(11); break; }//char
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(13); break; }//int
                    if((razbor.peek().type== OutTType.I)) { perehod(20); break; }//id
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==3)) { perehod(57); break; }//switch
                    else return states.peek();
                case 6:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==2){ //<опер>
                        privedenie(1,new OutToken(OutTType.R,1));//<спис_опер>
                        break;
                    }
                    else return states.peek();
                case 7:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==4){ //<выбор>
                        privedenie(1,new OutToken(OutTType.R,2));
                        break;
                    }
                    else return states.peek();
                case 8:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==1){//<спис_опер>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==14)) { perehod(9); break; }//}
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==2)) { perehod(10); break; }//<опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==4)) { perehod(7); break; }//<выбор>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==1)) { perehod(11); break; }//char
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(13); break; }//int
                    if((razbor.peek().type== OutTType.I)) { perehod(20); break; }//id
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==3)) { perehod(57); break; }//switch
                    else return states.peek();
                case 9:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==14){ //}
                        privedenie(7,new OutToken(OutTType.R,0));
                        break;
                    }
                    else return states.peek();
                case 10:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==2){ //<опер>
                        privedenie(2,new OutToken(OutTType.R,1));//<спис_опер>
                        break;
                    }
                    else return states.peek();
                case 11:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==1){ sdvig();break;}//char
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==3)) { perehod(14); break; }//<спис_перем>
                    if((razbor.peek().type== OutTType.I)) { perehod(12); break; }//id
                    else return states.peek();
                case 12:
                    if(razbor.peek().type== OutTType.I){ //id
                        privedenie(1,new OutToken(OutTType.R,3));//<пис_перем>
                        break;
                    }
                    else return states.peek();
                case 13:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==0){sdvig();break;}//int
                    if((razbor.peek().type== OutTType.I)) { perehod(12); break; } //id
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==3)) { perehod(18); break; }//<спис_перем>
                    else return states.peek();
                case 14:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==3){//<спис_перем>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(15); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==16)) { perehod(16); break; }//,
                    else return states.peek();
                case 15:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(3,new OutToken(OutTType.R,2));
                        break;
                    }
                    else return states.peek();
                case 16:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==16){sdvig();break;}//,
                    if((razbor.peek().type== OutTType.I)) { perehod(17); break; }//id
                    else return states.peek();
                case 17:
                    if(razbor.peek().type== OutTType.I){ //id
                        privedenie(3,new OutToken(OutTType.R,3));//<спис_перем>
                        break;
                    }
                    else return states.peek();
                case 18:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==3){//<спис_перем>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==16)) { perehod(16); break; }//,
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(19); break; }//;
                    else return states.peek();
                case 19:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(3,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 20:
                    if(razbor.peek().type== OutTType.I){sdvig();break;}//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==0)) { perehod(21); break; }//=
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==1)) { perehod(32); break; }//+=
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==2)) { perehod(35); break; }//-=
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==4)) { perehod(38); break; }//*=
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==3)) { perehod(41); break; }// /=
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==5)) { perehod(44); break; }//%=
                    else return states.peek();
                case 21:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==0){sdvig();break;} //=
                    if( (razbor.peek().type == OutTType.R && razbor.peek().index == 9)) { perehod(26); break; }//<выраж>
                    if( (razbor.peek().type == OutTType.R && razbor.peek().index == 10)) { perehod(22); break; }//<терм>
                    if( (razbor.peek().type == OutTType.R && razbor.peek().index == 11)) { perehod(23); break; }//<множ>
                    if( (razbor.peek().type == OutTType.L)) { perehod(24); break; }//lit
                    if( (razbor.peek().type == OutTType.I)) { perehod(25); break; }//id
                    if( (razbor.peek().type == OutTType.D && razbor.peek().index == 11)) { perehod(54); break; }//(
                    else return states.peek();
                case 22:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==10){//<терм>
                        if(index < outTokens.size() && (//; + - )
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==15) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==6) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==7) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==12))){
                            privedenie(1,new OutToken(OutTType.R,9));//<выраж>
                            break;
                        }
                        else {
                            if(index < outTokens.size()) {
                                sdvig();
                                if (razbor.peek().type == OutTType.D && razbor.peek().index==10) {//%
                                    perehod(48);
                                    break;
                                }
                                if (razbor.peek().type == OutTType.D && razbor.peek().index == 9) { // /
                                    perehod(50);
                                    break;
                                }
                                if (razbor.peek().type == OutTType.D && razbor.peek().index == 8) {// *
                                    perehod(52);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                    else return states.peek();
                case 23:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==11){ //<множ>
                        privedenie(1,new OutToken(OutTType.R,10));//<терм>
                        break;
                    }
                    else return states.peek();
                case 24:
                    if(razbor.peek().type== OutTType.L){ //lit
                        privedenie(1,new OutToken(OutTType.R,11));//<множ>
                        break;
                    }
                    else return states.peek();
                case 25:
                    if(razbor.peek().type== OutTType.I){ //id
                        privedenie(1,new OutToken(OutTType.R,11));//<множ>
                        break;
                    }
                    else return states.peek();
                case 26:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(31); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 27:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==6){sdvig();break;}//+
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(28); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 28:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==10){//<терм>
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==15) || //; + - )
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==6) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==7) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==12)){
                            privedenie(3,new OutToken(OutTType.R,9)); break;} //<выраж>
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==10) || //% / *
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==9) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==8)){
                            if(index < outTokens.size()) {
                                sdvig();
                                if(outTokens.get(index).type==OutTType.D && //%
                                        outTokens.get(index).index==10){ perehod(48); break;}
                                if(outTokens.get(index).type==OutTType.D && // /
                                        outTokens.get(index).index==9){ perehod(50); break;}
                                if(outTokens.get(index).type==OutTType.D && // *
                                        outTokens.get(index).index==8){ perehod(52); break;}
                            }
                            break;
                        }
                    }
                    else return states.peek();
                case 29:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==7) {sdvig();break;} //-
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(30); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 30:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==10){//<терм>
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==15) || //; + - )
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==6) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==7) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==12)){
                            privedenie(3,new OutToken(OutTType.R,9)); //<выраж>
                            break;
                    }
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==10) || //% / *
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==9) ||
                                (outTokens.get(index).type==OutTType.D && outTokens.get(index).index==8)){
                            if(index < outTokens.size()) {
                                sdvig();
                                if (outTokens.get(index).type == OutTType.D && //%
                                        outTokens.get(index).index == 10) {
                                    perehod(48);
                                    break;
                                }
                                if (outTokens.get(index).type == OutTType.D && // /
                                        outTokens.get(index).index == 9) {
                                    perehod(50);
                                    break;
                                }
                                if (outTokens.get(index).type == OutTType.D && // *
                                        outTokens.get(index).index == 8) {
                                    perehod(52);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                    else return states.peek();
                case 31:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 32:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==0) {sdvig();break;} //=
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(33); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 33:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(34); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 34:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 35:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==2){sdvig();break;}//-=
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(36); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 36:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9) {//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(37); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 37:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 38:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==4) {sdvig();break;}//*=
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(39); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 39:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(40); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 40:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 41:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==3){sdvig();break;}// /=
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(42); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 42:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(43); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 43:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 44:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==5) {sdvig();break;}// %=
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(45); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    else return states.peek();
                case 45:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(46); break; }//;
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 46:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(4,new OutToken(OutTType.R,2));//<опер>
                        break;
                    }
                    else return states.peek();
                case 48:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==10){sdvig();break;}//%
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(49); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 49:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==11){ //<множ>
                        privedenie(3,new OutToken(OutTType.R,10));//<терм>
                        break;
                    }
                    else return states.peek();
                case 50:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==9){sdvig();break;}// /
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(51); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 51:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==11){//<терм>
                        privedenie(3, new OutToken(OutTType.R,10));
                        break;
                    }
                    else return states.peek();
                case 52:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==8){sdvig();break;}//*
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(53); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 53:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==11){ //<множ>
                        privedenie(3,new OutToken(OutTType.R,10));//<терм>
                        break;
                    }
                    else return states.peek();
                case 54:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==11){sdvig();break;}//(
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==9)) { perehod(55); break; }//<выраж>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==10)) { perehod(22); break; }//<терм>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==11)) { perehod(23); break; }//<множ>
                    if((razbor.peek().type== OutTType.L)) { perehod(24); break; }//lit
                    if((razbor.peek().type== OutTType.I)) { perehod(25); break; }//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(54); break; }//(
                    else return states.peek();
                case 55:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==9){//<выраж>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==12)) { perehod(56); break; }//)
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==6)) { perehod(27); break; }//+
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==7)) { perehod(29); break; }//-
                    else return states.peek();
                case 56:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==12){ //)
                        privedenie(3,new OutToken(OutTType.R,11));//<множ>
                        break;
                    }
                    else return states.peek();
                case 57:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==3) {sdvig();break;}//switch
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==11)) { perehod(58); break; }//(
                    else return states.peek();
                case 58:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==11){sdvig();break;}//(
                    if((razbor.peek().type== OutTType.I)) { perehod(59); break; }//id
                    else return states.peek();
                case 59:
                    if(razbor.peek().type== OutTType.I) {sdvig();break;}//id
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==12)) { perehod(60); break; }//)
                    else return states.peek();
                case 60:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==12) {sdvig();break;}//)
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==13)) { perehod(61); break; }//{
                    else return states.peek();
                case 61:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==13){sdvig();break;}//{
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==5)) { perehod(62); break; }//<спис_вет>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==6)) { perehod(63); break; }//<ветка>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==6)) { perehod(75); break; }//case
                    else return states.peek();
                case 62:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==5){ //<спис_вет>
                        if(outTokens.get(index).type==OutTType.D && outTokens.get(index).index==14){
                            privedenie(0,new OutToken(OutTType.R,8));//}
                            break;}
                        else {
                            if(index < outTokens.size()) {sdvig();}
                            break;
                        }
                    }
                    if((razbor.peek().type==OutTType.R && razbor.peek().index==6)) { perehod(64); break; }//<ветка>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==8)) { perehod(65); break; }//<по_умол>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==6)) { perehod(75); break; }//case
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==4)) { perehod(67); break; }//default
                    else return states.peek();
                case 63:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==6){ //<ветка>
                        privedenie(1,new OutToken(OutTType.R,5));//<спис_вет>
                        break;
                    }
                    else return states.peek();
                case 64:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==6){ //<ветка>
                        privedenie(2,new OutToken(OutTType.R,5));//<спис_вет>
                        break;
                    }
                    else return states.peek();
                case 65:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==8) {//<по_умол>
                        if(index<outTokens.size()){sdvig();break;}
                        else return states.peek();
                    }
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==14)) { perehod(66); break; }//}
                    else return states.peek();
                case 66:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==14) { //}
                        privedenie(8, new OutToken(OutTType.R, 4));//<выбор>
                        break;
                    }
                    else return states.peek();
                case 67:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==4) {sdvig();break;}//default
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==17)) { perehod(68); break; }//:
                    else return states.peek();
                case 68:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==17){ //:
                        if(outTokens.get(index).type==OutTType.D && outTokens.get(index).index==14){
                            privedenie(0,new OutToken(OutTType.R,7));
                            break;
                        }
                        else {//int char id switch break
                            if(index < outTokens.size()) {sdvig();}
                            break;
                        }
                    }
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==7)) { perehod(69); break; }//<блок>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==1)) { perehod(70); break; }//<спис_опер>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==5)) { perehod(73); break; }//break
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==2)) { perehod(6); break; }//<опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==4)) { perehod(7); break; }//<выбор>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==1)) { perehod(11); break; }//char
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(13); break; }//int
                    if((razbor.peek().type== OutTType.I)) { perehod(20); break; }//id
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==3)) { perehod(57); break; }//switch
                    else return states.peek();
                case 69:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==7){ //<блок>
                        privedenie(3,new OutToken(OutTType.R,8));//<по_умол>
                        break;
                    }
                    else return states.peek();
                case 70:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==1){ //<спис_опер>
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==14) ||//} case default
                                (outTokens.get(index).type==OutTType.S && outTokens.get(index).index==6) ||
                                (outTokens.get(index).type==OutTType.S && outTokens.get(index).index==4)) {
                            privedenie(1, new OutToken(OutTType.R, 7)); //<блок>
                            break;
                        }
                        else { //int char id switch break
                            if(index < outTokens.size()) {sdvig();}
                            break;
                        }
                    }
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==5)) { perehod(71); break; }//break
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==2)) { perehod(10); break; }//<опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==4)) { perehod(7); break; }//<выбор>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==1)) { perehod(11); break; }//char
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(13); break; }//int
                    if((razbor.peek().type== OutTType.I)) { perehod(20); break; }//id
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==3)) { perehod(57); break; }//switch
                    else return states.peek();
                case 71:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==5) {sdvig();break;}//break
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(72); break; }//;
                    else return states.peek();
                case 72:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(3,new OutToken(OutTType.R,7));//<блок>
                        break;
                    }
                    else return states.peek();
                case 73:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==5) {sdvig();break;}//break
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==15)) { perehod(74); break; }//;
                    else return states.peek();
                case 74:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==15){ //;
                        privedenie(2,new OutToken(OutTType.R,7));//<блок>
                        break;
                    }
                    else return states.peek();
                case 75:
                    if(razbor.peek().type== OutTType.S && razbor.peek().index==6) {sdvig();break;}//case
                    if((razbor.peek().type== OutTType.L)) { perehod(76); break; }//lit
                    else return states.peek();
                case 76:
                    if(razbor.peek().type== OutTType.L) {sdvig();break;}//lit
                    if((razbor.peek().type== OutTType.D && razbor.peek().index==17)) { perehod(77); break; }//:
                    else return states.peek();
                case 77:
                    if(razbor.peek().type== OutTType.D && razbor.peek().index==17){ //:
                        if((outTokens.get(index).type==OutTType.D && outTokens.get(index).index==14) ||//} case default
                                (outTokens.get(index).type==OutTType.S && outTokens.get(index).index==6) ||
                                (outTokens.get(index).type==OutTType.S && outTokens.get(index).index==4)){
                            privedenie(0,new OutToken(OutTType.R,7)); //<блок>
                            break;
                        }
                        else {//int char id switch break
                            if(index < outTokens.size()) {sdvig();}
                            break;
                        }
                    }
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==7)) { perehod(78); break; }//<блок>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==1)) { perehod(70); break; }//<пис_опер>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==5)) { perehod(73); break; }//break
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==2)) { perehod(6); break; }//<опер>
                    if((razbor.peek().type== OutTType.R && razbor.peek().index==4)) { perehod(7); break; }//<выбор>
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==1)) { perehod(11); break; }//char
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==0)) { perehod(13); break; }//int
                    if((razbor.peek().type== OutTType.I)) { perehod(20); break; }//id
                    if((razbor.peek().type== OutTType.S && razbor.peek().index==3)) { perehod(57); break; }//switch
                    else return states.peek();
                case 78:
                    if(razbor.peek().type== OutTType.R && razbor.peek().index==7){ //<блок>
                        privedenie(4,new OutToken(OutTType.R,6));//<ветка>
                        break;
                    }
                    else return states.peek();
            }
        }
    }
    void debug(Integer state) {
        System.err.println("Ошибка в состоянии: "+state);
        System.err.println("Стек разбора:");
        int tmp = (razbor.isEmpty() || outTokens.isEmpty() || states.isEmpty())?0:(razbor.size()<5 || outTokens.size()<5 || states.size()<5)?1:5;
        for(int i=0;i<tmp;i++){
            System.err.println("- "+razbor.pop());
        }
        System.err.println("Токены:");
        for(int i=0;i<tmp;i++){
            if((index-i)<outTokens.size()){
                System.err.println("- "+outTokens.get(index-i));
            }
        }
        System.err.println("Стэк состояний:");
        for(int i=0;i<tmp;i++){
            System.err.println("- "+states.pop());
        }
    }
    void fullErrorPrint(Integer state) {
        int idxOfElem = switch (state){
            case 2,57 -> 2;
            case 3,59 -> 3;
            case 4,60 -> 4;
            case 11,13,16,58 -> 11;
            case 14,18 -> 14;
            case 21,27,29,32,35,38,41,44,48,50,52,54 -> 21;
            case 22,28,30 -> 22;
            case 26,33,36,39,42,45 -> 26;
            case 67,76 -> 67;
            case 70,77 -> 70;
            default -> state;
        };
        String expectedElem = expected.get(idxOfElem);
        String[] elems = expectedElem.split("\\|");
        String currentToken = (index>=outTokens.size())?"Конец файла":switch (razbor.peek().type) {
            case S -> serviceWords.get(razbor.peek().index);
            case D -> delimetrs.get(razbor.peek().index);
            case I -> "идентификатор";
            case L -> "литерал";
            case R -> rules.get(razbor.peek().index); //не должно никогда попасть в эту ветку
        };
        System.err.println("Текущий токен - \""+ currentToken+"\"");
        if(elems.length>1) {
            System.err.print("Ожидалось одно из ");
            for (String elem : elems) {
                System.err.print(elem + " ");
            }
            System.err.println();
        }else{
            System.err.println("Ожидалось - "+ elems[0]);
        }
    }
}
