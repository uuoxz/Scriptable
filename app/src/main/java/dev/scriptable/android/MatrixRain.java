package dev.scriptable.android;

import java.util.Random;

/** Frame-rate independent rain simulation, independent of Android for unit testing. */
final class MatrixRain {
    static final String SYMBOLS="アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲン0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final Random random;
    float[] heads = new float[0], speeds = new float[0];
    int[] lengths = new int[0];
    char[][] glyphs = new char[0][];
    int rows;
    MatrixRain(Random random){this.random=random;}
    void resize(int columns,int rows){
        this.rows=Math.max(1,rows); int n=Math.max(1,columns);
        heads=new float[n]; speeds=new float[n]; lengths=new int[n]; glyphs=new char[n][];
        for(int i=0;i<n;i++) reset(i,true);
    }
    private char symbol(){return SYMBOLS.charAt(random.nextInt(SYMBOLS.length()));}
    private void reset(int i,boolean initial){
        heads[i]=initial?random.nextFloat()*rows:-random.nextInt(Math.max(1,rows/2));
        speeds[i]=7+random.nextFloat()*14; lengths[i]=7+random.nextInt(19);
        glyphs[i]=new char[lengths[i]]; for(int k=0;k<lengths[i];k++)glyphs[i][k]=symbol();
    }
    void step(float dt){
        dt=Math.max(0,Math.min(dt,.12f));
        for(int i=0;i<heads.length;i++){
            int old=(int)Math.floor(heads[i]);heads[i]+=speeds[i]*dt;
            if(heads[i]-lengths[i]>rows){reset(i,false);continue;}
            if((int)Math.floor(heads[i])!=old){System.arraycopy(glyphs[i],0,glyphs[i],1,lengths[i]-1);glyphs[i][0]=symbol();}
        }
    }
}
