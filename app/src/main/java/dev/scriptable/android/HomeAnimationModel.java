package dev.scriptable.android;

/** Pure bounded frame planning and subpixel, periodic Matrix motion. */
final class HomeAnimationModel {
    static final int MAX_SIDE=7680;
    static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(hi,n));}
    static int renderFrameCount(int requested,long budget){return (int)Math.min(requested,Math.min(256,Math.max(2,budget/32768)));}
    static int[] size(int width,int height,int frames,long budget){
        return size(width,height,frames,budget,4);
    }
    static int[] size(int width,int height,int frames,long budget,int bytesPerPixel){
        return size(width,height,frames,budget,bytesPerPixel,MAX_SIDE);
    }
    static int qualitySide(String profile){
        switch(profile){case "low":return 144;case "sd":return 480;case "hd":return 720;case "fhd":return 1080;case "qhd":return 1440;case "2k":return 2048;case "4k":return 3840;case "8k":case "auto":return MAX_SIDE;case "original":return Integer.MAX_VALUE;default:throw new IllegalArgumentException("Unknown quality");}
    }
    static int interval(double requested,double hz){
        if(!Double.isFinite(hz)||hz<2||hz>1000)hz=60;
        if(!Double.isFinite(requested)||requested<0||(requested>0&&requested<1))throw new IllegalArgumentException("Invalid FPS");
        return Math.max(1,(int)Math.ceil(1000/Math.min(requested==0?hz:requested,hz)));
    }
    static int desiredFrames(int requested,double speed,boolean matrix){
        if(!Double.isFinite(speed)||speed<=0)throw new IllegalArgumentException("Speed must be positive and finite");
        return matrix?(int)Math.max(2,Math.min(Integer.MAX_VALUE,Math.round(requested/speed))):requested;
    }
    static int playbackInterval(int base,int requested,int actual,double speed,double hz){
        if(!Double.isFinite(speed)||speed<=0)throw new IllegalArgumentException("Invalid speed");
        if(!Double.isFinite(hz)||hz<2||hz>1000)hz=60;
        return (int)Math.min(Integer.MAX_VALUE,Math.max(Math.ceil(1000/hz),Math.ceil(base*(double)requested/speed/actual)));
    }
    static int[] size(int width,int height,int frames,long budget,int bytesPerPixel,int side){
        int bpp=bytesPerPixel==2?2:4;
        frames=Math.max(2,frames);width=Math.max(1,width);height=Math.max(1,height);
        budget=Math.max(4L*frames,budget);
        double scale=Math.min(1.0,Math.min((double)Math.max(1,side)/Math.max(width,height),Math.sqrt(budget/((double)bpp*frames*width*height))));
        int w=Math.max(1,(int)Math.floor(width*scale)),h=Math.max(1,(int)Math.floor(height*scale));
        // Rounding to one pixel on very narrow aspect ratios must not exceed the budget.
        while((((long)w*bpp+3)/4*4)*h*frames>budget){if(w>=h&&w>1)w--;else if(h>1)h--;else break;}
        return new int[]{w,h};
    }
    static int hash(int a,int b){int x=a*0x9e3779b9+b*0x85ebca6b;x^=x>>>16;x*=0x7feb352d;x^=x>>>15;return x;}
    static double unit(int a,int b){return (hash(a,b)&0x7fffffff)/2147483648.0;}
    static double head(int column,int span,int frame,int frames,float speed){
        // One periodic traversal. Playback speed is applied to the frame schedule,
        // not rounded into an integer number of revolutions.
        double t=(double)Math.floorMod(frame,frames)/frames;
        double phase=unit(column,17);
        double turns=phase+t+0.07*Math.sin(2*Math.PI*(t+unit(column,13)));
        return span*(turns-Math.floor(turns));
    }
    static int distance(int column,int row,int rows,int tail,int frame,int frames,float speed){
        return Math.floorMod((int)head(column,rows+tail,frame,frames,speed)-row,rows+tail);
    }
}
