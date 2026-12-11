package dev.scriptable.android;

/** Pure bounded frame planning and subpixel, periodic Matrix motion. */
final class HomeAnimationModel {
    static final int MAX_FRAMES=120, MAX_SIDE=7680, MAX_BYTES=6*1024*1024;
    static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(hi,n));}
    static int[] size(int width,int height,int frames,long budget){
        return size(width,height,frames,budget,4);
    }
    static int[] size(int width,int height,int frames,long budget,int bytesPerPixel){
        return size(width,height,frames,budget,bytesPerPixel,MAX_SIDE);
    }
    static int qualitySide(String profile){
        switch(profile){case "low":return 144;case "sd":return 480;case "hd":return 720;case "fhd":return 1080;case "qhd":return 1440;case "2k":return 2048;case "4k":return 3840;case "8k":case "auto":return MAX_SIDE;default:throw new IllegalArgumentException("Unknown quality");}
    }
    static int interval(double requested,double hz){
        if(!Double.isFinite(hz)||hz<2||hz>1000)hz=60;
        if(!Double.isFinite(requested)||requested<0||(requested>0&&requested<2))throw new IllegalArgumentException("Invalid FPS");
        return Math.max(1,(int)Math.ceil(1000/Math.min(requested==0?hz:requested,hz)));
    }
    static int[] size(int width,int height,int frames,long budget,int bytesPerPixel,int side){
        int bpp=bytesPerPixel==2?2:4;
        frames=clamp(frames,2,MAX_FRAMES);width=clamp(width,1,MAX_SIDE);height=clamp(height,1,MAX_SIDE);
        budget=Math.max(4L*frames,Math.min(MAX_BYTES,budget));
        double scale=Math.min(1.0,Math.min((double)clamp(side,1,MAX_SIDE)/Math.max(width,height),Math.sqrt(budget/((double)bpp*frames*width*height))));
        int w=Math.max(1,(int)Math.floor(width*scale)),h=Math.max(1,(int)Math.floor(height*scale));
        // Rounding to one pixel on very narrow aspect ratios must not exceed the budget.
        while((((long)w*bpp+3)/4*4)*h*frames>budget){if(w>=h&&w>1)w--;else if(h>1)h--;else break;}
        return new int[]{w,h};
    }
    static int hash(int a,int b){int x=a*0x9e3779b9+b*0x85ebca6b;x^=x>>>16;x*=0x7feb352d;x^=x>>>15;return x;}
    static double unit(int a,int b){return (hash(a,b)&0x7fffffff)/2147483648.0;}
    static double head(int column,int span,int frame,int frames,float speed){
        // Integer revolutions ensure no discontinuity at the loop boundary.
        int cycles=1+(speed>=1.5f && unit(column,81)<speed-1?1:0);
        double t=(double)Math.floorMod(frame,frames)/frames;
        double phase=unit(column,17);
        // Modest periodic speed variation with continuous position.
        double turns=phase+cycles*t+0.07*Math.sin(2*Math.PI*(t+unit(column,13)));
        return span*(turns-Math.floor(turns));
    }
    static int distance(int column,int row,int rows,int tail,int frame,int frames,float speed){
        return Math.floorMod((int)head(column,rows+tail,frame,frames,speed)-row,rows+tail);
    }
}
