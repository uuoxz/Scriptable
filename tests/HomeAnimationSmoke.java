package dev.scriptable.android;
public class HomeAnimationSmoke {
    public static void main(String[] args){
        int checked=0;
        for(int w:new int[]{64,160,320,900,4096})for(int h:new int[]{48,160,320,900,4096})for(int frames=2;frames<=48;frames++){
            int[] size=HomeAnimationModel.size(w,h,frames,HomeAnimationModel.MAX_BYTES);
            if(size[0]<1||size[1]<1||size[0]>7680||size[1]>7680||4L*size[0]*size[1]*frames>HomeAnimationModel.MAX_BYTES)throw new AssertionError("Invalid size/budget");checked++;
        }
        for(int n=2;n<=48;n++)for(int x=0;x<24;x++)for(int y=0;y<18;y++)for(int i=0;i<n;i++){
            int a=HomeAnimationModel.distance(x,y,18,12,i,n,1),b=HomeAnimationModel.distance(x,y,18,12,i+n,n,1);
            if(a!=b||a<0||a>=30)throw new AssertionError("Invalid loop");checked++;
        }
        for(int n=2;n<=48;n++)for(int x=0;x<30;x++)for(int i=0;i<n;i++){double a=HomeAnimationModel.head(x,40,i,n,1),b=HomeAnimationModel.head(x,40,i+n,n,1);if(a!=b||a<0||a>=40)throw new AssertionError("Nonperiodic head");checked++;}
        for(int w:new int[]{1,4096})for(int h:new int[]{1,4096})for(long budget:new long[]{192,4096,65536,6291456}){int[] size=HomeAnimationModel.size(w,h,48,budget);if(192L*size[0]*size[1]>budget)throw new AssertionError("Budget exceeded");checked++;}
        for(int w:new int[]{1,160,320,900,4096})for(int h:new int[]{1,160,320,900,4096})for(int n=2;n<=48;n++){int[] size=HomeAnimationModel.size(w,h,n,HomeAnimationModel.MAX_BYTES,2);if(((2L*size[0]+3)/4*4)*size[1]*n>HomeAnimationModel.MAX_BYTES)throw new AssertionError("RGB565 budget exceeded");checked++;}
        for(int w:new int[]{1,144,1080,3840,7680})for(int h:new int[]{1,144,1080,2160,4320})for(int n=2;n<=120;n++)for(int bpp:new int[]{2,4})for(String profile:new String[]{"low","sd","hd","fhd","qhd","2k","4k","8k","auto"}){int side=HomeAnimationModel.qualitySide(profile);int[] a=HomeAnimationModel.size(w,h,n,HomeAnimationModel.MAX_BYTES,bpp,side);if(a[0]>side||a[1]>side||((a[0]*(long)bpp+3)/4*4)*a[1]*n>HomeAnimationModel.MAX_BYTES)throw new AssertionError("Ultra plan");checked++;}
        if(HomeAnimationModel.interval(0,144)!=7||HomeAnimationModel.interval(240,60)!=17||HomeAnimationModel.interval(30,144)!=34)throw new AssertionError("Interval");
        System.out.println("HomeAnimationSmoke: "+checked+" assertions passed");
    }
}
