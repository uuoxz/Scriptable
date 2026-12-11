package dev.scriptable.android;
import java.util.Random;
public final class MatrixRainSmoke {
  public static void main(String[] args){
    MatrixRain rain=new MatrixRain(new Random(12));rain.resize(52,100);
    check(rain.heads.length==52,"columns");float old=rain.heads[0];rain.step(1f/30);check(rain.heads[0]>old,"motion");
    for(int frame=0;frame<10000;frame++){rain.step(1f/30);for(int i=0;i<52;i++){check(rain.heads[i]<=rain.rows+rain.lengths[i],"wrap");check(rain.glyphs[i].length==rain.lengths[i],"trail");check(MatrixRain.SYMBOLS.indexOf(rain.glyphs[i][0])>=0,"glyph");}}
    rain.resize(23,44);check(rain.heads.length==23&&rain.rows==44,"resize");rain.resize(0,0);check(rain.heads.length==1&&rain.rows==1,"minimum size");
    System.out.println("PASS: Matrix motion, 10,000 simulated frames, wrapping, glyphs and resizing");
  }
  static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
}
